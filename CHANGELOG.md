## [2027.1] - 2027-01-01

### Added
- Public API version 1 under `/external/v1`, replacing the unversioned `/external/shipments` and `/external/payments`: every error is a problem detail with a stable `code`.
- PalletHandlingManager publishes every pallet history entry to `pallet.events`, resending it until Kafka accepts it, and the route tracker records it and returns the pallet history on `GET /routes/pallets/{palletId}`.
- Route tracker records undeliverable shipments and the event id of every change, retries failed shipment events and moves them to `<topic>.<group>.dlt`.
- Status change event, history entry and customer mail for a shipment redirected by a type change.
- Bulk change of the courier for up to 100 deliveries; deliveries finished or taken over in the meantime are skipped.
- Courier work of a department in the delivery read model: to do, failed and completed today counts per courier, deliveries waiting without a courier and the last attempt status.
- Courier pickup scan requirement enforced on terminal collect: manually entered shipments are rejected with an error code, alone or with the whole request depending on the skip invalid shipments setting.
- Collecting shipments assigned to another courier, when the tenant allows it and the assigned courier consents in their settings: the delivery keeps its assigned courier, the collecting courier is stored separately, and otherwise the collect is rejected.
- Handover token: when the tenant requires it, ShipmentManagement requests a one-time code as a shipment goes out for delivery, DeliveryProtection issues it and e-mails it to the recipient, and the courier enters it at handover, with a signature fallback when it cannot be checked.
- Public client return request flow in ShipmentManagement: the client enters the tracking number, receives a six-digit confirmation code by e-mail and confirms it to register the return, with code expiry, failed-attempt lockout, issuance limits per shipment and a scheduled cleanup of expired codes.
- Service tokens issued by Authorization for internal calls from the manager to ReturningTrackManager.
- Problem codes for client return request confirmation codes.
- Mails with the client return confirmation code and the created return sent to the requester.
- Return token issuance in DeliveryProtection as the single issuer of return codes, with batch issuance, compensating revocation, hashed single-use codes with lockout, audit fields, its own `dp` database and a `ReturnAuthorized` integration event after redemption.
- Return package assignment to users, assignee and processor usernames in return details and resilient ReturningTrackManager calls with retry and circuit breaker.
- Warehouse worker role and warehouse device user type for users, devices, announcements, pallet handling, the process hub and terminal processes.
- Out for delivery shipment status and process type, delivering department tracking number prefix mode and department acceptance time.
- Unpaid invoices with a payment deadline issued on shipment creation, manual invoices and manual payments, and platform owner switching of tenant payments.
- Tenant features stored in their own table that gate shipment options, reroutes, tracking integrations, returns, service points and parcel lockers.
- Central `ProblemCode` catalogue carried by `ProblemDetailsException` and used by the global exception handler and every module instead of local exception handlers.
- Non-blocking integration event consumer retries with dead letter topics, a switchable relay or Debezium outbox publisher, EventOutboxConnect Kafka Connect transforms and platform panel endpoints for system variables and integration dead letters.
- Shared JwtSecurity module with the access token decoder, authentication filter and stateless security setup used by DeliveryProtection, PalletHandlingManager, RouteTrackerFlow and ReturningTrackManager.
- Request rate limiting per client in Authorization and per user in DeliveryProtection.
- Generic resilient call executor with retry and circuit breaker, row locking in criteria queries, time-ordered id generation and a database-backed scheduled job lock.
- AWS deployment to a single EC2 host with Aurora IAM authentication through the AWS Advanced JDBC Wrapper, Terraform scripts and HTTPS on app.managerv2.net behind Cloudflare.
- Gitleaks scanning, a local secrets generator and container log rotation.
- E-mail to the sender about a failed delivery attempt reported on the terminal, a damaged shipment, an invalid address, a lost shipment and a started return, controlled by the tenant setting `notifySenderOnException` (FFT-143).
- E2E suites for authentication, billing, shipment lifecycle, endpoint security, role matrix, tenant isolation, device activation, delivery return, missed delivery and warehouse access.
- `DeliveryApi` operations of the new delivery module for callers that need an immediate answer: latest and active delivery, recipient signature, delivery management and read model rebuild (FFT-383).
- `DeliveryApi` operations of the new delivery module for automatic courier assignment, courier work and department workload; LogisticsOrchestrator reaches deliveries through three ports (FFT-384).
- Deliveries assigned to a courier on `GET /deliveries/suppliers/{supplierId}` and deliveries the courier holds on `/collections`, read by the terminal.
- Optional courier code on the terminal acceptance: the courier who brought the shipments is recorded on the acceptance step, the assigned courier stays, and an unknown or inactive code rejects the whole request (FFT-341).
- Optional courier code on pallet unloading, on the terminal and in the GUI; an unknown or inactive code leaves the pallet loaded (FFT-341).
- Record of which courier brought which shipment or pallet to the department, searchable by courier, department, type and date on `GET /deliveries/intakes` (FFT-341).
- Tracking numbers of many shipments at once on `GET /shipments/tracking-numbers?shipmentIds=` (FFT-341).

