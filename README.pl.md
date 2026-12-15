# Manager 2.0 Backend

[English](README.md) | **Polski** | [Deutsch](README.de.md)

**Wersja przed wydaniem 2027.1 - 26 listopada 2026**

Manager 2.0 to backend systemu logistycznego dla operatorów przesyłek. Obejmuje cały cykl życia przesyłki:
rejestrację, sortowanie, transport na paletach, doręczenie, zwroty i odmowy. To wielomodułowy projekt Maven
w Java 21 / Spring Boot; moduł `Application` łączy moduły domenowe w jedno API pod `/v1/api`. Pracownicy biura
korzystają z GUI w React przez REST, a kurierzy i magazynierzy skanują przesyłki na terminalach mobilnych.

Produkcja: **https://app.managerv2.net**

## Najważniejsze funkcje

**Przesyłki**

- Rejestracja z nadawcą, odbiorcą, wymiarami, towarami niebezpiecznymi oraz sposobem nadania i doręczenia.
- Wycena według cenników operatora, płatność przy okienku lub przez Stripe, faktury z korektami.
- Etykiety przesyłek z kodami kreskowymi i eksport CSV.
- Śledzenie u przewoźników zewnętrznych (InPost).
- Notatki, dokumenty i incydenty z przypisaniem, komentarzami i rozwiązywaniem.

**Doręczenia**

- Automatyczny wybór oddziału doręczającego i trasy przez sieć doręczeń operatora.
- Automatyczny przydział kurierów partiami w każdym oddziale.
- Kody odbioru potwierdzające doręczenie i odbiór.
- Nieudane doręczenia, odmowy i zwroty.

**Magazyn**

- Plany oddziałów z miejscami składowania, zajętością, rezerwacjami i rozmieszczeniem palet.
- Palety, dokumenty palet, transporty między oddziałami i rozładunek.
- Sparowane terminale mobilne i skanery.

**Organizacja**

- Wielu operatorów w jednym systemie: każde żądanie działa w kontekście jednego operatora, a dane firm są oddzielone.
- Oddziały z obszarami doręczeń, punkty odbioru i automaty odbiorcze, użytkownicy i role.
- Konfiguracja operatora i funkcje włączane per operator.
- Przewoźnicy, kierowcy, pojazdy i śledzenie floty przez GPS.

**Komunikacja i nadzór**

- Czat organizacji z obecnością przez WebSocket.
- Powiadomienia e-mail z szablonów w bazie danych po polsku, angielsku i niemiecku.
- Dziennik audytu (kto co zmienił), logi procesów z terminali i analityka oddziałów.

**Platforma i integracje**

- Narzędzia właściciela platformy: operatorzy, tryb serwisowy, ogłoszenia, eksport i usuwanie danych oraz
  [impersonacja](docs/impersonation.md) za zgodą operatora.
- [Serwer MCP](docs/mcp-server.md), przez który asystenci AI wyszukują i zmieniają dane, z dedykowanymi kluczami
  i uprawnieniami per obszar.
- REST API opisane w OpenAPI; klienci biznesowi uwierzytelniają się kluczem API.

## Zrzuty ekranu

| | |
| --- | --- |
| [![Dokumentacja OpenAPI w Swagger UI](docs/screenshots/swagger.png)](docs/screenshots/swagger.png) | [![Serwisy zarejestrowane w Eureka](docs/screenshots/eureka.png)](docs/screenshots/eureka.png) |
| **Swagger UI**: dokumentacja OpenAPI pod `/v1/api/swagger-ui/index.html` | **Eureka**: Manager, Gateway i powiązane serwisy zarejestrowane na porcie `8761` |

[![Tematy Kafka w Kafka UI](docs/screenshots/kafka-topics.png)](docs/screenshots/kafka-topics.png)

**Kafka UI**: tematy zdarzeń integracyjnych (przesyłki, doręczenia, palety, zwroty, dziennik audytu) wraz z tematami DLT, dostępne na porcie `8090` w stosie Docker.

