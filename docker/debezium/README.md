# Debezium outbox

Two ways to publish `integration_event_outbox` rows to Kafka. Which one handles a new row is decided when the row
is written, so the mode can be switched at runtime:

| Publisher  | Row stored as | Published by                                   |
|------------|---------------|------------------------------------------------|
| `RELAY`    | `PENDING`     | `OutboxRelay` (poll + wake-up after commit)    |
| `DEBEZIUM` | `CAPTURED`    | Debezium reads the row from the WAL            |

## Switching at runtime

Platform owner panel → System → **Zmienne systemowe** → `outbox.publisher`. The value is stored in
`platform_system_variable` (main database) and published as `platform.system-variable.changed` on the compacted topic
`platform.system-variables`. Every service (main application, ReturningTrackManager) replays that topic from the
start on boot and follows every change within seconds. The main application republishes the stored values on start,
so services catch up even if Kafka lost the topic.

The relay always runs and only sends `PENDING` rows; the connector only sends `CAPTURED` rows
(`KeepCapturedOutboxEvents`). Rows written before a switch are therefore sent by the mechanism that owned them:
nothing is lost or sent twice, as long as Kafka Connect runs while `CAPTURED` rows exist.

Order per key is not kept across a switch: rows written just before it are still waiting for their mechanism (the
relay polls every `manager.events.outbox.relay.poll-interval`) while rows written after it may already be sent by the
other one. Switch when traffic is low, or wait until `PENDING` (or `CAPTURED`) rows are gone.

Until the variable is set, each service uses its own default `manager.events.outbox.debezium.enabled`
(`MANAGER_EVENTS_OUTBOX_DEBEZIUM_ENABLED`, default `false` = relay).

## Start

```bash
docker compose -f docker.compose.yml --profile debezium up -d --build
```

Then set `outbox.publisher` to `DEBEZIUM` in the panel. `debezium-connectors` registers
`connectors/outbox-dev.json` (main application) and `connectors/outbox-rm.json` (ReturningTrackManager). A database
whose service has never started has no outbox table yet; start the service, then re-register:

```bash
docker compose -f docker.compose.yml --profile debezium run --rm debezium-connectors
```

Connector status: `curl -s localhost:18083/connectors/outbox-dev/status`.

## What a record looks like

Topic, key and payload come from the `topic`, `message_key` and `payload` columns. `ExpandOutboxHeaders` turns the
`headers` column into one Kafka header per entry, as the relay does, and EventRouter adds an `id` header with the
event id. The relay's producer tracing span is not created; the stored `traceparent` is passed on.

## Stopped connector

Its replication slot keeps WAL up to `max_slot_wal_keep_size` (1GB). After that Postgres invalidates the slot and
the connector has to be recreated (`DELETE /connectors/<name>`, then drop the slot). Switch the panel back to
`RELAY` before stopping Kafka Connect for longer.

`CAPTURED` rows are deleted after `manager.events.outbox.cleanup.retention` by the same cleanup job as `PUBLISHED`
rows.