### Changed
- Deliveries of shipments and pallets are handled by the new delivery module only: terminal processes, courier assignment, courier work, department workload, MCP tools and the read model rebuild use `DeliveryApi`; earlier deliveries are not migrated (FFT-386).
- The REST addresses of the new delivery module moved from `/v2/deliveries` to `/deliveries` (FFT-386).
- The `logisticsdelivery` package, left with courier assignment, courier work and department workload, is now `logisticsassignment` (FFT-386).
- A handed over shipment gets the `DELIVERY` status at once, without waiting for the delivery module (FFT-386).
- Failed delivery attempts and rejections are reported to the new delivery module (FFT-386).
- A rejection from the terminal is logged in ProcessHub once, as the call to ShipmentManagement; the call between LogisticsOrchestrator and DeliveryOperation is no longer logged separately (FFT-393).
- The route of a returned or redirected shipment is taken over from the source delivery by the delivery module; ShipmentManagement no longer reads it from the shipment read model, so a redirected shipment gets a temporary tracking number when the prefix is the destination department code (FFT-393).
- The tracking number of a return uses the code of the department where the returned shipment was posted, read from its latest delivery; without a known department it stays temporary.
- A client return request takes the department from the latest delivery of the shipment instead of geocoding the recipient address.
- MCP configuration tools say which tenant settings are stored but have no effect yet (FFT-151).
- Rebuilt RouteTrackerFlow on hexagonal layers with an immutable route log aggregate: the history is returned in time order, repeated events are recorded once, a missing history returns 404 and the unused `GET /routes` list is removed.
- Route log records belong to a tenant and point to a target type and id instead of a shipment id; an event without a tenant is moved to the dead letter topic. Their statuses and process types are stored as text.
- Renamed operator to tenant for the company using the system: code, REST paths and JSON fields, the JWT claim, Kafka headers, topics and events, database tables and columns, permission, logs and MCP texts. Operator now means only the person using a device. The backend, the separate services and the GUI must be deployed together, and users must sign in again.
- Tenant delivery settings take precedence over courier settings: couriers may tighten the tenant requirements and delivery attempt limit but not relax them, and follow the tenant label preference until they choose their own.
- Renamed the tenant delivery switch to `requireHandoverToken`.
- A handed-over shipment is saved together with the recipient signature and a `shipment.handed-over` integration event, and the delivery is completed by the consumer of that event instead of a synchronous call.
- Handover reads of the supplier and tenant configuration are recorded in the process log.
- Renamed the shipment `control-center` REST endpoints to `details`.
- A department can accept a shipment that another department has already accepted.
- Sending, delivering and redirecting a shipment check its current status and refuse a change that is not allowed, without saving the shipment or publishing an event (FFT-377).
- Return tokens are keyed on the return shipment instead of the shipment the return was created from; the terminal validates the token on the scanned return shipment and links it to the original one.
- Returned, redirected and return draft shipments are created as child shipment aggregates of the original through `ShipmentFactory`, with guarded type, relation and canceled-state invariants and optimistic locking.
- Return event deduplication and return processing state use tenant-scoped JPA repositories with row locks instead of JDBC.
- Terminal requests are split into typed reject, return and missed messages and run through a shared executor with role checks; delivery return requests are logged through the asset converter.
- Rebuilt ProcessHub on hexagonal layers with locked commands and a read model synced from event snapshots.
- Rebuilt DeliveryProtection as a single hexagonal module with tenant-scoped JWT security.
- Moved department capacity balancing from ShipmentManagement into OrganisationStructure.
- Switched JWT signing to RSA key pairs verified with the public key in every service.
- Removed Lombok from all modules and dropped the unused Utility caching module.
- Shipments are identified by tracking number in pallets, documents, notes and incidents.
- Malformed bodies, invalid parameters and missing required fields return 4xx problem details instead of 500.
- The terminal context follows the hexagonal DDD layout: ports and services are in the application layer, devices, device pairs and activation codes are created through factories, and device events are published through the shared publisher (FFT-184).
- An unknown user or department given when creating a device or changing its profile or ownership returns 404 with the `USER_NOT_FOUND` or `DEPARTMENT_NOT_FOUND` problem code instead of 500 (FFT-184).

