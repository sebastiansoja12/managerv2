# Manager 2.0 Backend

[English](README.md) | [Polski](README.pl.md) | **Deutsch**

**Vorabversion 1.0.0-RC - 26. November 2026**

Manager 2.0 ist ein Java-21-/Spring-Boot-Backend für Lager- und Logistikprozesse.
Das Repository ist ein Maven-Projekt mit mehreren Modulen. Die Hauptanwendung ist
das Modul `Application`, das die Domänenmodule zu einer API unter `/v1/api`
zusammenführt.

## Produktionsumgebung

Die Produktionsumgebung läuft unter **https://app.managerv2.net**.

- AWS `eu-north-1`: Ein EC2-Host betreibt mit Docker Compose `Application`, `ReturningTrackManager`,
  `RouteTrackerFlow`, `PalletHandlingManager`, die GUI (nginx), Redis, Kafka und MongoDB.
- PostgreSQL ist Aurora Serverless v2 (Datenbanken `manager`, `rm`, `rt`). Die Dienste melden sich mit IAM-Tokens
  über den AWS Advanced JDBC Wrapper an, ohne Passwörter.
- Cloudflare leitet die Domain weiter und stellt das öffentliche Zertifikat bereit. Der Host nimmt nur Verkehr von
  Cloudflare an, nginx nutzt ein Cloudflare-Origin-Zertifikat.
- Die Infrastruktur ist Terraform in `infra/terraform`, der Container-Stack liegt in `infra/ec2`. Das Deployment läuft über
  `scripts/aws/build-and-push.sh`; es baut die JARs und die GUI, lädt die Images in ECR hoch und startet den Host
  über SSM neu.
- Nicht bereitgestellt: Eureka, Gateway (stattdessen leitet nginx `/gateway/<dienst>/` weiter) und DeliveryProtection.

## Über das Backend

Manager 2.0 steuert die tägliche Arbeit eines Paketlogistik-Betreibers. Das
Backend verwaltet den Lebenszyklus einer Sendung von der Erfassung über Sortierung,
Palettentransport und Zustellung bis zu Retouren und Annahmeverweigerungen und
bestimmt, welche Niederlassung eine Sendung zustellt und welchen Weg sie durch das
Zustellnetz nimmt. Außerdem verwaltet es die Organisation selbst: Betreiber,
Niederlassungen mit ihren Zustellgebieten und Lagerplänen, Abhol- und
Paketstationen, Benutzer, Rollen und gekoppelte Terminals. Kuriere und
Lagermitarbeiter scannen Pakete auf mobilen Terminals über einen SOAP-Endpunkt,
die Büromitarbeiter nutzen die React-GUI über REST.

Die Domänenmodule kommunizieren über Integrationsereignisse auf Kafka, übersetzt aus ihren
internen Domänenereignissen, sodass Lesemodelle,
Audit-Log, Prozessprotokolle und E-Mail-Benachrichtigungen ohne enge Kopplung
aktuell bleiben. Jede Anfrage läuft im Kontext genau eines Betreibers, wodurch die
Daten verschiedener Unternehmen getrennt bleiben. Über einen MCP-Server
können KI-Assistenten Sendungen, Routen, Zustellungen, Prozesse, Geräte, Niederlassungen,
Kuriere und Konfiguration abfragen und, mit Managerrechten, ändern.

## Screenshots

| | |
| --- | --- |
| [![OpenAPI-Dokumentation in Swagger UI](docs/screenshots/swagger.png)](docs/screenshots/swagger.png) | [![In Eureka registrierte Dienste](docs/screenshots/eureka.png)](docs/screenshots/eureka.png) |
| **Swagger UI**: OpenAPI-Dokumentation unter `/v1/api/swagger-ui/index.html` | **Eureka**: Manager, Gateway und zugehörige Dienste, registriert auf Port `8761` |

[![Kafka-Topics in Kafka UI](docs/screenshots/kafka-topics.png)](docs/screenshots/kafka-topics.png)

**Kafka UI**: Topics der Integrationsereignisse (Sendungen, Zustellungen, Paletten, Retouren, Audit-Log) mit ihren Dead-Letter-Topics, im Docker-Stack auf Port `8090` erreichbar.

## Hexagonale Architektur

Die Fachmodule folgen der hexagonalen Architektur (Ports und Adapter). Beispiel: das Sendungsmodul
(`ShipmentManagementImpl`).

[![Hexagonale Architektur des Sendungsmoduls](docs/architecture/hexagonal-shipment.de.png)](docs/architecture/hexagonal-shipment.de.png)

