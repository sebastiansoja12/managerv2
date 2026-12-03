# Manager 2.0 Backend

[English](README.md) | **Polski** | [Deutsch](README.de.md)

**Wersja przed wydaniem 1.0.0-RC - 26 listopada 2026**

Manager 2.0 to backend w Java 21 / Spring Boot do obsługi operacji magazynowych
i logistycznych. Repozytorium jest wielomodułowym projektem Maven. Główną aplikacją
jest moduł `Application`, który łączy moduły domenowe w jedno API dostępne pod
`/v1/api`.

## Środowisko produkcyjne

Środowisko produkcyjne działa pod adresem **https://app.managerv2.net**.

- AWS `eu-north-1`: jedna maszyna EC2 uruchamia przez Docker Compose `Application`, `ReturningTrackManager`,
  `RouteTrackerFlow`, `PalletHandlingManager`, GUI (nginx), Redis, Kafkę i MongoDB.
- PostgreSQL to Aurora Serverless v2 (bazy `manager`, `rm`, `rt`). Serwisy logują się tokenami IAM przez
  AWS Advanced JDBC Wrapper, bez haseł.
- Cloudflare przekazuje ruch do domeny i wystawia publiczny certyfikat. Serwer przyjmuje ruch tylko z Cloudflare,
  a nginx używa certyfikatu Cloudflare Origin.
- Infrastruktura to Terraform w `infra/terraform`, konfiguracja kontenerów jest w `infra/ec2`. Deploy odbywa się przez
  `scripts/aws/build-and-push.sh`, który buduje jary i GUI, wysyła obrazy do ECR i restartuje serwer przez SSM.
- Niewdrożone: Eureka, Gateway (zamiast niego nginx kieruje `/gateway/<serwis>/`) i DeliveryProtection.

## O backendzie

Manager 2.0 obsługuje codzienną pracę operatora logistyki paczkowej. Backend
prowadzi cykl życia przesyłki od rejestracji przez sortowanie, transport na
paletach i doręczenie aż po zwroty i odmowy, a także ustala, który oddział doręcza
przesyłkę i jaką trasą przechodzi ona przez sieć doręczeń. Zarządza też samą
organizacją: operatorami, oddziałami wraz z obszarami doręczeń i planami magazynu,
punktami odbioru i paczkomatami, użytkownikami, rolami i sparowanymi terminalami.
Kurierzy i magazynierzy skanują paczki na terminalach mobilnych przez endpoint
SOAP, a pracownicy biura korzystają z GUI w React przez REST.

Moduły domenowe komunikują się zdarzeniami integracyjnymi na Kafce, tłumaczonymi z ich
wewnętrznych zdarzeń domenowych, więc modele odczytu, dziennik
audytu, logi procesów i powiadomienia e-mail są aktualne bez ścisłego powiązania
modułów. Każde żądanie działa w kontekście jednego operatora, co oddziela dane
różnych firm. Serwer MCP pozwala asystentom AI wyszukiwać przesyłki, trasy, dostawy,
procesy, urządzenia, oddziały, kurierów i konfigurację, a kierownikom także wprowadzać zmiany.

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

## Główne moduły