### Fixed
- Criteria queries keep every ordering instead of replacing the previous one.
- Automatic delivery assignment only picks couriers who enabled assignment by delivery area.
- Return token writes are flushed so the previous token is revoked before the new one is inserted.
- A shipment rejected by the recipient is returned instead of redirected, and its return shipment no longer points back to it (FFT-393).
- Changed settings of a device that already has saved settings are stored, and the responsible user and department code validation flags are no longer swapped.

### Removed
- Old delivery code and REST addresses in LogisticsOrchestrator, except `/deliveries/courier-work` and `/deliveries/department-loads`, and the `logistics.delivery.attempt-limit` property; the database tables stay (FFT-386).
- Pallet route update from delivery events in PalletHandlingManager and delivery details sent to the shipment read model (FFT-386).
- Changing the shipment type (`PUT .../shipment-type`), which split a shipment into a parent and a child, is no longer available (FFT-393).
- Unused supplier delivery signing (`deliverytoken`) in DeliveryProtection, which returned a constant token, together with its `allowed.supplier` and `shipment.*` properties.
- REST endpoints for setting any shipment status and for shipment delivery updates, together with the status change strategies; the status changes only through the business operations (FFT-377).
- Default secrets from the configuration.

## [2026.4] - 2026-11-26

### Added
- FleetTracking API and implementation modules with driver tracking sessions, batched GPS position ingestion from terminals, accuracy, sequence and plausible-speed filtering, last known vehicle positions, route history and `tracking_session`/`tracking_position` tables.
- `/fleet-tracking/sessions` REST endpoints for starting, reporting positions to, finishing and listing active tracking sessions and reading a session route.
- IncidentManagement API and implementation modules for reporting, assigning, commenting, resolving and reopening shipment incidents with statistics and tenant-scoped persistence.
- AuditLog module consuming audit entries from Kafka and exposing them through a paginated REST endpoint, with audit recording for shipments, deliveries, pallets, pickup points and the delivery network.
- PalletManagement module with pallet lists, details, documents, carrier assignment, pallet transports and pallet unloading.
- DepartmentMap module with department layouts, storage locations, directions and pallet placement, movement and reservation.
- `@Mcp(minimumLevel = ...)` annotation required on every MCP tool method (checked by an architecture test) and enforced by `McpAccessAspect`; it requires MCP key authentication and the given role level and replaces the role checks in the MCP ports.
- Dedicated MCP keys (`mcp_` prefix, hashed, with name, expiry, last use and revocation) managed under `/auth/me/mcp-keys` and a separate security filter chain for the MCP endpoint; API keys no longer authenticate MCP requests unless `api.exposure.mcp-legacy-api-key-enabled` is set.
- McpServer module exposing read-only and command tools for shipments, deliveries, departments, couriers, devices, processes and configuration with personal-data masking.
- PlatformAdministration module for platform owners: tenant users, departments, couriers, devices, API keys, sessions, access blocking, read-model rebuilds, data export and erasure, announcements, system status, maintenance mode and platform audit log.
- Tenant subscriptions, superadmin impersonation with tenant consent and impersonation tokens.
- User onboarding with required consents, consent versions and tutorial status.
- Department lifecycle with status policies, daily capacity, configuration overrides, archiving of inactive departments and lifecycle participants in delivery network and logistics.
- Department load endpoint, shipment acceptance and capacity-based destination department balancing in LogisticsOrchestrator.
- Delivery model in LogisticsOrchestrator with routing data, delivery steps, step comments and comment codes, read model, change history, related deliveries and recipient signatures.
- Delivery areas, postal codes with coordinates and delivery-department resolution from delivery areas.
- Carriers, drivers and carrier vehicles in DriverHub, with courier vehicle and device assignment.
- Device activation with one-time activation codes, hashed pair keys and operator sessions for terminals and phones.
- Supplier configuration, supplier user accounts created through `SupplierCreatedEvent` and courier invitation e-mails.
- Template-based mail service over SMTP driven by shipment Kafka events, including collected, reroute and external shipment templates.
- Tenant configuration for shipment policies, notifications, labels, tracking number prefixes, sorting, pickup points, fleet communication and regional settings.
- `COLLECTED` shipment status, shipment content, parcel details, lifecycle timestamps, shipment source and party country codes.
- `HANDOVER` shipment status set when a shipment is handed over for delivery, with a `ShipmentStatusChanged` event published after the shipment is saved.
- Organization chat participants endpoint.
- Common identifiers `IncidentId`, `TrackingSessionId` and `TrackingPositionId`.
- Billing module with database price lists, shipment quotes, counter and Stripe test-mode payments, payment expiry, refunds, invoices with corrections and business customers.
- Shipment pricing through Billing with payment state tracking; unpaid shipments cannot leave draft statuses.
- Issued invoices sent by e-mail with the PDF attached from document storage.
- Business customer accounts authenticated by API key on a dedicated external security chain and rejected on every other authentication path.
- Payments switch, payment deadline and seller billing data in the tenant payment configuration and courier assignment policies in the department configuration.
- Courier and department assignment runs in LogisticsOrchestrator that assign awaiting deliveries to couriers in batches with locking, metrics and recovery, scheduled by Quartz with a clustered JDBC job store.
- Platform jobs for courier assignment orchestration, recovery and cleanup, with department assignment runs visible to platform administrators.
- Courier assignment data in the delivery read model.
- Supplier delivery areas with couriers and supplier validity checks in the supplier API, and carrier vehicle creation in the carrier API.
- MCP commands for couriers and vehicles.
- `LOST` shipment status, login throttling, password policy and refresh token revocation.
- Billing and courier assignment identifiers, immutable `Money` arithmetic and conditional updates in the tenant-filtered repository.
- EventOutbox module with an integration event registry, typed Kafka listeners, domain event translation and a transactional `integration_event_outbox` with retries, a dead-letter topic and OpenTelemetry trace propagation.
- Jaeger, Elasticsearch, Kibana and a Logstash event journal in docker compose that indexes every Kafka topic with its headers.
- OrganizationAnalytics module with a department cost register, performance report and shipment volume forecast (`/analytics`), backed by daily shipment registration and delivery statistics.
- JPEG photo upload endpoint for shipments.
- Repackaging as an incident resolution, department incident statistics and incident handling in ShipmentManagement that adds notes and repacks, returns, cancels or marks shipments as lost.
- Return shipment delivery created when a shipment is marked as returned.
- Supplier deactivation and anonymization events that release substitutes and configurations.