## Architektura heksagonalna

Moduły biznesowe są zbudowane według architektury heksagonalnej (porty i adaptery). Przykład: moduł przesyłek
(`ShipmentManagementImpl`).

[![Architektura heksagonalna modułu przesyłek](docs/architecture/hexagonal-shipment.pl.png)](docs/architecture/hexagonal-shipment.pl.png)

1. Adapter primary (kontroler REST, listener Kafki, `ShipmentApiServiceAdapter`) przyjmuje żądanie i woła port primary (`ShipmentPort`).
2. Serwis aplikacyjny (`ShipmentCreationService`) wykonuje operację na agregacie `Shipment`.
3. Zapis, wycena i publikacja zdarzeń idą przez porty secondary (`ShipmentRepository`, `ShipmentPricingServicePort`, `DomainEventPublisher`).
4. Adaptery secondary (JPA, Billing, outbox Kafki) implementują te porty.
5. Zdarzenia domenowe (`ShipmentCreated`) przechodzą przez proces translacji na zdarzenia integracyjne (`ShipmentIntegrationEventTranslator` → `ShipmentCreatedIntegrationEvent`) i dopiero te trafiają przez outbox na Kafkę, zob. [Zdarzenia domenowe i integracyjne](#zdarzenia-domenowe-i-integracyjne).

`Application` to modularny monolit; `ReturningTrackManager`, `RouteTrackerFlow`, `PalletHandlingManager` i
`DeliveryProtection` działają jako osobne serwisy. Lista wszystkich modułów jest w [docs/modules.md](docs/modules.md).

Zasady: `AGENTS.md`. Granice sprawdza `ArchitectureTest`.

## Zdarzenia domenowe i integracyjne

**Zdarzenie domenowe** (`DomainEvent`) to wewnętrzny fakt jednego kontekstu, na przykład
`DeliveryCreated`. Znajduje się w `*.domain.event`, jest publikowane w procesie i nigdy nie opuszcza
modułu. **Zdarzenie integracyjne** (`IntegrationEvent`) to publiczny, wersjonowany kontrakt między
modułami, na przykład `DeliveryCreatedIntegrationEvent` w `LogisticsOrchestratorApi`. Na Kafkę
trafiają wyłącznie zdarzenia integracyjne; każdy temat w Kafka UI zawiera zdarzenia integracyjne.

Translacja przebiega tak:

1. Serwis aplikacyjny zmienia i zapisuje agregat, a następnie publikuje zdarzenie domenowe przez
   `DomainEventPublisher`. `SpringDomainEventPublisher` przekazuje je do Springowego
   `ApplicationEventPublisher`, synchronicznie i w transakcji biznesowej.
2. `DomainEventTranslationBridge` odbiera każde `DomainEvent` i pyta
   `IntegrationEventTranslationRegistry` o jego translacje. Translatory to beany w
   `*.application.listener` (na przykład `DeliveryIntegrationEventTranslator`,
   `DeliveryAuditLogTranslator`, `SupplierIntegrationEventTranslator`) z metodami oznaczonymi
   `@IntegrationEventTranslation`: jeden parametr `DomainEvent`, wynik `IntegrationEvent` lub ich
   kolekcja, `null`, gdy nic nie ma być publikowane. Rejestr sprawdza sygnatury przy starcie. To samo
   zdarzenie domenowe może obsłużyć kilka translatorów, więc jedna zmiana może dać zdarzenie modułu
   i `AuditLogEntryIntegrationEvent`.
3. Każde zdarzenie integracyjne deklaruje typ, wersję i temat przez
   `@IntegrationEventType(value = "delivery.created", version = 1, topic = DeliveryTopics.EVENTS)`.
4. `IntegrationEventPublisher` (`IntegrationEventOutboxAdapter`) wymaga trwającej transakcji
   (`Propagation.MANDATORY`) i zapisuje zdarzenie z metadanymi i nagłówkami śledzenia w tabeli
   outboxa. Wycofana operacja biznesowa nigdy więc nie publikuje swoich zdarzeń.
5. Po commicie `OutboxRelay` wysyła zapisane zdarzenia na Kafkę: partiami, pod blokadą PostgreSQL
   (`PostgresOutboxRelayLock`), w kolejności per klucz, z ograniczonym wykładniczym opóźnieniem
   (`OutboxRetryPolicy`). Zdarzenia, którym skończyły się ponowienia, trafiają do `outbox.dead`
   (`KafkaOutboxDeadLetterAdapter`). Zmienna systemowa `outbox.publisher` przełącza między relayem
   (`RELAY`) a change data capture (`DEBEZIUM`).
6. Konsumenci w innych modułach odbierają typowane zdarzenie przez
   `@IntegrationEventListener(group = "...")`, na przykład `MailKafkaListener` lub
   `AuditLogKafkaEventListener`. Każda grupa ma własne tematy ponowień i DLT
   (`<topic>.<group>.retry-<n>`, `<topic>.<group>.dlt`, zob. `IntegrationEventRetryTopics`).

**Gwarancja spójności:** zapis zasobu i zapis zdarzenia w outboxie to jedna transakcja bazodanowa.
Nie ma stanu, w którym zasób się zmienił, a zdarzenie zginęło, ani zdarzenia o zmianie, która się
nie zapisała. Kafka nie bierze udziału w tej transakcji; relay dostarcza zdarzenia później
(at-least-once), więc konsument może otrzymać to samo zdarzenie więcej niż raz.

Zdarzenie integracyjne składa się z klasy w module `Api` modułu-właściciela (`*.api.event`) oznaczonej
`@IntegrationEventType`, metody `@IntegrationEventTranslation` w translatorze modułu i metody
`@IntegrationEventListener` w każdym module odbiorcy.

## Technologie

- Java 21
- Wielomodułowy build Maven
- Spring Boot 4.1.2
- Spring Cloud 2025.1.4
- Spring Web, Security, Validation, Actuator i OpenFeign
- Spring Data JPA/JDBC, Liquibase i PostgreSQL
- Kafka do zdarzeń integracyjnych (transakcyjny outbox) i synchronizacji modelu odczytu przesyłek
- Wykrywanie serwisów Eureka i lekki serwis Gateway
- MapStruct i springdoc OpenAPI

## Szybki start

Uruchomienie infrastruktury (PostgreSQL, Kafka, Redis, MailHog i pozostałe serwisy) z katalogu głównego repozytorium:

```bash
docker compose -f docker.compose.yml up -d
```

Uruchomienie głównej aplikacji z domyślnym profilem `dev`:

```bash
mvn -pl Application -am spring-boot:run
```

API jest dostępne pod `http://localhost:8080/v1/api`, a Swagger UI pod
`http://localhost:8080/v1/api/swagger-ui/index.html`. Wszystkie testy uruchamia `mvn test`.

## Dokumentacja

Szczegółowa dokumentacja jest po angielsku:

- [Konfiguracja](docs/configuration.md): wartości domyślne, zmienne środowiskowe, rozliczenia, przydział kurierów, e-mail, komendy budowania
- [Wdrożenie](docs/deployment.md): środowisko produkcyjne na AWS i lokalny stos Docker
- [Moduły](docs/modules.md): przeznaczenie każdego modułu Maven
- [Serwer MCP](docs/mcp-server.md): klucze MCP, polityki dostępu i lista narzędzi
- [Impersonacja](docs/impersonation.md): sesje właściciela platformy za zgodą operatora
- [Śledzenie InPost](docs/inpost-global-tracking.md)
- [`AGENTS.md`](AGENTS.md): zasady kodu i architektury
- [`CHANGELOG.md`](CHANGELOG.md): informacje o wydaniach
- `Writerside`: źródła dokumentacji Writerside
