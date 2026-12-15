# Modules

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

