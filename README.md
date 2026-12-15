# Manager 2.0 Backend

**English** | [Polski](README.pl.md) | [Deutsch](README.de.md)

**Pre-release Version 2027.1 - 26th November, 2026**

Manager 2.0 is the backend of a logistics system for shipment operators. It covers the whole shipment
lifecycle: registration, sorting, pallet transport, delivery, returns and rejections. It is a Java 21 /
Spring Boot multi-module Maven project; the `Application` module assembles the domain modules into one API
under `/v1/api`. Office staff use the React GUI over REST, couriers and warehouse staff scan shipments on
mobile terminals.

Production: **https://app.managerv2.net**

## Key Features

**Shipments**

- Registration with sender, recipient, dimensions, dangerous goods and pickup and delivery methods.
- Pricing from operator price lists, payment at the counter or through Stripe, invoices with corrections.
- Shipment labels with barcodes and CSV export.
- Tracking at external carriers (InPost).
- Notes, documents and incidents with assignment, comments and resolution.

**Delivery**

- Automatic choice of the delivering department and of the route through the operator's delivery network.
- Automatic courier assignment in batches per department.
- Handover codes that confirm delivery and collection.
- Missed deliveries, rejections and returns.

**Warehouse**

- Department floor plans with storage locations, occupancy, reservations and pallet placement.
- Pallets, pallet documents, transports between departments and unloading.
- Paired mobile terminals and scanners.

**Organization**

- Many operators in one system: every request runs in the context of one operator and their data stays apart.
- Departments with delivery areas, pickup points and lockers, users and roles.
- Operator configuration and features enabled per operator.
- Carriers, drivers, vehicles and GPS fleet tracking.

**Communication and oversight**

- Organization chat with presence over WebSocket.
- E-mail notifications from database templates in Polish, English and German.
- Audit log (who changed what), process logs of terminal operations and department analytics.

**Platform and integrations**

- Platform owner tools: operators, maintenance mode, announcements, data export and erasure, and
  [impersonation](docs/impersonation.md) with the operator's consent.
- [MCP server](docs/mcp-server.md) that lets AI assistants look up and change data with dedicated keys and
  per-area permissions.
- REST API documented with OpenAPI; business customers authenticate with an API key.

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

`Application` is a modular monolith; `ReturningTrackManager`, `RouteTrackerFlow`, `PalletHandlingManager` and
`DeliveryProtection` run as separate services. All modules are listed in [docs/modules.md](docs/modules.md).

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

## Quick Start

Start the infrastructure (PostgreSQL, Kafka, Redis, MailHog and the other services) from the repository root:

```bash
docker compose -f docker.compose.yml up -d
```

Run the main application with the default `dev` profile:

```bash
mvn -pl Application -am spring-boot:run
```

The API is available at `http://localhost:8080/v1/api` and Swagger UI at
`http://localhost:8080/v1/api/swagger-ui/index.html`. Run all tests with `mvn test`.

## Documentation

- [Configuration](docs/configuration.md): local defaults, environment variables, billing, courier assignment, e-mail, build commands
- [Deployment](docs/deployment.md): production environment on AWS and the local Docker stack
- [Modules](docs/modules.md): purpose of every Maven module
- [MCP server](docs/mcp-server.md): MCP keys, access policies and the list of tools
- [Impersonation](docs/impersonation.md): platform owner sessions with the operator's consent
- [InPost tracking](docs/inpost-global-tracking.md)
- [`AGENTS.md`](AGENTS.md): coding and architecture rules
- [`CHANGELOG.md`](CHANGELOG.md): release notes
- `Writerside`: Writerside documentation sources