### Changed
- Extracted deliveries from shipments into the hexagonal `logisticsdelivery` context; shipments now read routing data from deliveries.
- Moved recipient signatures from shipments to deliveries.
- Rebuilt AsyncJob and the legacy logistics package as hexagonal DDD modules.
- Terminal requests use tracking numbers instead of shipment ids and are resolved in DeliveryOperation.
- Moved QR code and CSV generators into DocumentStorage and build labels from shipment and delivery contracts.
- Kafka outbox publishes on a dedicated executor with capped exponential backoff and validates tenant headers in the record interceptor.
- Log lines resolve tenant and user from the security context.
- Modeled organization users as a role-based account hierarchy with account levels and audiences.
- Department code is carried explicitly instead of through the deprecated department ownership base class.
- Restricted `/fleet-tracking/**` endpoints to authenticated users.
- Shipments created through MCP no longer send a client price; the price comes from Billing.
- Shipment, delivery, pallet, supplier, tenant, department, pickup-point, audit, mail and invitation events are published as translated integration events through the outbox and consumed by typed listeners instead of direct Kafka sends; ReturningTrackManager uses the outbox with its own table.
- Deliveries track their current department and sync delivery details and pallet tracking numbers into the shipment read model.
- Public shipment creation is limited per client and reroute tokens are limited within a time window.
- Remaining REST controllers are protected with `AccessUserControl` and ReturningTrackManager validates the JWT issuer and audience.
- Route log reads in RouteTrackerFlow are scoped to the current tenant.

