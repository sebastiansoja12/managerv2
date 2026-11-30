#!/bin/sh
# Creates or updates every connector in /connectors (file name = connector name). Safe to re-run.
# A connector whose database has no integration_event_outbox table yet fails; start that service once and re-run:
#   docker compose -f docker.compose.yml --profile debezium run --rm debezium-connectors
set -eu

CONNECT_URL="${CONNECT_URL:-http://debezium-connect:8083}"

for file in /connectors/*.json; do
    name="$(basename "$file" .json)"
    status="$(curl -s -o /tmp/response -w '%{http_code}' -X PUT -H 'Content-Type: application/json' \
        --data @"$file" "$CONNECT_URL/connectors/$name/config")"
    echo "$name: HTTP $status"
    case "$status" in
        2*) ;;
        *) cat /tmp/response; echo; exit 1 ;;
    esac
done