| Moduł | Przeznaczenie |
| --- | --- |
| `Application` | Główna aplikacja Spring Boot na porcie `8080`, kontekst API `/v1/api`. |
| `Authorization` | Logowanie, uwierzytelnianie JWT/cookie, tokeny odświeżania, kontekst bieżącego użytkownika/operatora i uprawnienia. |
| `OrganisationStructure` | Zarządzanie operatorami, konfiguracja operatora, przygotowanie początkowych danych operatora oraz oddziały (identyfikatory, współrzędne i synchronizacja modelu odczytu). |
| `ShipmentManagement` | Przesyłki, towary niebezpieczne, sposoby nadania i doręczenia, przypisanie punktu odbioru, podsumowania zwrotów, status przesyłki, notatki, linki do dokumentów i integracje śledzenia. |
| `PickupPointManagement` | Agregat punktu odbioru, cykl życia, geokodowanie adresu, zapis w zakresie operatora, model wyszukiwania projektowany z Kafki i REST API. |
| `OrganizationChat` | Trwałe rozmowy bezpośrednie, wyszukiwanie użytkowników organizacji, obecność przez WebSocket i powiadomienia o wiadomościach. |
| `DeliveryOperation` | Obsługa procesów doręczenia, zwrotu i odmowy. |
| `LogisticsOrchestrator` | Warstwa koordynująca przepływy logistyczne. |
| `ProcessHub` | Logi procesów i szczegóły procesów używane przez GUI. |
| `DepartmentMap` | Plany oddziałów (`department_maps`, elementy), zajętość miejsc składowania z blokadą optymistyczną, rozmieszczenie palet, rezerwacje i historia lokalizacji (`/department-maps`). |
| `Device` | Parowanie urządzeń, weryfikacja urządzeń i walidacja dostępu terminali/urządzeń. |
| `AuditLog` | Wspólny dziennik audytu w zakresie operatora (`/audit-log`): co zrobiono (zasób, akcja, zmienione pola) i kto to zrobił (użytkownik, oddział). Moduły zamieniają swoje zdarzenia domenowe na `AuditLogEntryIntegrationEvent`, publikują je przez outbox Kafki (`audit-log.entries`), a `AuditLogKafkaEventListener` zapisuje je idempotentnie według ID zdarzenia. |
| `McpServer` | Serwer MCP (`/v1/api/mcp`), przez który asystenci AI wyszukują i zmieniają przesyłki, dostawy, oddziały, kurierów i konfigurację. |
| `Billing` | Cenniki, wyceny przesyłek, płatności przy okienku i przez Stripe, zwroty, faktury z korektami wysyłane e-mailem oraz klienci biznesowi uwierzytelniani kluczem API (`/billing`, `/external/payments`). |
| `DriverHub` | Przewoźnicy, kierowcy, pojazdy przewoźników oraz przypisanie pojazdów i urządzeń kurierom (`/carriers`, `/drivers`). |
| `DeliveryNetwork` | Sieć doręczeń operatora z połączeniami między oddziałami (`/delivery-networks/current`). |
| `PalletManagement` | Palety, dokumenty palet, przypisanie przewoźnika, transporty i rozładunek palet (`/pallets`). |
| `IncidentManagement` | Incydenty przesyłek: zgłaszanie, przypisanie, komentarze, rozwiązywanie, ponowne otwieranie i statystyki (`/incidents`). |
| `FleetTracking` | Sesje śledzenia kierowców, przyjmowanie pozycji GPS, ostatnie znane pozycje pojazdów i historia tras (`/fleet-tracking/sessions`). |
| `OrganizationAnalytics` | Porównanie wyników oddziałów, rejestr kosztów i prognoza przesyłek (`/analytics`). |
| `PlatformAdministration` | Narzędzia właściciela platformy: użytkownicy operatorów, oddziały, blokowanie dostępu, przebudowa modeli odczytu, eksport i usuwanie danych, ogłoszenia, status systemu, tryb serwisowy, dziennik audytu platformy i zadania przydziału kurierów. |
| `AsyncJob` i `EventOutbox` | Zadania w tle i outbox Kafki z ponowieniami i ograniczonym wykładniczym opóźnieniem. |
| `SupplierServiceManagement` | Dostawcy, typy paczek, obszary doręczeń, dane pojazdów i aktualizacje dostawców. |
| `GeocodingService` | Konfiguracja dostawcy geokodowania i API geokodowania. |
| `PathFinder` i `DestinationDetermination` | Wyznaczanie tras, ustalanie oddziału doręczającego, współrzędne adresów i obliczenia obszarów. |
| `DocumentStorage` | Narzędzia do generowania kodów kreskowych i CSV oraz wspólne przechowywanie dokumentów w zakresie operatora (`DocumentStorageApi` i `DocumentStorageImpl`). |
| `MessageProvider` i `MailService` | Infrastruktura wiadomości; powiadomienia e-mail sterowane Kafką, renderowane z wielojęzycznych szablonów w bazie danych. |
| `Common` | Wspólne obiekty wartości, enumy, wyjątki, pomocniki repozytoriów, kontekst operatora i narzędzia bezpieczeństwa. |
| `Gateway` | Serwis Gateway na porcie `8088`; kieruje żądania do managera i powiązanych serwisów. |
| `EurekaServer` | Serwer Eureka na porcie `8761`. |
| `ArchitectureTest` i `E2E` | Moduły testów architektury i testów end-to-end. |

