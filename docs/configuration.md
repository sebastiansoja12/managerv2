# Configuration

## Local Defaults

The default profile is `dev`.

Important defaults from `Application/src/main/resources`:

- API port: `8080`
- API context path: `/v1/api`
- Database: `jdbc:postgresql://localhost:5432/dev`
- Database user/password: `postgres` / `postgres`
- Liquibase changelog: `classpath:/changelog/db.changelog-master.xml`
- Eureka URL: `http://localhost:8761/eureka/`
- Kafka bootstrap servers: `localhost:9092`
- GUI CORS origin: `http://localhost:3000`

The PostgreSQL helper script in `docker/postgresql/init/01-create-databases.sql` creates
the `dev`, `rm` and `rt` databases.

Common environment variables:

- `SPRING_PROFILES_ACTIVE`
- `SPRING_DATASOURCE_URL`
- `SPRING_DATASOURCE_USERNAME`
- `SPRING_DATASOURCE_PASSWORD`
- `SPRING_KAFKA_BOOTSTRAP_SERVERS`
- `MANAGER_KAFKA_PICKUP_POINT_READ_MODEL_SYNC_ENABLED`
- `PICKUP_POINT_READ_MODEL_SYNC_TOPIC`
- `PICKUP_POINT_READ_MODEL_SYNC_GROUP_ID`
- `RETURNING_SERVICE_URL`
- `RETURNING_SERVICE_ENDPOINT`
- `JWT_PRIVATE_KEY` (Base64 PKCS#8 RSA, Authorization only) and `JWT_PUBLIC_KEY` (Base64 X.509, every service verifying tokens)
- `AUTH_CORS_ALLOWED_ORIGINS`
- `CREDENTIALS_ENCRYPTION_KEY`
- `BILLING_PAYMENT_GATEWAY`, `BILLING_FAKE_GATEWAY_URL`, `BILLING_PAYMENT_SUCCESS_URL`, `BILLING_PAYMENT_CANCEL_URL`
- `STRIPE_SECRET_KEY`, `STRIPE_WEBHOOK_SECRET`

## Billing and Courier Assignment

`Billing` prices shipments from database price lists and tracks their payment state; unpaid shipments cannot
leave draft statuses. `BILLING_PAYMENT_GATEWAY` selects the payment gateway: `fake` (set in the `dev` and `test`
profiles, a local fake gateway under `POST /billing/dev/fake-gateway`) or `stripe` (test mode, with
`STRIPE_SECRET_KEY` and `STRIPE_WEBHOOK_SECRET`); the application does not start when it is unset.

Courier assignment runs in `LogisticsOrchestrator` assign deliveries awaiting a courier in batches per department.
They are scheduled by Quartz with a clustered JDBC job store:

- `MANAGER_COURIER_ASSIGNMENT_CRON` (every 30 minutes), `MANAGER_COURIER_ASSIGNMENT_RECOVERY_CRON` (every 5 minutes),
  `MANAGER_COURIER_ASSIGNMENT_CLEANUP_CRON` (daily at midnight)
- `MANAGER_COURIER_ASSIGNMENT_WORKERS`, `MANAGER_COURIER_ASSIGNMENT_QUEUE_CAPACITY`, `MANAGER_COURIER_ASSIGNMENT_RUN_LEASE`,
  `MANAGER_COURIER_ASSIGNMENT_RUN_MAX_RETRIES`, `MANAGER_COURIER_ASSIGNMENT_RUN_PENDING_RECOVERY_DELAY`,
  `MANAGER_COURIER_ASSIGNMENT_RUN_RETENTION`, `MANAGER_COURIER_ASSIGNMENT_TRANSACTION_TIMEOUT_SECONDS`

## Tenant and Courier Settings

Courier settings are resolved in `SupplierConfigurationPolicy` from three levels: the tenant shipment
configuration (OrganisationStructure), the settings enforced for all couriers of the tenant, and the courier's
own values. Consumers read only the result through `SupplierConfigurationApiService`.

- Mandatory requirements: the tenant `proofOfDelivery` mode makes `REQUIRE_PROOF_OF_DELIVERY` required, together
  with `REQUIRE_RECIPIENT_SIGNATURE` for the signature modes and `REQUIRE_DELIVERY_PHOTO` for the photo modes. A
  courier may only tighten them; saving a courier value that turns one off is rejected with
  `RELAXES_TENANT_REQUIREMENT`, and an enforced setting that relaxes it loses to the tenant.
- The signature and the proof of delivery are enforced on terminal handover. Without a required signature the shipment
  is rejected with `MISSING_SIGNATURE`. When only a proof of delivery is required, a signature or the handover code is
  enough; without either the shipment is rejected with `MISSING_PROOF_OF_DELIVERY`. The delivery photo is not checked
  yet, because the terminal does not send one.
- Delivery attempts: the tenant `maxDeliveryAttempts` is the upper limit. A courier may set the same or fewer;
  more is rejected with `EXCEEDS_TENANT_LIMIT`.
- The attempt limit is enforced in the terminal processes with the settings of the signed-in courier. Each missed
  delivery is saved in `delivery_missed_details`, and reports repeated on the same day count as one attempt. The
  response contains the attempt number and the limit. A shipment that has reached the limit is not sent out for
  delivery again; the other shipments in the request are. The courier has to return it to the sender.
- After a missed delivery the shipment stays `OUT_FOR_DELIVERY` until the department accepts it back on the terminal.
  Acceptance adds an `ACCEPTED` step to the delivery and keeps the assigned courier, who can then send the shipment out
  again. A shipment that has reached the limit can be accepted back too.
- The terminal acceptance may carry the code of the courier who brought the shipments. That courier is recorded on the
  `ACCEPTED` step of every accepted shipment. An unknown or inactive code rejects the whole request with
  `COURIER_NOT_FOUND`. Without a code, for shipments from another department, the step has no courier.
- Pallet unloading, on the terminal and in the GUI, may carry the code of the courier who brought the pallet. An unknown
  or inactive code leaves the pallet loaded and is refused with `PALLET_COURIER_NOT_FOUND`.
- Every shipment or pallet brought by a courier is stored in `courier_intakes` with the courier, vehicle, department,
  worker and time. Shipments from a pallet are not listed separately. `GET /deliveries/intakes` lists them from the
  newest, with optional courier, department, type and date filters. A courier corrected on the delivery step is
  corrected there too.
- Preferences: the tenant `autoGenerateLabels` is the `AUTO_GENERATE_LABELS` value of every courier who has not
  chosen their own, and a courier value overrides it. Resetting a courier configuration restores the tenant value.
- Only values chosen by the courier are stored. Tenant and policy values are applied on read, so a courier follows
  every later change of the tenant configuration.
- The tenant sorting scans (`requireInboundScan`, `requireSortScan`, `requireOutboundScan`) are warehouse scans
  and are not a baseline for the courier `REQUIRE_PICKUP_SCAN` and `REQUIRE_DELIVERY_SCAN`.
- `REQUIRE_PICKUP_SCAN` is enforced on terminal collect. A shipment sent with `IdentificationMethod` `MANUAL` is
  rejected with the `SCAN_REQUIRED` error code. When `SKIP_INVALID_SHIPMENTS` is off, nothing in the request is
  collected and the other shipments get `REQUEST_REJECTED`; when it is on, only the manual shipment is rejected.
  Terminals that do not send `IdentificationMethod` are not checked: the shipment is collected and a warning is logged.

## Shipment Validation

A superadmin of the tenant sets the validation rules with `PUT /tenant-configurations/shipment/validation`. They
are checked when a shipment is created. A rejected shipment returns status 400 with the reason in `properties.code`;
the customer API `POST /external/v1/shipments` returns it in `code`.

| Rule | Default | Effect | Problem codes |
| --- | --- | --- | --- |
| `validateAddressData` | on | The recipient address of a courier shipment must be found by the default geocoding provider of the tenant. | `RECIPIENT_ADDRESS_NOT_FOUND` |
| `validatePostalCode` | on | The sender and recipient cities must match their postal codes in the postal code table. | `SENDER_CITY_POSTAL_CODE_MISMATCH`, `RECIPIENT_CITY_POSTAL_CODE_MISMATCH` |
| `requireSenderReference` | off | `customerReference` is mandatory. | `SENDER_REFERENCE_REQUIRED` |

- A missing provider configuration or a provider failure does not block shipment creation: the shipment is created
  without a destination department. An approximate match, for example only the city, counts as found.
- The city comparison ignores letter case, surrounding spaces and a suffix in brackets, but not Polish characters:
  `Lodz` does not match `Łódź`.
- `validateAddressData` and `validatePostalCode` do not apply to address changes and reroutes. A changed recipient
  address always needs a destination department: the change is rejected with `RECIPIENT_ADDRESS_NOT_FOUND`,
  `DESTINATION_DEPARTMENT_NOT_AVAILABLE` or, when the lookup fails, `SERVICE_UNAVAILABLE`.

## E-mail Notifications

`MailService` consumes shipment integration events from Kafka in `MailKafkaListener`
(`shipment.created`, `shipment.events` status changes, `shipment.out-for-delivery`, `shipment.delivered`,
`shipment.reroute.requested`, `shipment.exception-reported`), maps each event to generic `MailRequest`s
(template key, recipient, locale, variables) and sends them over SMTP. Mail texts are not in code: they are stored in the `mail_templates`
table (`template_key`, `locale`, `subject`, `body`) seeded by Liquibase in `pl`, `en` and `de`.
Templates use `{{variable}}` placeholders and optional `{{#variable}}...{{/variable}}` sections.
A request without a template is skipped, so adding a template row enables a new notification
(for example `shipment.status.prepared.recipient`). The recipient language is resolved from the
party country code (`MAIL_COUNTRY_LOCALES`) with fallback to the language and then to `MAIL_DEFAULT_LOCALE`.

The tenant setting `notifySenderOnException` decides whether the sender is told about a shipment problem:

| Problem | Template |
|---|---|
| Failed delivery attempt reported on the terminal | `shipment.exception.delivery_attempt_failed.sender` |
| Incident with category `DAMAGED` | `shipment.exception.damaged.sender` |
| Incident with category `INVALID_ADDRESS` | `shipment.exception.invalid_address.sender` |
| Shipment marked as lost | `shipment.status.lost.sender` |
| Shipment returned to the sender | `shipment.status.return.sender` |

The setting does not depend on `notificationChannel`, which applies to the recipient only. Other incident categories
do not send a mail.

In local development the `dev` profile sends every e-mail to MailHog (SMTP `localhost:1025`, web UI
http://localhost:8025, service `mailhog` in `docker.compose.yml`), so no e-mail leaves the machine.
A real SMTP server is configured in `application-local.properties` (template:
`application-local.properties.example`; ignored by git, imported by the `dev` profile from the working
directory or its parent). Environment variables override both files.

- `MAIL_ENABLED` (`false` by default, `true` in the `dev` profile; when `false` e-mails are only logged)
- `MAIL_HOST`, `MAIL_PORT`, `MAIL_USERNAME`, `MAIL_PASSWORD`, `MAIL_SMTP_AUTH`, `MAIL_SMTP_STARTTLS`, `MAIL_SMTP_SSL`
- `MAIL_FROM_ADDRESS`, `MAIL_FROM_NAME`
- `MAIL_DEFAULT_LOCALE`, `MAIL_UNMAPPED_COUNTRY_LOCALE`, `MAIL_COUNTRY_LOCALES`
- `MAIL_TRACKING_URL`, `MAIL_SHIPMENT_EDIT_URL`

## Build and Run

All active Maven modules:

```bash
mvn clean package
```

Main backend API:

```bash
mvn -pl Application -am spring-boot:run
```

Eureka:

```bash
mvn -pl EurekaServer -am spring-boot:run
```

Gateway:

```bash
mvn -pl Gateway -am spring-boot:run
```

Tests:

```bash
mvn test
```

Tests of a single module:

```bash
mvn -pl ShipmentManagement/ShipmentManagementImpl -am test
```

## PostgreSQL Transaction Test

`ReturnConsumedEventTransactionTest` requires an isolated PostgreSQL database. It runs only with
`RETURN_TEST_POSTGRES=true` and reads the connection from `RETURN_TEST_JDBC_URL`, `RETURN_TEST_JDBC_USER` and
`RETURN_TEST_JDBC_PASSWORD`. It creates and removes its own test schema.
