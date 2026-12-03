# Manager 2.0 Backend

**English** | [Polski](README.pl.md) | [Deutsch](README.de.md)

**Pre-release Version 1.0.0-RC - 26th November, 2026**

Manager 2.0 is a Java 21 / Spring Boot backend for warehouse and logistics
operations. The repository is a multi-module Maven project. The main runtime is
the `Application` module, which assembles the domain modules into one API served
under `/v1/api`.

## Production Environment

The production environment runs at **https://app.managerv2.net**.

- AWS `eu-north-1`: one EC2 host runs `Application`, `ReturningTrackManager`, `RouteTrackerFlow`,
  `PalletHandlingManager`, the GUI (nginx), Redis, Kafka and MongoDB with Docker Compose.
- PostgreSQL is Aurora Serverless v2 (databases `manager`, `rm`, `rt`). Services log in with IAM tokens through the
  AWS Advanced JDBC Wrapper, without passwords.
- Cloudflare proxies the domain and serves the public certificate. The host accepts traffic only from Cloudflare and
  nginx uses a Cloudflare Origin certificate.
- Infrastructure is Terraform in `infra/terraform`, the runtime stack is in `infra/ec2`. Deployment runs through
  `scripts/aws/build-and-push.sh`, which builds the jars and the GUI, pushes the images to ECR and restarts the host
  through SSM.
- Not deployed: Eureka, Gateway (nginx routes `/gateway/<service>/` instead) and DeliveryProtection.

## About the Backend

Manager 2.0 runs the day-to-day work of a parcel logistics operator. The backend
keeps the shipment lifecycle from registration through sorting, pallet transport
and delivery to returns and rejections, and it decides which department delivers
a shipment and which route it takes through the delivery network. It also manages
the organization itself: operators, departments with their delivery areas and
warehouse floor plans, pickup points and lockers, users, roles and paired
terminals. Couriers and warehouse staff scan parcels on mobile terminals through
a SOAP endpoint, while office staff use the React GUI over REST.

Domain modules communicate through integration events on Kafka, translated from their internal
domain events, so read models, the audit log,
process logs and e-mail notifications stay up to date without tight coupling.
Every request runs in the context of one operator, which keeps data of different
companies apart. An MCP server lets AI assistants look up shipments, routes, deliveries,
processes, devices, departments, couriers and configuration, and, for managers, make changes.

## Screenshots

| | |
| --- | --- |
| [![OpenAPI documentation in Swagger UI](docs/screenshots/swagger.png)](docs/screenshots/swagger.png) | [![Services registered in Eureka](docs/screenshots/eureka.png)](docs/screenshots/eureka.png) |
| **Swagger UI**: OpenAPI documentation of the API under `/v1/api/swagger-ui/index.html` | **Eureka**: Manager, Gateway and the related services registered on port `8761` |

[![Kafka topics in Kafka UI](docs/screenshots/kafka-topics.png)](docs/screenshots/kafka-topics.png)

**Kafka UI**: integration event topics (shipments, deliveries, pallets, returns, audit log) with their dead-letter topics, available on port `8090` in the Docker stack.

## Hexagonal Architecture

Business modules follow the hexagonal architecture (ports and adapters). Example: the shipment module
(`ShipmentManagementImpl`).

[![Hexagonal architecture of the shipment module](docs/architecture/hexagonal-shipment.en.png)](docs/architecture/hexagonal-shipment.en.png)