Niektóre starsze lub specyficzne dla serwisów katalogi nadal są w repozytorium,
ale nie należą do aktywnego głównego reaktora Maven, np. `Terminal`,
`PaymentManagement`, `Properties` i wybrane katalogi `target`.

## Konfiguracja lokalna

Domyślny profil to `dev`.

Najważniejsze wartości domyślne z `Application/src/main/resources`:

- Port API: `8080`
- Ścieżka kontekstu API: `/v1/api`
- Baza danych: `jdbc:postgresql://localhost:5432/dev`
- Użytkownik/hasło bazy: `postgres` / `postgres`
- Changelog Liquibase: `classpath:/changelog/db.changelog-master.xml`
- Adres Eureka: `http://localhost:8761/eureka/`
- Serwery Kafka: `localhost:9092`
- Dozwolony origin CORS dla GUI: `http://localhost:3000`

Skrypt PostgreSQL `docker/postgresql/init/01-create-databases.sql` tworzy bazy
`dev`, `rm` i `rt`.

Często używane zmienne środowiskowe:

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
- `JWT_PRIVATE_KEY` (RSA PKCS#8 w Base64, tylko Authorization) i `JWT_PUBLIC_KEY` (X.509 w Base64, każda usługa weryfikująca tokeny)
- `AUTH_CORS_ALLOWED_ORIGINS`
- `CREDENTIALS_ENCRYPTION_KEY`
- `BILLING_PAYMENT_GATEWAY`, `BILLING_FAKE_GATEWAY_URL`, `BILLING_PAYMENT_SUCCESS_URL`, `BILLING_PAYMENT_CANCEL_URL`
- `STRIPE_SECRET_KEY`, `STRIPE_WEBHOOK_SECRET`

### Rozliczenia i przydział kurierów

`Billing` wycenia przesyłki według cenników z bazy danych i śledzi stan ich płatności; nieopłacone przesyłki nie
mogą opuścić statusów roboczych. `BILLING_PAYMENT_GATEWAY` wybiera bramkę płatności: `fake` (ustawiona w profilach `dev`
i `test`, lokalna atrapa bramki pod `POST /billing/dev/fake-gateway`) albo `stripe` (tryb testowy, z
`STRIPE_SECRET_KEY` i `STRIPE_WEBHOOK_SECRET`); bez tej wartości aplikacja się nie uruchomi.

Przebiegi przydziału kurierów w `LogisticsOrchestrator` przypisują dostawy oczekujące na kuriera partiami w każdym
oddziale. Harmonogram obsługuje Quartz z klastrowym magazynem zadań JDBC:

- `MANAGER_COURIER_ASSIGNMENT_CRON` (co 30 minut), `MANAGER_COURIER_ASSIGNMENT_RECOVERY_CRON` (co 5 minut),
  `MANAGER_COURIER_ASSIGNMENT_CLEANUP_CRON` (codziennie o północy)
- `MANAGER_COURIER_ASSIGNMENT_WORKERS`, `MANAGER_COURIER_ASSIGNMENT_QUEUE_CAPACITY`, `MANAGER_COURIER_ASSIGNMENT_RUN_LEASE`,
  `MANAGER_COURIER_ASSIGNMENT_RUN_MAX_RETRIES`, `MANAGER_COURIER_ASSIGNMENT_RUN_PENDING_RECOVERY_DELAY`,
  `MANAGER_COURIER_ASSIGNMENT_RUN_RETENTION`, `MANAGER_COURIER_ASSIGNMENT_TRANSACTION_TIMEOUT_SECONDS`

### Powiadomienia e-mail

`MailService` odbiera zdarzenia integracyjne przesyłek z Kafki w `MailKafkaListener`
(`shipment.created`, zmiany statusu z `shipment.events`, `shipment.out-for-delivery`, `shipment.delivered`,
`shipment.reroute.requested`), mapuje każde zdarzenie na ogólne `MailRequest` (klucz szablonu, odbiorca, język,
zmienne) i wysyła je przez SMTP. Treści maili nie są w kodzie: znajdują się w tabeli `mail_templates`
(`template_key`, `locale`, `subject`, `body`) wypełnianej przez Liquibase w językach `pl`, `en` i `de`.
Szablony używają znaczników `{{variable}}` i opcjonalnych sekcji `{{#variable}}...{{/variable}}`.
Żądanie bez szablonu jest pomijane, więc dodanie wiersza szablonu włącza nowe powiadomienie
(np. `shipment.status.prepared.recipient`). Język odbiorcy ustalany jest na podstawie kodu kraju
strony (`MAIL_COUNTRY_LOCALES`), z przejściem na język, a potem na `MAIL_DEFAULT_LOCALE`.

Lokalnie profil `dev` wysyła każdego maila do MailHoga (SMTP `localhost:1025`, interfejs WWW
http://localhost:8025, serwis `mailhog` w `docker.compose.yml`), więc żaden mail nie opuszcza komputera.
Prawdziwy serwer SMTP konfiguruje się w `application-local.properties` (wzór:
`application-local.properties.example`; ignorowany przez git, importowany przez profil `dev` z katalogu
roboczego lub nadrzędnego). Zmienne środowiskowe nadpisują oba pliki.

- `MAIL_ENABLED` (domyślnie `false`, `true` w profilu `dev`; przy `false` maile są tylko logowane)
- `MAIL_HOST`, `MAIL_PORT`, `MAIL_USERNAME`, `MAIL_PASSWORD`, `MAIL_SMTP_AUTH`, `MAIL_SMTP_STARTTLS`, `MAIL_SMTP_SSL`
- `MAIL_FROM_ADDRESS`, `MAIL_FROM_NAME`
- `MAIL_DEFAULT_LOCALE`, `MAIL_UNMAPPED_COUNTRY_LOCALE`, `MAIL_COUNTRY_LOCALES`
- `MAIL_TRACKING_URL`, `MAIL_SHIPMENT_EDIT_URL`

## Budowanie i uruchamianie

Zbudowanie wszystkich aktywnych modułów Maven:

```bash
mvn clean package
```

Uruchomienie głównego API backendu:

```bash
mvn -pl Application -am spring-boot:run
```

Uruchomienie Eureka:

```bash
mvn -pl EurekaServer -am spring-boot:run
```

Uruchomienie Gateway:

```bash
mvn -pl Gateway -am spring-boot:run
```

Uruchomienie testów:

```bash
mvn test
```

Uruchomienie testów jednego modułu:

```bash
mvn -pl ShipmentManagement/ShipmentManagementImpl -am test
```

## Docker

Uruchomienie stosu Compose z katalogu głównego repozytorium:

```bash
docker compose -f docker.compose.yml up -d
```

Zatrzymanie wszystkich serwisów z zachowaniem kontenerów i wolumenów baz danych:

```bash
docker compose -f docker.compose.yml stop
```

`docker compose -f docker.compose.yml start` ponownie uruchamia istniejące kontenery.
`docker compose -f docker.compose.yml down` usuwa kontenery i sieć stosu; nazwane wolumeny baz danych
zostają, o ile nie podano `--volumes`.

Stos jest zdefiniowany w `docker.compose.yml` pod nazwą projektu `managerv2`. Zawiera PostgreSQL,
MongoDB, Redis, ZooKeeper, Kafkę, Kafka UI, Debezium Connect, MailHog (http://localhost:8025), Jaeger,
Elasticsearch, Kibanę, `event-journal` (Logstash indeksujący każdy temat Kafki wraz z nagłówkami do
indeksów Elasticsearch `manager-events-*`, przeglądanych w Kibanie), Ollamę, Eureka, Gateway, Returning
Manager i Route Tracker. Główna aplikacja `Application` działa poza stosem (zob. Budowanie i uruchamianie).

Główny `Dockerfile` i `Application/Dockerfile` budują jar głównej aplikacji
`Application` i wystawiają port `8080`.

```bash
docker build -t manager-v2-backend .
```

Osobne pliki Dockerfile są dostępne dla:

- `Gateway` na porcie `8088`
- `EurekaServer` na porcie `8761`

## Impersonacja

Właściciel platformy może pracować w aplikacji operatora w imieniu jego superadministratora, np. żeby pomóc
w konfiguracji. Zawsze wymaga to zgody operatora:

1. Właściciel platformy prosi o zgodę przez `POST /operators/{operatorId}/impersonation-consents` (opcjonalny powód,
   do 500 znaków, widoczny dla operatora). Prośba jest ważna 24 godziny; dopóki jest otwarta, kolejna prośba zwraca
   tę samą. `GET /operators/{operatorId}/impersonation-consents/latest` zwraca jej status.
2. Superadministratorzy operatora dostają prośbę przez WebSocket (`/user/queue/impersonation-consents`) i decydują
   pod `/impersonation-consents` (`/pending`, `/active`, `/{consentId}/approve`, `/reject`, `/revoke`). Dostęp jest
   przyznawany na 30, 60, 120, 240 lub 480 minut i można go w każdej chwili cofnąć. Tych decyzji nie da się podjąć
   z sesji impersonacji.
3. Po zatwierdzeniu zgody `POST /platform/auth/impersonations` loguje właściciela platformy jako aktywnego
   superadministratora operatora. Wydawane jest tylko ciasteczko dostępowe, a ciasteczko odświeżania jest czyszczone,
   więc sesji nie da się odświeżyć. JWT zawiera `impersonatedBy`, `impersonatedByUsername` i `impersonationConsentId`
   i wygasa najpóźniej po 30 minutach, nigdy później niż przyznany dostęp.
4. Każde żądanie ponownie sprawdza zgodę i konto właściciela platformy, więc cofnięcie lub wygaśnięcie zgody od razu
   kończy sesję. `GET /auth/me/impersonation` zwraca impersonującego właściciela platformy albo `204` poza impersonacją.

Impersonacja działa także dla operatorów z nieaktywnym statusem. Z sesji impersonacji nie można zmienić trybu
serwisowego. Każde żądanie zapisujące (`POST`, `PUT`, `PATCH`, `DELETE`) wykonane podczas impersonacji trafia do
dziennika audytu platformy z właścicielem platformy, operatorem i impersonowanym użytkownikiem. Zgody są zapisywane
w `impersonation_consents`.

## Serwer MCP

`McpServer` wystawia bezstanowy endpoint MCP (Spring AI MCP Server, streamable HTTP) pod `/v1/api/mcp`.
Żądania są uwierzytelniane wyłącznie dedykowanym kluczem MCP wysyłanym jako `Authorization: Bearer <mcp-key>`.
Klucze MCP mają prefiks `mcp_`, są zarządzane niezależnie od kluczy API i działają tylko na endpoincie MCP; endpointy
REST je odrzucają, a endpoint MCP odrzuca klucze API i JWT. Klucz generuje się przez `POST /v1/api/auth/me/mcp-keys`
(body `name`, opcjonalnie `expiresAt`; uwierzytelnianie korzysta ze skrótu SHA-256, a odsłanianie z zaszyfrowanej kopii AES-GCM),
listuje przez `GET` i unieważnia przez `DELETE /v1/api/auth/me/mcp-keys/{mcpKeyId}`. Użytkownik ma jeden aktywny
klucz MCP (`users.mcp_key_id`), więc wygenerowanie nowego unieważnia poprzedni. Brakujący, nieznany, unieważniony lub
wygasły klucz zwraca `401`. Zablokowanie operatora i unieważnienie sesji unieważniają też wcześniej wydane klucze MCP.
Na okres przejściowy `API_EXPOSURE_MCP_LEGACY_API_KEY_ENABLED=true` nadal akceptuje klucze API na endpoincie MCP
(domyślnie `false`).

Klucze można tworzyć i unieważniać w GUI: **Profil użytkownika → Klucz MCP**. Klucz jest zasłonięty gwiazdkami; przycisk oka odsłania go na pięć sekund. Opuszczenie okna natychmiast go zasłania. **Użytkownicy → Dostęp MCP** pozwala administratorowi blokować MCP, unieważniać
klucze i ustawiać dla obszarów `NONE`, `READ` lub `WRITE` (odczyt i zapis), w dotychczasowym zakresie zarządzania
użytkownikami. Blokada unieważnia klucze i zabrania tworzenia nowych; ponowne włączenie nie przywraca kluczy.
`GET /auth/me/mcp-keys/access` zwraca własną politykę, `GET`/`PUT /users/{userId}/mcp-access` odczytuje/zastępuje
politykę użytkownika, a `DELETE /users/{userId}/mcp-keys` unieważnia jego klucze bez zmiany polityki.
Przykład: `{"enabled":true,"modules":{"SHIPMENTS":"READ"}}`; pominięte obszary są blokowane.
Obszary: `PROFILE`, `SHIPMENTS`, `PROCESSES`, `DEVICES`, `DEPARTMENTS`, `DELIVERIES`, `COURIERS`, `CONFIGURATION`.
Liquibase tworzy `mcp_access_policies` i `mcp_module_permissions`. Brak polityki zachowuje dotychczasowy dostęp.
Rola i `MCP_WRITE_ENABLED` nadal obowiązują. `tools/list` ukrywa niedozwolone narzędzia, a wykonanie ponownie
sprawdza aktualne prawa. Klient MCP widzi zmienione uprawnienia po odświeżeniu listy narzędzi.

`POST /auth/me/mcp-keys/{mcpKeyId}/reveal` odsłania wyłącznie własny aktywny klucz MCP.
`POST /auth/me/api-key/reveal` zapewnia ten sam mechanizm dla klucza API. Odpowiedzi mają `Cache-Control: no-store`.
Kopie szyfruje istniejący `CREDENTIALS_ENCRYPTION_KEY`; migracje dodają `mcp_keys.encrypted_secret` i
`users.encrypted_api_key`. Listy i profil nie zawierają sekretów. Unieważnienie usuwa zaszyfrowaną kopię.
Starszych kluczy zapisanych wyłącznie jako skrót nie można odtworzyć; odsłaniać i kopiować można tylko klucze wygenerowane po tej zmianie.

| Narzędzie | Parametry | Uwagi |
| --- | --- | --- |
| `whoami` | brak | Bieżący użytkownik, rola, oddział i operator. |
| `find_shipment` | `trackingNumber` | Status, daty, zamaskowany nadawca/odbiorca (inicjały, miasto, kod pocztowy) i 10 najnowszych zdarzeń. |
| `get_process` | `processId` (UUID) | Status procesu, błąd, urządzenie i kroki komunikacji bez treści żądań. |
| `list_devices` | opcjonalnie `status`, `departmentCode` | Do 50 urządzeń z trybem przypisania, heartbeatem i zalogowanym operatorem; wymaga roli MANAGER lub wyższej. |
| `get_shipment_route` | `trackingNumber` | Oddziały, przez które przesyłka przechodzi od nadania do doręczenia, w kolejności, z łączną odległością w km. |
| `list_departments` | opcjonalnie `status`, `type` | Do 100 oddziałów z kodem, typem i statusem. |
| `get_department` | `departmentCode` | Adres i współrzędne oddziału. |
| `list_deliveries` | opcjonalnie `departmentCode`, `courierCode`, `limit` | Najnowsze dostawy (domyślnie 25, najwyżej 100) z trasą, kurierem, warunkami i krokami. |
| `get_delivery` | `deliveryId` lub `trackingNumber` | Jedna dostawa ze wszystkimi krokami. |
| `list_couriers` | brak | Kurierzy oddziału użytkownika; wymaga roli MANAGER lub wyższej. |
| `get_configuration` | `section` | Jedna sekcja konfiguracji operatora: `SHIPMENT`, `DEPARTMENTS`, `FLEET`, `COMMUNICATION`, `REGIONAL`, `SORTING` lub `PICKUP_POINTS`. |

Narzędzia zmieniające dane wymagają roli MANAGER lub wyższej (`change_department_status` wymaga ADMIN). Pominięte
pola opcjonalne zachowują obecne wartości.

| Narzędzie | Parametry | Uwagi |
| --- | --- | --- |
| `assign_delivery_courier` / `unassign_delivery_courier` | `deliveryId`, `courierCode`, opcjonalnie `vehicleId` | Przypisuje lub odpina kuriera dostawy. |
| `change_delivery_route` | `deliveryId`, opcjonalnie kody oddziałów nadania i doręczenia, sposób odbioru i punkty odbioru | Zmienia trasę dostawy. |
| `change_delivery_conditions` | `deliveryId`, opcjonalnie `method`, `signatureRequired`, `instructions`, `plannedAt` | Zmienia warunki doręczenia. |
| `comment_delivery_step` / `correct_delivery_step_status` | `deliveryId`, `stepNumber`, `comment` lub `deliveryStatus` | Komentuje krok lub poprawia jego status. |
| `cancel_delivery` | `deliveryId` | Anuluje dostawę. |
| `create_shipment` | nadawca, odbiorca, wymiary (cm), waga (kg), cena, opcjonalne pola usługi | Tworzy przesyłkę i zwraca jej numer. |
| `change_shipment_party` | `trackingNumber`, `party` (`SENDER`/`RECIPIENT`), pola do zmiany | Zmienia dane nadawcy lub odbiorcy. |
| `change_department_address`, `change_department_type`, `change_department_email`, `change_department_status`, `set_department_active` | `departmentCode` i nowa wartość | Edycja oddziału. |
| `create_courier` | `firstName`, `lastName`, `telephoneNumber`, `email`, opcjonalnie `departmentCode`, `courierCode` | Dodaje kuriera i jego konto użytkownika. |
| `update_courier` / `set_courier_active` | `courierCode` i pola do zmiany / `active` | Edycja, aktywacja lub dezaktywacja kuriera. |
| `update_configuration` | `section`, `changes` (obiekt JSON) | Zmienia tylko podane pola sekcji konfiguracji; nieznane pola są odrzucane. |

Wszystkie narzędzia działają w kontekście operatora właściciela klucza MCP. `MCP_SERVER_ENABLED=false`
wyłącza endpoint, a `MCP_WRITE_ENABLED=false` tylko narzędzia zmieniające dane. Przykład dla Claude Code:

```bash
claude mcp add --transport http manager https://manager.example.com/v1/api/mcp --header "Authorization: Bearer <mcp-key>"
```

## API i dokumentacja

Operacje zwrotów udostępnia `ReturnPackageController` pod `/v1/api/returns/packages`.
Utworzenie przyjmuje ID przesyłki; przetwarzanie (`PUT /{returnId}/process`), zakończenie
(`PUT /{returnId}/complete`) i anulowanie (`DELETE /{returnId}`) używają ID paczki zwrotnej.
Ten sam kontroler zwraca szczegóły zwrotu i stronicowaną listę dla oddziału. Kontekst zwrotów
wywołuje `ShipmentApiService` przy zmianach przesyłki; podsumowania przesyłek czytają szczegóły
zwrotu przez `ReturningApiService`.

RTM publikuje `return.cancelled` przez swój transakcyjny outbox. Manager obsługuje je w kontekście
zwrotów, przywraca pierwotną przesyłkę do `DELIVERY` i anuluje powiązaną przesyłkę zwrotną. Changeset
`return_processing_state` w Managerze zapisuje końcowe znaczniki anulowania, dzięki czemu zduplikowane
lub opóźnione zdarzenia przetwarzania nie cofną anulowania. Zmiana schematu RTM nie jest potrzebna.

Wyszukiwanie przesyłek korzysta z `ShipmentQueryPort` przez istniejący endpoint `/v1/api/shipments/read-model/search`.

`ReturnConsumedEventTransactionTest` wymaga odizolowanej bazy PostgreSQL. Działa tylko przy
`RETURN_TEST_POSTGRES=true` i pobiera połączenie z `RETURN_TEST_JDBC_URL`, `RETURN_TEST_JDBC_USER` oraz
`RETURN_TEST_JDBC_PASSWORD`. Test tworzy i usuwa własny schemat testowy.

- Prefiks API w runtime: `/v1/api`
- Endpoint zdrowia Actuatora: `/v1/api/actuator/health`
- OpenAPI konfiguruje `Application/src/main/java/com/warehouse/configuration/OpenApiConfiguration.java`
- Informacje o wydaniach są prowadzone w `CHANGELOG.md`
- Notatki o śledzeniu InPost są w `docs/inpost-global-tracking.md`
- Źródła dokumentacji Writerside są w `Writerside`
