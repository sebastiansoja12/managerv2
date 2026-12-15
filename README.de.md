# Manager 2.0 Backend

[English](README.md) | [Polski](README.pl.md) | **Deutsch**

**Vorabversion 2027.1 - 26. November 2026**

Manager 2.0 ist das Backend eines Logistiksystems für Sendungsbetreiber. Es deckt den gesamten Lebenszyklus
einer Sendung ab: Erfassung, Sortierung, Palettentransport, Zustellung, Retouren und Annahmeverweigerungen.
Es ist ein Maven-Projekt mit mehreren Modulen in Java 21 / Spring Boot; das Modul `Application` führt die
Domänenmodule zu einer API unter `/v1/api` zusammen. Büromitarbeiter nutzen die React-GUI über REST, Kuriere
und Lagermitarbeiter scannen Sendungen auf mobilen Terminals.

Produktion: **https://app.managerv2.net**

## Wichtigste Funktionen

**Sendungen**

- Erfassung mit Absender, Empfänger, Maßen, Gefahrgut sowie Einlieferungs- und Zustellart.
- Preisberechnung nach Preislisten des Betreibers, Zahlung am Schalter oder über Stripe, Rechnungen mit Korrekturen.
- Sendungsetiketten mit Barcodes und CSV-Export.
- Sendungsverfolgung bei externen Dienstleistern (InPost).
- Notizen, Dokumente und Vorfälle mit Zuweisung, Kommentaren und Lösung.

**Zustellung**

- Automatische Wahl der zustellenden Niederlassung und der Route durch das Zustellnetz des Betreibers.
- Automatische Kurierzuweisung in Stapeln je Niederlassung.
- Übergabecodes, die Zustellung und Abholung bestätigen.
- Fehlgeschlagene Zustellungen, Annahmeverweigerungen und Retouren.

**Lager**

- Lagerpläne der Niederlassungen mit Lagerplätzen, Belegung, Reservierungen und Palettenplatzierung.
- Paletten, Palettendokumente, Transporte zwischen Niederlassungen und Entladung.
- Gekoppelte mobile Terminals und Scanner.

**Organisation**

- Viele Betreiber in einem System: Jede Anfrage läuft im Kontext genau eines Betreibers, die Daten bleiben getrennt.
- Niederlassungen mit Zustellgebieten, Abholpunkte und Abholstationen, Benutzer und Rollen.
- Betreiberkonfiguration und je Betreiber freigeschaltete Funktionen.
- Transportunternehmen, Fahrer, Fahrzeuge und GPS-Flottenverfolgung.

**Kommunikation und Aufsicht**

- Organisationschat mit Anwesenheit über WebSocket.
- E-Mail-Benachrichtigungen aus Datenbankvorlagen auf Polnisch, Englisch und Deutsch.
- Audit-Log (wer hat was geändert), Prozessprotokolle der Terminals und Auswertungen der Niederlassungen.

**Plattform und Integrationen**

- Werkzeuge des Plattformbetreibers: Betreiber, Wartungsmodus, Ankündigungen, Datenexport und -löschung sowie
  [Impersonation](docs/impersonation.md) mit Zustimmung des Betreibers.
- [MCP-Server](docs/mcp-server.md), über den KI-Assistenten Daten abfragen und ändern, mit eigenen Schlüsseln und
  Berechtigungen je Bereich.
- REST-API mit OpenAPI-Dokumentation; Geschäftskunden authentifizieren sich mit einem API-Schlüssel.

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

`Application` ist ein modularer Monolith; `ReturningTrackManager`, `RouteTrackerFlow`, `PalletHandlingManager` und
`DeliveryProtection` laufen als eigene Dienste. Alle Module sind in [docs/modules.md](docs/modules.md) aufgeführt.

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

## Schnellstart

Infrastruktur (PostgreSQL, Kafka, Redis, MailHog und die übrigen Dienste) im Wurzelverzeichnis starten:

```bash
docker compose -f docker.compose.yml up -d
```

Hauptanwendung mit dem Standardprofil `dev` starten:

```bash
mvn -pl Application -am spring-boot:run
```

Die API ist unter `http://localhost:8080/v1/api` erreichbar, Swagger UI unter
`http://localhost:8080/v1/api/swagger-ui/index.html`. Alle Tests startet `mvn test`.

## Dokumentation

Die ausführliche Dokumentation ist auf Englisch:

- [Konfiguration](docs/configuration.md): Standardwerte, Umgebungsvariablen, Abrechnung, Kurierzuweisung, E-Mail, Build-Befehle
- [Deployment](docs/deployment.md): Produktionsumgebung auf AWS und lokaler Docker-Stack
- [Module](docs/modules.md): Zweck jedes Maven-Moduls
- [MCP-Server](docs/mcp-server.md): MCP-Schlüssel, Zugriffsrichtlinien und Liste der Werkzeuge
- [Impersonation](docs/impersonation.md): Sitzungen des Plattformbetreibers mit Zustimmung des Betreibers
- [InPost-Sendungsverfolgung](docs/inpost-global-tracking.md)
- [`AGENTS.md`](AGENTS.md): Regeln für Code und Architektur
- [`CHANGELOG.md`](CHANGELOG.md): Versionshinweise
- `Writerside`: Quellen der Writerside-Dokumentation