1. Ein primärer Adapter (REST-Controller, Kafka-Listener, `ShipmentApiServiceAdapter`) nimmt die Anfrage an und ruft einen primären Port auf (`ShipmentPort`).
2. Ein Anwendungsdienst (`ShipmentCreationService`) führt die Operation auf dem Aggregat `Shipment` aus.
3. Speichern, Bepreisung und Ereignisveröffentlichung laufen über sekundäre Ports (`ShipmentRepository`, `ShipmentPricingServicePort`, `DomainEventPublisher`).
4. Sekundäre Adapter implementieren die sekundären Ports (JPA, Billing, Kafka-Outbox).
5. Domänenereignisse (`ShipmentCreated`) werden in Integrationsereignisse übersetzt (`ShipmentIntegrationEventTranslator` → `ShipmentCreatedIntegrationEvent`), und nur diese gehen über die Outbox an Kafka, siehe [Domänen- und Integrationsereignisse](#domänen--und-integrationsereignisse).

Regeln: `AGENTS.md`. `ArchitectureTest` prüft die Grenzen.

## Domänen- und Integrationsereignisse

Ein **Domänenereignis** (`DomainEvent`) ist eine interne Tatsache eines Kontexts, zum Beispiel
`DeliveryCreated`. Es liegt in `*.domain.event`, wird im Prozess veröffentlicht und verlässt das
Modul nie. Ein **Integrationsereignis** (`IntegrationEvent`) ist der öffentliche, versionierte
Vertrag zwischen Modulen, zum Beispiel `DeliveryCreatedIntegrationEvent` in
`LogisticsOrchestratorApi`. Nur Integrationsereignisse werden an Kafka gesendet; jedes Topic in
Kafka UI enthält Integrationsereignisse.

Die Übersetzung läuft so ab:

1. Ein Anwendungsdienst ändert und speichert ein Aggregat und veröffentlicht danach ein
   Domänenereignis über `DomainEventPublisher`. `SpringDomainEventPublisher` gibt es an Springs
   `ApplicationEventPublisher` weiter, synchron und innerhalb der Geschäftstransaktion.
2. `DomainEventTranslationBridge` empfängt jedes `DomainEvent` und fragt
   `IntegrationEventTranslationRegistry` nach seinen Übersetzungen. Übersetzer sind Beans in
   `*.application.listener` (zum Beispiel `DeliveryIntegrationEventTranslator`,
   `DeliveryAuditLogTranslator`, `SupplierIntegrationEventTranslator`) mit Methoden, die mit
   `@IntegrationEventTranslation` markiert sind: ein Parameter `DomainEvent`, als Ergebnis ein
   `IntegrationEvent` oder eine Sammlung davon, `null`, wenn nichts veröffentlicht werden soll. Die
   Registry prüft die Signaturen beim Start. Mehrere Übersetzer können dasselbe Domänenereignis
   behandeln, sodass eine Änderung ein Modulereignis und einen `AuditLogEntryIntegrationEvent`
   erzeugen kann.
3. Jedes Integrationsereignis deklariert Typ, Version und Topic mit
   `@IntegrationEventType(value = "delivery.created", version = 1, topic = DeliveryTopics.EVENTS)`.
4. `IntegrationEventPublisher` (`IntegrationEventOutboxAdapter`) verlangt die laufende Transaktion
   (`Propagation.MANDATORY`) und speichert das Ereignis mit Metadaten und Tracing-Headern in der
   Outbox-Tabelle. Eine zurückgerollte Geschäftsoperation veröffentlicht ihre Ereignisse daher nie.
5. Nach dem Commit sendet `OutboxRelay` die gespeicherten Ereignisse an Kafka: in Batches, unter
   einer PostgreSQL-Sperre (`PostgresOutboxRelayLock`), geordnet pro Schlüssel, mit begrenztem
   exponentiellem Backoff (`OutboxRetryPolicy`). Ereignisse, deren Wiederholungen erschöpft sind,
   landen in `outbox.dead` (`KafkaOutboxDeadLetterAdapter`). Die Systemvariable `outbox.publisher`
   schaltet zwischen dem Relay (`RELAY`) und Change Data Capture (`DEBEZIUM`) um.
6. Konsumenten in anderen Modulen empfangen das typisierte Ereignis über
   `@IntegrationEventListener(group = "...")`, zum Beispiel `MailKafkaListener` oder
   `AuditLogKafkaEventListener`. Jede Gruppe hat eigene Retry- und Dead-Letter-Topics
   (`<topic>.<group>.retry-<n>`, `<topic>.<group>.dlt`, siehe `IntegrationEventRetryTopics`).

**Konsistenzgarantie:** Das Speichern der Ressource und das Speichern ihres Ereignisses in der Outbox
sind eine Datenbanktransaktion. Es gibt keinen Zustand, in dem sich die Ressource geändert hat, ihr
Ereignis aber verloren ging, und kein Ereignis über eine Änderung, die nie gespeichert wurde. Kafka
ist nicht Teil dieser Transaktion; das Relay liefert die Ereignisse danach aus (at-least-once),
daher kann ein Konsument dasselbe Ereignis mehr als einmal erhalten.

Ein Integrationsereignis besteht aus einer mit `@IntegrationEventType` annotierten Klasse im `Api`-Modul des
besitzenden Moduls (`*.api.event`), einer `@IntegrationEventTranslation`-Methode im Übersetzer des Moduls und
einer `@IntegrationEventListener`-Methode in jedem empfangenden Modul.

## Technologie

- Java 21
- Maven-Build mit mehreren Modulen
- Spring Boot 4.1.2
- Spring Cloud 2025.1.4
- Spring Web, Security, Validation, Actuator und OpenFeign
- Spring Data JPA/JDBC, Liquibase und PostgreSQL
- Kafka für Integrationsereignisse (transaktionaler Outbox) und die Synchronisierung des Sendungs-Lesemodells
- Service Discovery mit Eureka und ein schlanker Gateway-Dienst
- MapStruct und springdoc OpenAPI

## Hauptmodule

| Modul | Zweck |
| --- | --- |
| `Application` | Spring-Boot-Hauptanwendung auf Port `8080`, API-Kontext `/v1/api`. |
| `Authorization` | Anmeldung, JWT-/Cookie-Authentifizierung, Refresh-Tokens, Kontext des aktuellen Benutzers/Betreibers und Berechtigungen. |
| `OrganisationStructure` | Betreiberverwaltung, Betreiberkonfiguration, Bereitstellung der Anfangsdaten eines Betreibers und Niederlassungen (Kennungen, Koordinaten und Synchronisierung des Lesemodells). |
| `ShipmentManagement` | Sendungen, Gefahrgut, Abhol- und Zustellarten, Zuordnung von Abholstationen, Retourenübersichten, Sendungsstatus, Notizen, Dokumentlinks und Tracking-Integrationen. |
| `PickupPointManagement` | Aggregat der Abholstation, Lebenszyklus, Adress-Geokodierung, betreiberbezogene Persistenz, aus Kafka projiziertes Suchmodell und REST-API. |
| `OrganizationChat` | Dauerhafte Direktunterhaltungen, Suche nach Benutzern der Organisation, WebSocket-Präsenz und Nachrichtenbenachrichtigungen. |
| `DeliveryOperation` | Abwicklung von Zustell-, Retouren- und Ablehnungsprozessen. |
| `LogisticsOrchestrator` | Koordinationsschicht für Logistikabläufe. |
| `ProcessHub` | Prozessprotokolle und Prozessdetails für die GUI. |
| `DepartmentMap` | Niederlassungspläne (`department_maps`, Elemente), Belegung von Lagerplätzen mit optimistischem Sperren, Palettenplatzierung, Reservierungen und Standortverlauf (`/department-maps`). |
| `Device` | Gerätekopplung, Geräteprüfung und Zugriffsprüfung für Terminals/Geräte. |
| `AuditLog` | Gemeinsames betreiberbezogenes Audit-Log (`/audit-log`): was getan wurde (Ressource, Aktion, geänderte Felder) und wer es getan hat (Benutzer, Niederlassung). Module übersetzen ihre Domänenereignisse in `AuditLogEntryIntegrationEvent`, veröffentlichen sie über den Kafka-Outbox (`audit-log.entries`), und `AuditLogKafkaEventListener` speichert sie idempotent nach Ereignis-ID. |
| `McpServer` | MCP-Server (`/v1/api/mcp`), über den KI-Assistenten Sendungen, Zustellungen, Niederlassungen, Kuriere und Konfiguration abfragen und ändern. |
| `Billing` | Preislisten, Sendungsangebote, Zahlungen am Schalter und über Stripe, Erstattungen, Rechnungen mit Korrekturen per E-Mail sowie Geschäftskunden mit API-Key-Authentifizierung (`/billing`, `/external/payments`). |
| `DriverHub` | Frachtführer, Fahrer, Fahrzeuge der Frachtführer sowie Zuordnung von Fahrzeugen und Geräten zu Kurieren (`/carriers`, `/drivers`). |
| `DeliveryNetwork` | Zustellnetz des Betreibers mit Verbindungen zwischen Niederlassungen (`/delivery-networks/current`). |
| `PalletManagement` | Paletten, Palettendokumente, Frachtführerzuordnung, Palettentransporte und Entladung (`/pallets`). |
| `IncidentManagement` | Sendungsvorfälle: Meldung, Zuweisung, Kommentare, Lösung, Wiedereröffnung und Statistiken (`/incidents`). |
| `FleetTracking` | Tracking-Sitzungen der Fahrer, Erfassung von GPS-Positionen, letzte bekannte Fahrzeugpositionen und Routenverlauf (`/fleet-tracking/sessions`). |
| `OrganizationAnalytics` | Leistungsvergleich der Niederlassungen, Kostenregister und Sendungsprognose (`/analytics`). |
| `PlatformAdministration` | Werkzeuge für Plattformbetreiber: Betreiberbenutzer, Niederlassungen, Zugangssperren, Neuaufbau von Lesemodellen, Datenexport und -löschung, Ankündigungen, Systemstatus, Wartungsmodus, Plattform-Auditprotokoll und Jobs zur Kurierzuweisung. |
| `AsyncJob` und `EventOutbox` | Hintergrundjobs und der Kafka-Outbox mit Wiederholungen und begrenztem exponentiellem Backoff. |
| `SupplierServiceManagement` | Lieferanten, Pakettypen, Zustellgebiete, Fahrzeugdaten und Lieferantenaktualisierungen. |
| `GeocodingService` | Konfiguration des Geokodierungsanbieters und Geokodierungs-API. |
| `PathFinder` und `DestinationDetermination` | Routenplanung, Bestimmung der Zustellniederlassung, Adresskoordinaten und Gebietsberechnung. |
| `DocumentStorage` | Werkzeuge zur Barcode- und CSV-Erzeugung sowie gemeinsame betreiberbezogene Dokumentablage (`DocumentStorageApi` und `DocumentStorageImpl`). |
| `MessageProvider` und `MailService` | Nachrichteninfrastruktur; Kafka-gesteuerte E-Mail-Benachrichtigungen aus mehrsprachigen Datenbankvorlagen. |
| `Common` | Gemeinsame Value Objects, Enums, Exceptions, Repository-Hilfen, Betreiberkontext und Sicherheitswerkzeuge. |
| `Gateway` | Gateway-Dienst auf Port `8088`; leitet Anfragen an den Manager und zugehörige Dienste weiter. |
| `EurekaServer` | Eureka-Server auf Port `8761`. |
| `ArchitectureTest` und `E2E` | Module für Architektur- und End-to-End-Tests. |

Einige ältere oder dienstspezifische Verzeichnisse sind noch im Repository
vorhanden, gehören aber nicht zum aktiven Maven-Root-Reactor, z. B. `Terminal`,
`PaymentManagement`, `Properties` und einzelne `target`-Verzeichnisse.

## Lokale Konfiguration

Das Standardprofil ist `dev`.

Wichtige Standardwerte aus `Application/src/main/resources`:

- API-Port: `8080`
- API-Kontextpfad: `/v1/api`
- Datenbank: `jdbc:postgresql://localhost:5432/dev`
- Datenbankbenutzer/-passwort: `postgres` / `postgres`
- Liquibase-Changelog: `classpath:/changelog/db.changelog-master.xml`
- Eureka-URL: `http://localhost:8761/eureka/`
- Kafka-Bootstrap-Server: `localhost:9092`
- Erlaubter CORS-Ursprung der GUI: `http://localhost:3000`

Das PostgreSQL-Skript `docker/postgresql/init/01-create-databases.sql` legt die
Datenbanken `dev`, `rm` und `rt` an.

Häufig genutzte Umgebungsvariablen:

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
- `JWT_PRIVATE_KEY` (RSA PKCS#8 in Base64, nur Authorization) und `JWT_PUBLIC_KEY` (X.509 in Base64, jeder Dienst, der Tokens prüft)
- `AUTH_CORS_ALLOWED_ORIGINS`
- `CREDENTIALS_ENCRYPTION_KEY`
- `BILLING_PAYMENT_GATEWAY`, `BILLING_FAKE_GATEWAY_URL`, `BILLING_PAYMENT_SUCCESS_URL`, `BILLING_PAYMENT_CANCEL_URL`
- `STRIPE_SECRET_KEY`, `STRIPE_WEBHOOK_SECRET`

### Abrechnung und Kurierzuweisung

`Billing` bepreist Sendungen anhand von Preislisten aus der Datenbank und verfolgt ihren Zahlungsstatus; unbezahlte
Sendungen können die Entwurfsstatus nicht verlassen. `BILLING_PAYMENT_GATEWAY` wählt das Zahlungsgateway: `fake`
(in den Profilen `dev` und `test` gesetzt, ein lokales Test-Gateway unter `POST /billing/dev/fake-gateway`) oder
`stripe` (Testmodus, mit `STRIPE_SECRET_KEY` und `STRIPE_WEBHOOK_SECRET`); ohne Wert startet die Anwendung nicht.

Kurierzuweisungsläufe in `LogisticsOrchestrator` weisen Zustellungen, die auf einen Kurier warten, je Niederlassung
in Stapeln zu. Geplant werden sie von Quartz mit einem geclusterten JDBC-Jobspeicher:

- `MANAGER_COURIER_ASSIGNMENT_CRON` (alle 30 Minuten), `MANAGER_COURIER_ASSIGNMENT_RECOVERY_CRON` (alle 5 Minuten),
  `MANAGER_COURIER_ASSIGNMENT_CLEANUP_CRON` (täglich um Mitternacht)
- `MANAGER_COURIER_ASSIGNMENT_WORKERS`, `MANAGER_COURIER_ASSIGNMENT_QUEUE_CAPACITY`, `MANAGER_COURIER_ASSIGNMENT_RUN_LEASE`,
  `MANAGER_COURIER_ASSIGNMENT_RUN_MAX_RETRIES`, `MANAGER_COURIER_ASSIGNMENT_RUN_PENDING_RECOVERY_DELAY`,
  `MANAGER_COURIER_ASSIGNMENT_RUN_RETENTION`, `MANAGER_COURIER_ASSIGNMENT_TRANSACTION_TIMEOUT_SECONDS`

### E-Mail-Benachrichtigungen

`MailService` empfängt Integrationsereignisse zu Sendungen aus Kafka in `MailKafkaListener`
(`shipment.created`, Statusänderungen aus `shipment.events`, `shipment.out-for-delivery`, `shipment.delivered`,
`shipment.reroute.requested`), bildet jedes Ereignis auf allgemeine `MailRequest`s ab (Vorlagenschlüssel, Empfänger,
Sprache, Variablen) und versendet sie per SMTP. Die Mailtexte stehen nicht im Code, sondern in der Tabelle
`mail_templates` (`template_key`, `locale`, `subject`, `body`), die Liquibase auf `pl`, `en` und `de` befüllt.
Vorlagen verwenden Platzhalter `{{variable}}` und optionale Abschnitte `{{#variable}}...{{/variable}}`.
Eine Anfrage ohne Vorlage wird übersprungen; eine neue Vorlagenzeile aktiviert also eine neue Benachrichtigung
(z. B. `shipment.status.prepared.recipient`). Die Sprache des Empfängers wird aus dem Ländercode der Partei
(`MAIL_COUNTRY_LOCALES`) bestimmt, mit Rückfall auf die Sprache und danach auf `MAIL_DEFAULT_LOCALE`.

Lokal schickt das Profil `dev` jede E-Mail an MailHog (SMTP `localhost:1025`, Weboberfläche
http://localhost:8025, Dienst `mailhog` in `docker.compose.yml`), sodass keine E-Mail den Rechner verlässt.
Ein echter SMTP-Server wird in `application-local.properties` konfiguriert (Vorlage:
`application-local.properties.example`; von git ignoriert, vom Profil `dev` aus dem Arbeitsverzeichnis oder
dessen Elternverzeichnis importiert). Umgebungsvariablen überschreiben beide Dateien.

- `MAIL_ENABLED` (standardmäßig `false`, im Profil `dev` `true`; bei `false` werden E-Mails nur protokolliert)
- `MAIL_HOST`, `MAIL_PORT`, `MAIL_USERNAME`, `MAIL_PASSWORD`, `MAIL_SMTP_AUTH`, `MAIL_SMTP_STARTTLS`, `MAIL_SMTP_SSL`
- `MAIL_FROM_ADDRESS`, `MAIL_FROM_NAME`
- `MAIL_DEFAULT_LOCALE`, `MAIL_UNMAPPED_COUNTRY_LOCALE`, `MAIL_COUNTRY_LOCALES`
- `MAIL_TRACKING_URL`, `MAIL_SHIPMENT_EDIT_URL`

## Bauen und Starten

Alle aktiven Maven-Module:

```bash
mvn clean package
```

Haupt-API des Backends:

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

Tests eines einzelnen Moduls:

```bash
mvn -pl ShipmentManagement/ShipmentManagementImpl -am test
```

## Docker

Compose-Stack, gestartet aus dem Wurzelverzeichnis des Repositorys:

```bash
docker compose -f docker.compose.yml up -d
```

Anhalten aller Dienste, wobei Container und Datenbank-Volumes erhalten bleiben:

```bash
docker compose -f docker.compose.yml stop
```

`docker compose -f docker.compose.yml start` startet die vorhandenen Container erneut.
`docker compose -f docker.compose.yml down` entfernt die Container und das Netzwerk des Stacks; benannte
Datenbank-Volumes bleiben erhalten, solange nicht `--volumes` angegeben wird.

Der Stack ist in `docker.compose.yml` unter dem Projektnamen `managerv2` definiert. Er enthält PostgreSQL,
MongoDB, Redis, ZooKeeper, Kafka, Kafka UI, Debezium Connect, MailHog (http://localhost:8025), Jaeger,
Elasticsearch, Kibana, das `event-journal` (Logstash, das jedes Kafka-Topic samt Headern in die
Elasticsearch-Indizes `manager-events-*` schreibt, durchsuchbar in Kibana), Ollama, Eureka, Gateway,
Returning Manager und Route Tracker. Die Hauptanwendung `Application` läuft außerhalb des Stacks (siehe
Bauen und Starten).

Das Wurzel-`Dockerfile` und `Application/Dockerfile` bauen beide das Jar der
Hauptanwendung `Application` und stellen Port `8080` bereit.

```bash
docker build -t manager-v2-backend .
```

Separate Dockerfiles gibt es für:

- `Gateway` auf Port `8088`
- `EurekaServer` auf Port `8761`

## Impersonation

Ein Plattformbetreiber kann im Namen des Superadmins eines Betreibers in dessen Anwendung arbeiten, z. B. um bei der
Konfiguration zu helfen. Dafür ist immer die Einwilligung des Betreibers nötig:

1. Der Plattformbetreiber fordert die Einwilligung mit `POST /operators/{operatorId}/impersonation-consents` an
   (optionaler Grund, bis zu 500 Zeichen, für den Betreiber sichtbar). Eine Anfrage gilt 24 Stunden; solange sie offen
   ist, liefert eine neue Anfrage die bestehende zurück. `GET /operators/{operatorId}/impersonation-consents/latest`
   liefert ihren Status.
2. Die Superadmins des Betreibers erhalten die Anfrage per WebSocket (`/user/queue/impersonation-consents`) und
   entscheiden unter `/impersonation-consents` (`/pending`, `/active`, `/{consentId}/approve`, `/reject`, `/revoke`).
   Der Zugriff wird für 30, 60, 120, 240 oder 480 Minuten gewährt und kann jederzeit widerrufen werden. Diese
   Entscheidungen sind aus einer Impersonationssitzung heraus nicht möglich.
3. Mit einer erteilten Einwilligung meldet `POST /platform/auth/impersonations` den Plattformbetreiber als aktiven
   Superadmin des Betreibers an. Es wird nur ein Zugriffs-Cookie ausgegeben und das Refresh-Cookie gelöscht, daher kann
   die Sitzung nicht verlängert werden. Das JWT enthält `impersonatedBy`, `impersonatedByUsername` und
   `impersonationConsentId` und läuft nach höchstens 30 Minuten ab, nie später als der gewährte Zugriff.
4. Jede Anfrage prüft die Einwilligung und das Konto des Plattformbetreibers erneut, ein Widerruf oder Ablauf beendet
   die Sitzung also sofort. `GET /auth/me/impersonation` liefert den impersonierenden Plattformbetreiber oder `204`
   außerhalb einer Impersonation.

Impersonation funktioniert auch für Betreiber mit inaktivem Status. Der Wartungsmodus kann aus einer
Impersonationssitzung nicht geändert werden. Jede schreibende Anfrage (`POST`, `PUT`, `PATCH`, `DELETE`) während der
Impersonation wird mit Plattformbetreiber, Betreiber und impersoniertem Benutzer im Plattform-Auditprotokoll
gespeichert. Einwilligungen werden in `impersonation_consents` gespeichert.

## MCP-Server

`McpServer` stellt unter `/v1/api/mcp` einen zustandslosen MCP-Endpunkt bereit (Spring AI MCP Server, Streamable HTTP).
Anfragen werden ausschließlich mit einem eigenen MCP-Schlüssel authentifiziert, der als
`Authorization: Bearer <mcp-key>` gesendet wird. MCP-Schlüssel beginnen mit `mcp_`, werden unabhängig von
API-Schlüsseln verwaltet und gelten nur am MCP-Endpunkt; REST-Endpunkte lehnen sie ab, der MCP-Endpunkt lehnt
API-Schlüssel und JWTs ab. Erzeugt wird ein Schlüssel mit `POST /v1/api/auth/me/mcp-keys` (Body `name`, optional
`expiresAt`; Authentifizierung über SHA-256-Hash, Anzeige über eine AES-GCM-verschlüsselte Kopie), aufgelistet mit `GET`
und widerrufen mit `DELETE /v1/api/auth/me/mcp-keys/{mcpKeyId}`. Ein Benutzer hat einen aktiven MCP-Schlüssel
(`users.mcp_key_id`); ein neuer Schlüssel widerruft den vorherigen. Fehlende, unbekannte, widerrufene oder abgelaufene
Schlüssel ergeben `401`. Das Sperren eines Betreibers und das Widerrufen von Sitzungen machen auch früher ausgestellte
MCP-Schlüssel ungültig. Für eine Übergangszeit akzeptiert `API_EXPOSURE_MCP_LEGACY_API_KEY_ENABLED=true` weiterhin
API-Schlüssel am MCP-Endpunkt (Standard `false`).

Schlüssel werden in der GUI unter **Benutzerprofil → MCP-Schlüssel** erstellt und widerrufen. Schlüssel sind maskiert; die Augentaste zeigt sie fünf Sekunden an. Beim Verlassen des Fensters werden sie ausgeblendet. Unter **Benutzer → MCP-Zugriff** können Administratoren MCP
sperren, Schlüssel widerrufen und je Bereich `NONE`, `READ` oder `WRITE` (Lesen und Schreiben) festlegen. Es gilt der
bestehende Verwaltungsbereich. Eine Sperre widerruft Schlüssel und verhindert neue; die Reaktivierung stellt keine wieder her.
`GET /auth/me/mcp-keys/access` liefert die eigene Richtlinie, `GET`/`PUT /users/{userId}/mcp-access` liest/ersetzt
Benutzerrichtlinien und `DELETE /users/{userId}/mcp-keys` widerruft deren Schlüssel ohne Richtlinienänderung.
Beispiel: `{"enabled":true,"modules":{"SHIPMENTS":"READ"}}`; nicht angegebene Bereiche werden gesperrt.
Bereiche: `PROFILE`, `SHIPMENTS`, `PROCESSES`, `DEVICES`, `DEPARTMENTS`, `DELIVERIES`, `COURIERS`, `CONFIGURATION`.
Liquibase erstellt `mcp_access_policies` und `mcp_module_permissions`. Ohne Richtlinie bleibt der bisherige Zugriff.
Rolle und `MCP_WRITE_ENABLED` gelten weiterhin. `tools/list` verbirgt gesperrte Werkzeuge; jeder Aufruf prüft erneut.
Ein MCP-Client sieht geänderte Berechtigungen, sobald er seine Werkzeugliste aktualisiert.

`POST /auth/me/mcp-keys/{mcpKeyId}/reveal` zeigt nur den eigenen aktiven MCP-Schlüssel.
`POST /auth/me/api-key/reveal` bietet dieselbe Funktion für API-Schlüssel. Antworten verwenden `Cache-Control: no-store`.
Verschlüsselung über `CREDENTIALS_ENCRYPTION_KEY`; Migrationen ergänzen `mcp_keys.encrypted_secret` und
`users.encrypted_api_key`. Metadaten enthalten keine Geheimnisse; ein Widerruf entfernt die verschlüsselte Kopie.
Ältere reine Hash-Schlüssel lassen sich nicht wiederherstellen; anzeigen und kopieren lassen sich nur Schlüssel, die nach dieser Änderung erzeugt wurden.

| Werkzeug | Parameter | Hinweise |
| --- | --- | --- |
| `whoami` | keine | Aktueller Benutzer, Rolle, Niederlassung und Betreiber. |
| `find_shipment` | `trackingNumber` | Status, Daten, maskierter Absender/Empfänger (Initialen, Ort, Postleitzahl) und die 10 neuesten Ereignisse. |
| `get_process` | `processId` (UUID) | Prozessstatus, Fehler, Gerät und Kommunikationsschritte ohne Anfrageinhalte. |
| `list_devices` | optional `status`, `departmentCode` | Bis zu 50 Geräte mit Zuordnungsmodus, Heartbeat und angemeldetem Bediener; erfordert MANAGER oder höher. |
| `get_shipment_route` | `trackingNumber` | Niederlassungen, die die Sendung vom Ursprung bis zum Ziel durchläuft, in Reihenfolge, mit Gesamtentfernung in km. |
| `list_departments` | optional `status`, `type` | Bis zu 100 Niederlassungen mit Code, Typ und Status. |
| `get_department` | `departmentCode` | Adresse und Koordinaten der Niederlassung. |
| `list_deliveries` | optional `departmentCode`, `courierCode`, `limit` | Neueste Zustellungen (standardmäßig 25, höchstens 100) mit Route, Kurier, Bedingungen und Schritten. |
| `get_delivery` | `deliveryId` oder `trackingNumber` | Eine Zustellung mit allen Schritten. |
| `list_couriers` | keine | Kuriere der eigenen Niederlassung; erfordert MANAGER oder höher. |
| `get_configuration` | `section` | Ein Abschnitt der Betreiberkonfiguration: `SHIPMENT`, `DEPARTMENTS`, `FLEET`, `COMMUNICATION`, `REGIONAL`, `SORTING` oder `PICKUP_POINTS`. |

Werkzeuge, die Daten ändern, erfordern MANAGER oder höher (`change_department_status` erfordert ADMIN). Weggelassene
optionale Felder behalten ihre aktuellen Werte.

| Werkzeug | Parameter | Hinweise |
| --- | --- | --- |
| `assign_delivery_courier` / `unassign_delivery_courier` | `deliveryId`, `courierCode`, optional `vehicleId` | Weist einer Zustellung einen Kurier zu oder entfernt ihn. |
| `change_delivery_route` | `deliveryId`, optional Ursprungs- und Ziel-Niederlassung, Abholart und Abholpunkte | Ändert die Route der Zustellung. |
| `change_delivery_conditions` | `deliveryId`, optional `method`, `signatureRequired`, `instructions`, `plannedAt` | Ändert die Zustellbedingungen. |
| `comment_delivery_step` / `correct_delivery_step_status` | `deliveryId`, `stepNumber`, `comment` oder `deliveryStatus` | Kommentiert einen Schritt oder korrigiert seinen Status. |
| `cancel_delivery` | `deliveryId` | Storniert eine Zustellung. |
| `create_shipment` | Absender, Empfänger, Maße (cm), Gewicht (kg), Preis, optionale Servicefelder | Legt eine Sendung an und gibt die Sendungsnummer zurück. |
| `change_shipment_party` | `trackingNumber`, `party` (`SENDER`/`RECIPIENT`), zu ändernde Felder | Ändert Absender- oder Empfängerdaten. |
| `change_department_address`, `change_department_type`, `change_department_email`, `change_department_status`, `set_department_active` | `departmentCode` und der neue Wert | Bearbeiten einer Niederlassung. |
| `create_courier` | `firstName`, `lastName`, `telephoneNumber`, `email`, optional `departmentCode`, `courierCode` | Legt einen Kurier und sein Benutzerkonto an. |
| `update_courier` / `set_courier_active` | `courierCode` und zu ändernde Felder / `active` | Bearbeiten, Aktivieren oder Deaktivieren eines Kuriers. |
| `update_configuration` | `section`, `changes` (JSON-Objekt) | Ändert nur die angegebenen Felder eines Konfigurationsabschnitts; unbekannte Felder werden abgelehnt. |

Alle Werkzeuge laufen im Betreiberkontext des Schlüsselinhabers. `MCP_SERVER_ENABLED=false`
deaktiviert den Endpunkt, `MCP_WRITE_ENABLED=false` nur die ändernden Werkzeuge. Beispiel für Claude Code:

```bash
claude mcp add --transport http manager https://manager.example.com/v1/api/mcp --header "Authorization: Bearer <mcp-key>"
```

## API und Dokumentation

Retourenoperationen stellt `ReturnPackageController` unter `/v1/api/returns/packages` bereit.
Das Anlegen erwartet eine Sendungs-ID; Bearbeiten (`PUT /{returnId}/process`), Abschließen
(`PUT /{returnId}/complete`) und Stornieren (`DELETE /{returnId}`) verwenden die ID des Retourenpakets.
Derselbe Controller liefert die Retourendetails und die seitenweise Liste der Niederlassung. Der
Retourenkontext ruft für Sendungsänderungen `ShipmentApiService` auf; Sendungsübersichten lesen
Retourendetails über `ReturningApiService`.

RTM veröffentlicht `return.cancelled` über seinen transaktionalen Outbox. Der Manager verarbeitet das
Ereignis im Retourenkontext, setzt die ursprüngliche Sendung auf `DELIVERY` zurück und storniert die
zugehörige Retourensendung. Das Manager-Changeset `return_processing_state` speichert endgültige
Stornomarkierungen, damit doppelte oder verspätete Verarbeitungsereignisse eine Stornierung nicht
rückgängig machen. Eine Schemaänderung in RTM ist nicht nötig.

Die Sendungssuche nutzt `ShipmentQueryPort` über den bestehenden Endpunkt `/v1/api/shipments/read-model/search`.

`ReturnConsumedEventTransactionTest` benötigt eine isolierte PostgreSQL-Datenbank. Er läuft nur mit
`RETURN_TEST_POSTGRES=true` und liest die Verbindung aus `RETURN_TEST_JDBC_URL`, `RETURN_TEST_JDBC_USER` und
`RETURN_TEST_JDBC_PASSWORD`. Der Test legt ein eigenes Testschema an und entfernt es wieder.

- API-Präfix zur Laufzeit: `/v1/api`
- Actuator-Health-Endpunkt: `/v1/api/actuator/health`
- OpenAPI wird in `Application/src/main/java/com/warehouse/configuration/OpenApiConfiguration.java` konfiguriert
- Release Notes werden in `CHANGELOG.md` gepflegt
- Hinweise zum InPost-Tracking stehen in `docs/inpost-global-tracking.md`
- Die Writerside-Dokumentationsquellen liegen in `Writerside`