### Fixed
- Driver license and dangerous good certification invalidation job for suppliers.
- Bean cycle when reading the platform owner username.
- Unique current delivery target and missing delivery destination department resolution.
- Tenant context leaking between Kafka records.

### Deprecated
- Removed the PathFinder lookup from shipment management in favor of delivery areas.
- Removed the standalone shipment dangerous good table and the deprecated software configuration service.

## [2026.3] - 2026-07-16

### Added
- PickupPointManagement API and implementation modules with pickup-point types, capabilities, shipment-size policies, opening schedules, lifecycle rules and tenant-scoped persistence.
- Pickup-point REST endpoints for creation, editing, status changes, detail lookup, eligibility checks and paginated search by text, street, city, country, network and map bounds.
- Automatic pickup-point coordinate resolution and shipment delivery-department determination through the existing coordinates and routing modules.
- Dedicated `pickup_point_read_model` table synchronized through domain events, application-level integration-event translation, Kafka and a primary-adapter listener.
- Pickup-point identifiers and sender/recipient pickup-point assignments in shipment commands, snapshots, events, entities, read models and API responses.
- Shipment pickup and delivery methods, including pickup-point and locker flows.
- Required target delivery department assignment when a shipment is created.
- `PLANNED` shipment status across shared, delivery, message, organisation and shipment contracts.
- OrganizationChat API and implementation modules with persistent direct conversations, message notifications and WebSocket presence tracking.
- Shipment application results and a result factory for assembling department, route and optional return information before REST mapping.
- Return search, processing and completion operations exposed through the Manager shipment API.
- Tenant-aware domain model across organisation, authorization, departments, shipments, suppliers, returns, processes and devices.
- OrganisationStructure module with tenant aggregate, configuration, management endpoints and provisioning events.
- Initial tenant provisioning for departments and users after tenant creation.
- Tenant identity in JWT claims, current-user/current-tenant APIs and MDC logging context.
- Database changelogs for tenants, tenant configuration, audit tables, process logs, communication logs, shipment read models and supporting dictionaries.
- GeocodingService module with provider configuration, encrypted API keys, geocoding requests, result snapshots and REST API.
- User and role-permission management APIs with tenant-scoped access control.
- Department read model synchronization, numeric department identifiers and map coordinates.
- Kafka domain-event infrastructure, outbox support and shipment lifecycle events.
- RouteTracker integration with JWT authentication, current user context, shipment event consumption and enriched route history data.
- Enriched shipment history service with readable department and user labels.
- Dangerous goods data embedded in shipment APIs, CSV export and tests.
- InPost tracking integration API.

### Changed
- Kept pickup-point state transitions in the domain model while making persistence entities immutable representations mapped from snapshots.
- Moved pickup-point search to its separate read-model entity and table, with tenant filtering provided by `BelongsToTenant` and `TenantFilteredRepository`.
- Reworked pickup-point projection flow to publish a domain event after persistence, translate it in the application layer and synchronize the read model through Kafka.
- Replaced client-provided pickup-point coordinates with automatic address-based resolution.
- Changed shipment loading ports to return application results instead of exposing `Shipment` to primary adapters.
- Centralized shipment result construction and delivery-department-code resolution in `ShipmentResultFactory`.
- Routed return list and status requests through Manager and the generic `ExternalFeignClient` integration.
- Limited return-detail lookup to shipments in `RETURN` status and made optional return enrichment tolerant of ReturningTrackManager outages.
- Added the `CREATED -> PROCESSING -> COMPLETED` return lifecycle while preserving cancellation rules.
- Renamed module implementations from `Core` to `Impl`.
- Scoped common repositories, process logs, suppliers, shipments, returns and departments by tenant context.
- Reworked authentication responses, refresh-token handling and auth cookie configuration.
- Refactored supplier handling with delivery area, department code, vehicle and supported package type updates.
- Refactored geocoding and PathFinder integration around configurable providers.
- Extracted RouteTracker from embedded shipment processing and moved tracking communication to external services.
- Reworked RouteTracker request contracts to use identifiers instead of code-based lookup values.
- Removed the legacy RouteLogger module from application configuration and the Maven reactor.
- Updated Docker, Eureka, Gateway, CORS and local development configuration.