1. A primary adapter (REST controller, Kafka listener, `ShipmentApiServiceAdapter`) receives the request and calls a primary port (`ShipmentPort`).
2. An application service (`ShipmentCreationService`) performs the operation on the `Shipment` aggregate.
3. Saving, pricing and event publishing go through secondary ports (`ShipmentRepository`, `ShipmentPricingServicePort`, `DomainEventPublisher`).
4. Secondary adapters implement the secondary ports (JPA, Billing, Kafka outbox).
5. Domain events (`ShipmentCreated`) are translated into integration events (`ShipmentIntegrationEventTranslator` → `ShipmentCreatedIntegrationEvent`), and only those go through the outbox to Kafka, see [Domain Events and Integration Events](#domain-events-and-integration-events).

Rules: `AGENTS.md`. `ArchitectureTest` checks the boundaries.

## Domain Events and Integration Events

A **domain event** (`DomainEvent`) is an internal fact of one bounded context, for example
`DeliveryCreated`. It lives in `*.domain.event`, is published in-process and never leaves the module.
An **integration event** (`IntegrationEvent`) is the public, versioned contract between modules,
for example `DeliveryCreatedIntegrationEvent` in `LogisticsOrchestratorApi`. Only integration
events are sent to Kafka; every topic in Kafka UI carries integration events.

The translation runs as follows:

1. An application service changes and persists an aggregate, then publishes a domain event through
   `DomainEventPublisher`. `SpringDomainEventPublisher` passes it to Spring's
   `ApplicationEventPublisher`, synchronously and inside the business transaction.
2. `DomainEventTranslationBridge` receives every `DomainEvent` and asks
   `IntegrationEventTranslationRegistry` for its translations. Translators are beans in
   `*.application.listener` (for example `DeliveryIntegrationEventTranslator`,
   `DeliveryAuditLogTranslator`, `SupplierIntegrationEventTranslator`) with methods annotated with
   `@IntegrationEventTranslation`: one `DomainEvent` parameter, an `IntegrationEvent` or a
   collection of them as the result, `null` when nothing should be published. The registry validates
   the signatures at startup. Several translators may handle the same domain event, so one change can
   produce a module event and an `AuditLogEntryIntegrationEvent`.
3. Each integration event declares its type, version and topic with
   `@IntegrationEventType(value = "delivery.created", version = 1, topic = DeliveryTopics.EVENTS)`.
4. `IntegrationEventPublisher` (`IntegrationEventOutboxAdapter`) requires the running transaction
   (`Propagation.MANDATORY`) and stores the event with its metadata and tracing headers in the outbox
   table. A rolled back business operation therefore never publishes its events.
5. After commit, `OutboxRelay` sends the stored events to Kafka: in batches, under a PostgreSQL lock
   (`PostgresOutboxRelayLock`), in order per key, with capped exponential backoff
   (`OutboxRetryPolicy`). Events that exhaust their retries go to `outbox.dead`
   (`KafkaOutboxDeadLetterAdapter`). The system variable `outbox.publisher` switches between the
   relay (`RELAY`) and change data capture (`DEBEZIUM`).
6. Consumers in other modules receive the typed event through
   `@IntegrationEventListener(group = "...")`, for example `MailKafkaListener` or
   `AuditLogKafkaEventListener`. Every group has its own retry and dead-letter topics
   (`<topic>.<group>.retry-<n>`, `<topic>.<group>.dlt`, see `IntegrationEventRetryTopics`).

**Consistency guarantee:** writing the resource and writing its event to the outbox is one database
transaction. There is no state in which the resource changed but its event was lost, nor an event
about a change that was never saved. Kafka is not part of this transaction; the relay delivers the
events afterwards (at-least-once), so a consumer may receive the same event more than once.

An integration event consists of a class in the owning module's `Api` module (`*.api.event`) annotated
with `@IntegrationEventType`, an `@IntegrationEventTranslation` method in the module's translator and an
`@IntegrationEventListener` method in each receiving module.

## Technology

- Java 21
- Maven multi-module build
- Spring Boot 4.1.2
- Spring Cloud 2025.1.4
- Spring Web, Security, Validation, Actuator and OpenFeign
- Spring Data JPA/JDBC, Liquibase and PostgreSQL
- Kafka for integration events (transactional outbox) and shipment read-model synchronization
- Eureka service discovery and a lightweight Gateway service
- MapStruct and springdoc OpenAPI

## Main Modules

| Module | Purpose |
| --- | --- |
| `Application` | Main Spring Boot application on port `8080`, API context `/v1/api`. |
| `Authorization` | Login, JWT/cookie authentication, refresh tokens, current user/operator context and permissions. |
| `OrganisationStructure` | Operator management, operator configuration, provisioning of initial operator data and departments (identifiers, coordinates and read-model synchronization). |
| `ShipmentManagement` | Shipments, dangerous goods, pickup and delivery methods, pickup-point assignment, return summaries, shipment status, notes, document links and tracking integrations. |
| `PickupPointManagement` | Pickup-point aggregate, lifecycle, address geocoding, operator-scoped persistence, Kafka-projected search model and REST API. |
| `OrganizationChat` | Persistent direct conversations, organization-user discovery, WebSocket presence and message notifications. |
| `DeliveryOperation` | Delivery, return and rejection process handling. |
| `LogisticsOrchestrator` | Coordination layer for logistics flows. |
| `ProcessHub` | Process logs and process details used by the GUI. |
| `DepartmentMap` | Department floor plans (`department_maps`, elements), storage-location occupancy with optimistic locking, pallet placement, reservations and location history (`/department-maps`). |
| `Device` | Device pairing, device verification and terminal/device access validation. |
| `AuditLog` | Shared operator-scoped audit log (`/audit-log`): what was done (resource, action, changed fields) and who did it (user, department). Modules translate their domain events into `AuditLogEntryIntegrationEvent`, publish it through the Kafka outbox (`audit-log.entries`) and `AuditLogKafkaEventListener` stores it idempotently by event ID. |
| `McpServer` | MCP server (`/v1/api/mcp`) that lets AI assistants look up and change shipments, deliveries, departments, couriers and configuration. |
| `Billing` | Price lists, shipment quotes, counter and Stripe payments, refunds, invoices with corrections sent by e-mail, and business customers authenticated by API key (`/billing`, `/external/payments`). |
| `DriverHub` | Carriers, drivers, carrier vehicles and courier vehicle and device assignment (`/carriers`, `/drivers`). |
| `DeliveryNetwork` | Operator delivery network with department connections (`/delivery-networks/current`). |
| `PalletManagement` | Pallets, pallet documents, carrier assignment, pallet transports and unloading (`/pallets`). |
| `IncidentManagement` | Shipment incidents: reporting, assignment, comments, resolution, reopening and statistics (`/incidents`). |
| `FleetTracking` | Driver tracking sessions, GPS position ingestion, last known vehicle positions and route history (`/fleet-tracking/sessions`). |
| `OrganizationAnalytics` | Department performance comparison, cost register and shipment forecast (`/analytics`). |
| `PlatformAdministration` | Platform-owner tools: operator users, departments, access blocking, read-model rebuilds, data export and erasure, announcements, system status, maintenance mode, platform audit log and courier assignment jobs. |
| `AsyncJob` and `EventOutbox` | Background jobs and the Kafka outbox with retries and capped exponential backoff. |
| `SupplierServiceManagement` | Suppliers, package types, delivery areas, vehicle data and supplier updates. |
| `GeocodingService` | Geocoding provider configuration and geocoding API. |
| `PathFinder` and `DestinationDetermination` | Routing, delivery-department determination, address coordinates and area calculation support. |
| `DocumentStorage` | Barcode and CSV generation utilities, plus shared operator-scoped document storage (`DocumentStorageApi` and `DocumentStorageImpl`). |
| `MessageProvider` and `MailService` | Message infrastructure; Kafka-driven e-mail notifications rendered from multilingual database templates. |
| `Common` | Shared value objects, enums, exceptions, repository helpers, operator context and security utilities. |
| `Gateway` | Gateway service on port `8088`; routes requests to manager and related services. |
| `EurekaServer` | Eureka server on port `8761`. |
| `ArchitectureTest` and `E2E` | Architecture and end-to-end test modules. |

Some older or service-specific directories are still present in the repository
but are not part of the active root Maven reactor, for example `Terminal`,
`PaymentManagement`, `Properties` and selected `target` directories.

## Local Configuration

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

### Billing and courier assignment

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

### E-mail notifications

`MailService` consumes shipment integration events from Kafka in `MailKafkaListener`
(`shipment.created`, `shipment.events` status changes, `shipment.out-for-delivery`, `shipment.delivered`,
`shipment.reroute.requested`), maps each event to generic `MailRequest`s (template key, recipient, locale,
variables) and sends them over SMTP. Mail texts are not in code: they are stored in the `mail_templates`
table (`template_key`, `locale`, `subject`, `body`) seeded by Liquibase in `pl`, `en` and `de`.
Templates use `{{variable}}` placeholders and optional `{{#variable}}...{{/variable}}` sections.
A request without a template is skipped, so adding a template row enables a new notification
(for example `shipment.status.prepared.recipient`). The recipient language is resolved from the
party country code (`MAIL_COUNTRY_LOCALES`) with fallback to the language and then to `MAIL_DEFAULT_LOCALE`.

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

## Docker

Compose stack, started from the repository root:

```bash
docker compose -f docker.compose.yml up -d
```

Stopping all services while keeping their containers and database volumes:

```bash
docker compose -f docker.compose.yml stop
```

`docker compose -f docker.compose.yml start` starts the existing containers again.
`docker compose -f docker.compose.yml down` removes the stack's containers and network; named database
volumes are kept unless `--volumes` is given.

The stack is defined in `docker.compose.yml` under the project name `managerv2`. It contains PostgreSQL,
MongoDB, Redis, ZooKeeper, Kafka, Kafka UI, Debezium Connect, MailHog (http://localhost:8025), Jaeger,
Elasticsearch, Kibana, the `event-journal` (Logstash indexing every Kafka topic with its headers into
Elasticsearch `manager-events-*`, browsable in Kibana), Ollama, Eureka, Gateway, Returning Manager and
Route Tracker. The main `Application` runs outside the stack (see Build and Run).

The root `Dockerfile` and `Application/Dockerfile` both build the main
`Application` jar and expose port `8080`.

```bash
docker build -t manager-v2-backend .
```

Separate Dockerfiles are available for:

- `Gateway` on port `8088`
- `EurekaServer` on port `8761`

## Impersonation

A platform owner can work in an operator application on behalf of the operator's superadmin, for example to help
with configuration. It always requires the operator's consent:

1. The platform owner requests consent with `POST /operators/{operatorId}/impersonation-consents` (optional reason,
   up to 500 characters, visible to the operator). A request is valid for 24 hours; while one is open, a new request
   returns the existing one. `GET /operators/{operatorId}/impersonation-consents/latest` returns its status.
2. The operator's superadmins receive the request over WebSocket (`/user/queue/impersonation-consents`) and decide
   under `/impersonation-consents` (`/pending`, `/active`, `/{consentId}/approve`, `/reject`, `/revoke`). Access is
   granted for 30, 60, 120, 240 or 480 minutes and can be revoked at any time. These decisions cannot be made from an
   impersonation session.
3. With an approved consent, `POST /platform/auth/impersonations` signs the platform owner in as the operator's active
   superadmin. Only an access cookie is issued and the refresh cookie is cleared, so the session cannot be refreshed.
   The JWT carries `impersonatedBy`, `impersonatedByUsername` and `impersonationConsentId` and expires after at most
   30 minutes, never later than the granted access.
4. Every request checks the consent and the platform owner account again, so revocation or expiry ends the session
   immediately. `GET /auth/me/impersonation` returns the impersonating platform owner, or `204` outside impersonation.

Impersonation also works for operators with an inactive status. Maintenance mode cannot be changed from an
impersonation session. Every write request (`POST`, `PUT`, `PATCH`, `DELETE`) made during impersonation is recorded
in the platform audit log with the platform owner, the operator and the impersonated user. Consents are stored in
`impersonation_consents`.

## MCP Server

`McpServer` exposes a stateless MCP endpoint (Spring AI MCP Server, streamable HTTP) at `/v1/api/mcp`.
Requests are authenticated only with a dedicated MCP key sent as `Authorization: Bearer <mcp-key>`. MCP keys start
with `mcp_`, are managed independently of user API keys and are accepted only on the MCP endpoint; REST endpoints
reject them, and the MCP endpoint rejects API keys and JWTs. Keys are managed under `/v1/api/auth/me/mcp-keys`:

| Method | Path | Notes |
| --- | --- | --- |
| `POST` | `/auth/me/mcp-keys` | Body `{"name": "...", "expiresAt": "2027-01-01T00:00:00Z"}` (`expiresAt` optional). Returns the generated key. Authentication uses a SHA-256 hash; an AES-GCM encrypted copy supports owner-only revealing. Generating a new key revokes the previous one, because a user holds one active MCP key (`users.mcp_key_id`). |
| `GET` | `/auth/me/mcp-keys` | Lists the caller's keys with prefix, status, creation, last use, expiry and revocation dates; never the secret. |
| `DELETE` | `/auth/me/mcp-keys/{mcpKeyId}` | Revokes the key immediately. |
| `POST` | `/auth/me/mcp-keys/{mcpKeyId}/reveal` | Reveals only the caller's active key; response uses `Cache-Control: no-store`. |

MCP keys can also be managed in the GUI under **User profile → MCP key**. Keys are masked by default. The eye button reveals the key for five seconds; leaving the window hides it immediately. In **Users → MCP access**,
ADMIN/SUPERADMIN users can manage users within their existing operator, department and role scope: revoke keys,
block MCP entirely, or choose `NONE`, `READ` or `WRITE` (read and write) for each system area. Disabling MCP
revokes all dedicated keys and prevents new keys; re-enabling access does not restore revoked keys.

| Method | Path | Purpose |
| --- | --- | --- |
| `GET` | `/auth/me/mcp-keys/access` | Current user's MCP policy. |
| `GET`, `PUT` | `/users/{userId}/mcp-access` | Read or replace a managed user's policy: `{"enabled":true,"modules":{"SHIPMENTS":"READ","CONFIGURATION":"NONE"}}`. Omitted modules are denied. |
| `DELETE` | `/users/{userId}/mcp-keys` | Revoke a managed user's dedicated MCP keys without changing their policy. |

Areas are `PROFILE`, `SHIPMENTS`, `PROCESSES`, `DEVICES`, `DEPARTMENTS`, `DELIVERIES`, `COURIERS` and
`CONFIGURATION`. Policies are stored in `mcp_access_policies` and `mcp_module_permissions` by Liquibase.
Users without a saved policy retain their existing MCP access. Role requirements and `MCP_WRITE_ENABLED`
remain upper limits. Each `tools/list` request returns only allowed tools; execution checks the current policy again.
Connected MCP clients see changed permissions after refreshing their tool list.

The API key field uses the same five-second reveal mechanism via `POST /auth/me/api-key/reveal`.
Encrypted copies use the existing `CREDENTIALS_ENCRYPTION_KEY`; migrations add `mcp_keys.encrypted_secret` and
`users.encrypted_api_key`. Normal metadata responses never include secrets. Revocation removes the encrypted copy.
Older hash-only keys cannot be recovered; only keys generated after this change can be revealed or copied.

Missing, unknown, revoked or expired keys return `401`; a principal without MCP access returns `403`. Operator
blocking and session revocation also invalidate MCP keys issued earlier.

Migration from API keys: an MCP key replaces the API key in the MCP client configuration. During a
transition period, `API_EXPOSURE_MCP_LEGACY_API_KEY_ENABLED=true` (`api.exposure.mcp-legacy-api-key-enabled`)
still accepts API keys on the MCP endpoint and logs a warning on each use; it is `false` by default.

| Tool | Parameters | Notes |
| --- | --- | --- |
| `whoami` | none | Current user, role, department and operator. |
| `find_shipment` | `trackingNumber` | Status, dates, masked sender/recipient (initials, city, postal code) and the 10 newest events. |
| `get_process` | `processId` (UUID) | Process status, fault, device and communication steps without request payloads. |
| `list_devices` | optional `status`, `departmentCode` | Up to 50 devices with assignment mode, heartbeat and signed-in operator; requires MANAGER or higher. |
| `get_shipment_route` | `trackingNumber` | Departments the shipment passes from origin to destination, in order, with the total distance in km. |
| `list_departments` | optional `status`, `type` | Up to 100 departments with code, type and status. |
| `get_department` | `departmentCode` | Department address and coordinates. |
| `list_deliveries` | optional `departmentCode`, `courierCode`, `limit` | Newest deliveries (25 by default, at most 100) with route, courier, conditions and steps. |
| `get_delivery` | `deliveryId` or `trackingNumber` | One delivery with all steps. |
| `list_couriers` | none | Couriers of the caller's department; requires MANAGER or higher. |
| `get_configuration` | `section` | One operator configuration section: `SHIPMENT`, `DEPARTMENTS`, `FLEET`, `COMMUNICATION`, `REGIONAL`, `SORTING` or `PICKUP_POINTS`. |

Tools that change data require MANAGER or higher (`change_department_status` requires ADMIN). Every tool method is annotated
with `@Mcp(minimumLevel = ...)` (enforced by `McpServerArchitectureTest`); `McpAccessAspect` rejects calls that were not
authenticated with an MCP key or whose user role is below the required level. Optional fields that are
left out keep their current values.

| Tool | Parameters | Notes |
| --- | --- | --- |
| `assign_delivery_courier` / `unassign_delivery_courier` | `deliveryId`, `courierCode`, optional `vehicleId` | Assigns or removes the courier of a delivery. |
| `change_delivery_route` | `deliveryId`, optional origin/destination department codes, pickup method and pickup points | Changes the delivery route. |
| `change_delivery_conditions` | `deliveryId`, optional `method`, `signatureRequired`, `instructions`, `plannedAt` | Changes delivery conditions. |
| `comment_delivery_step` / `correct_delivery_step_status` | `deliveryId`, `stepNumber`, `comment` or `deliveryStatus` | Comments a step or corrects its status. |
| `cancel_delivery` | `deliveryId` | Cancels a delivery. |
| `create_shipment` | sender, recipient, dimensions (cm), weight (kg), price, optional service fields | Creates a shipment and returns its tracking number. |
| `change_shipment_party` | `trackingNumber`, `party` (`SENDER`/`RECIPIENT`), fields to change | Changes sender or recipient data. |
| `change_department_address`, `change_department_type`, `change_department_email`, `change_department_status`, `set_department_active` | `departmentCode` and the new value | Edit a department. |
| `create_courier` | `firstName`, `lastName`, `telephoneNumber`, `email`, optional `departmentCode`, `courierCode` | Adds a courier and the courier's user account. |
| `update_courier` / `set_courier_active` | `courierCode` and the fields to change / `active` | Edit, activate or deactivate a courier. |
| `update_configuration` | `section`, `changes` (JSON object) | Changes only the given fields of a configuration section; unknown fields are rejected. |

All tools run in the operator context of the MCP key owner. `MCP_SERVER_ENABLED=false` disables the endpoint
and `MCP_WRITE_ENABLED=false` disables only the tools that change data. Example for Claude Code:

```bash
claude mcp add --transport http manager https://manager.example.com/v1/api/mcp --header "Authorization: Bearer <mcp-key>"
```

## API and Documentation

Return operations are exposed by `ReturnPackageController` under `/v1/api/returns/packages`.
Creation accepts a shipment ID; processing (`PUT /{returnId}/process`), completion
(`PUT /{returnId}/complete`) and cancellation (`DELETE /{returnId}`) use the return package ID.
The same controller provides the return details and paginated department list. The returning
context calls `ShipmentApiService` for shipment changes; shipment summaries read return details
through `ReturningApiService`.

RTM publishes `return.cancelled` through its transactional outbox. Manager handles it in the
returning context, restores the original shipment to `DELIVERY` and cancels its linked return
shipment. The Manager `return_processing_state` changeset stores terminal cancellation markers
so duplicate or delayed processing events cannot undo cancellation. No RTM schema change is required.

Shipment search uses `ShipmentQueryPort` through the existing `/v1/api/shipments/read-model/search` endpoint.

`ReturnConsumedEventTransactionTest` requires an isolated PostgreSQL database. It runs only with
`RETURN_TEST_POSTGRES=true` and reads the connection from `RETURN_TEST_JDBC_URL`, `RETURN_TEST_JDBC_USER` and
`RETURN_TEST_JDBC_PASSWORD`. It creates and removes its own test schema.

- Runtime API prefix: `/v1/api`
- Actuator health endpoint: `/v1/api/actuator/health`
- OpenAPI is configured by `Application/src/main/java/com/warehouse/configuration/OpenApiConfiguration.java`
- Release notes are maintained in `CHANGELOG.md`
- InPost tracking notes are in `docs/inpost-global-tracking.md`
- Writerside documentation sources are in `Writerside`