### Fixed
- Pickup-point read-model synchronization after restart and map searches by street, city and bounding box.
- Persistence of the recipient delivery pickup-point identifier on newly created shipments.
- Pickup-point lookup support used by clients to present point codes instead of raw UUIDs.
- Shipment response mapping failures caused by stale generated MapStruct implementations and constructor signature changes.
- Shipment detail loading when ReturningTrackManager is unavailable for shipments without returns.
- Manager return-processing endpoints required by clients that must not call ReturningTrackManager through the gateway directly.
- Shipment department country mapping.
- Route detail ownership persistence in RouteTracker.
- Kafka and Docker configuration problems.
- Authentication and architecture tests after tenant, Kafka and RouteTracker refactors.
- Voronoi, supplier, process hub and database fixtures after the read-model changes.

### Deprecated
- Legacy RouteLogger API, DTOs, adapters, events, ports and module descriptors.
- Obsolete shipment assignment events and old route-history notifier.
- Legacy dangerous goods standalone module.

## [2026.2] - 2026-03-16

### Added
- Authorization API support required by the GUI.
- Tracking numbers and device-related methods for shipment and terminal flows.
- WSDL endpoint for external device communication.
- Device pairing from UI and device port implementations.
- Feign clients and generic Feign client infrastructure.
- Language support in API responses.
- Logistics availability, aspects, configuration and read model.
- Process logs for delivery operations.
- Finished delivery reject process with tests.

### Changed
- Device identifiers migrated to string values.
- Department code handling updated.
- Shipment and delivery reject APIs aligned with the new logistics flow.

### Fixed
- Liquibase configuration.
- XSD for redirect-domain removal.
- Shipment and device tests.

### Deprecated
- Redirect domain.

## [2026.1] - 2026-02-03

### Added
- ProcessHub implementation with JPA adapters, events, ports and test endpoints.
- Communication log methods and process-log read/write support.
- Finish-process handling.
- Delivery-shipment flow.
- Shipment tracking numbers and external identifiers.
- JWT/test profile settings for the 2026 branch.

### Changed
- Return token handling.
- Domain context naming.
- Application profiles and Liquibase setup.
- Device identifiers prepared for string-based handling.

### Fixed
- Application startup.
- Architecture tests.
- Communication log persistence.
- Tests after profile and device-id changes.

### Deprecated
- Microservice exclusions that are no longer part of the monolith runtime.

## [2025.3] - 2026-01-03

### Added
- Gateway module and Spring Boot 3.5.5 upgrade.
- Dangerous goods domain and API methods.
- SupplierServiceManagement, CrossLogistics, TransportAssets and DriverHub modules.
- ReturningTrackManager cancellation and completion flows with JWT context.
- Department administration features, including admin-user creation, identification-number change and activate/deactivate support.
- Refresh-token controller and authentication context refactor.
- Supplier domain with API DTOs, base repositories, common identifiers, device assignment and supported package types.
- Driver license, certification and supplier validation jobs.
- Returning shipment call and country-code validation for shipments.
- ProcessHub/process-log module and XSD support.
- External route and return identifiers for shipments.

### Changed
- Refactored department, authorization, pallet and user domains.
- Moved supplier domain to the new supplier module.
- Reworked returnings and shipment return integration.
- Updated PathFinder and shipment events.
- Changed country-code handling and Voronoi integration.

### Fixed
- Swagger configuration.
- Authorization and returning tests.
- QR code generation.
- Architecture tests.
- Voronoi processing and route tracking updates.

### Deprecated
- Older returning implementation inside the monolith.
- Obsolete supplier and department events/fields replaced by the new modules.

## [2025.2] - 2025-09-01

### Added
- Signature microservice separation and shipment signature support.
- Dangerous goods, prices, shipment priorities and country data for shipments.
- Person entity and person update flow.
- Shipment events.
- Country availability and signature availability services.
- Communication with RouteTracker from shipment flows.

### Changed
- Moved shipment API handling and creation flow.
- Updated route tracker database schema and configuration.
- Updated person and country models.
- Changed authentication integration for the release.

### Fixed
- Process flow and SQL scripts.
- Architecture tests.
- Shipment and validation issues around new country/signature data.

### Deprecated
- Old embedded Signature module location.

## [2025.1] - 2025-04-14

### Added
- DevicePair, Device and DeviceVersion repository migrations and tests.
- Delivery reject domain with validation, process type handling and device validation.
- Active flag for departments.
- Signature module and initial signature preparation.
- LogisticsOrchestrator module.
- CrossLogistics module.
- Device settings, device handler, update agent and update events.
- Empty pallet and seal number services.
- Currency and extended shipment data.

### Changed
- Renamed SupplyOperation to DeliveryOperation.
- Renamed Generator to DocumentManager.
- Moved delivery domain to LogisticsOrchestrator.
- Refactored return token, pallet handling, missed delivery and device pairing domains.
- Changed device user identifiers from `userId` to `username`.

### Fixed
- Device ID handling.
- Route tracking for device information.
- SQL scripts.
- Device pairing and terminal user handling.
- Tests after logistics and missed-domain refactors.

### Deprecated
- Redirect and reroute controllers from the old flow.
- Unused delivery reject requests/responses and adapters.

## [2024.7] - 2024-12-31

### Added
- New module Terminal
- Pairing devices
- Updating devices versions
- Delivery return
- Delivery reject
- Delivery missed
- New endpoint for deliveries
- New ShipmentManagement module
- New DepartmentService module
- New MessageProvider module
- Signatures for shipments

### Changed
- Update Spring Boot to version 3.4.1
- Software Configuration separated
- RouteTrackerFlow separated
- PalletHandlingManager separated
- Device request and response
- Reimplemented Shipment module
- Change Parcel id to Shipment id
- Rename depot to department

### Fixed
- Bugs with deliveries
- Problems with request and response from device

### Deprecated
- Reroute and redirect processes
- Old Device module

## [2024.6] - 2024-09-26

### Added
- Add PalletHandlingManager module

### Changed
- Zebra device properties
- Request and response of device
- Update Spring Boot to version 3.3.4
- Refactor tests

### Fixed
- Bugs

## [2024.5] - 2024-06-02

### Added
- Route logger module
- Route Tracker separate application
- Logging routes

### Changed
- Route process
- Delivery missed domain

## [2024.4] - 2024-05-04

### Added
- Extend delivery missed domain
- Route logger for logging informations via events
- Secondary adapters for route logging
- Module for Route logging

### Changed
- Route process
- Delivery missed domain

### Fixed
- Terminal requests not logging


## [2024.3] - 2024-04-06

### Added
- Delivery missed domain
- Route logger for logging informations via events
- Secondary adapters for route logging
- New process type
- Determination for parcel status
- Module for E2E tests

### Changed
- Route process
- Delivery domain
- Depot model extended
- Dummy data for depots

### Fixed
- -------

### Deprecated
- -------


## [2024.2] - 2024-02-05

### Added
- FFT-439 Add fields for depot
- New endpoints for saving information about route record

### Changed
- Route process
- Initialize in zebra module
- Delete old route controller

### Fixed
- Conflict between SoftwareConfig and main Application

### Deprecated
- -------

## [2024.1] - 2024-01-01

### Added
- FFT-385 isActive status for suppliers
- FFT-424 Adapter in ZebraIntegration module for initializing routes
- FFT-436 Delivery return conntection to return token domain in DeliveryReturnServiceAdapter
- FFT-443 Build SoftwareConfiguration module
- FFT-447 Create 'delivery-create' domain
- Finish epic for delivery protection

### Changed
- Update Spring Boot to version 3.2.2
- Update Java to version 21

### Fixed
- Problems with sending requests via RestClient between modules

### Deprecated
- Old route process - to be deleted in 2024.2
