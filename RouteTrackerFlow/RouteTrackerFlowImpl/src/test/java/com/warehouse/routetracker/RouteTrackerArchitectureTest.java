package com.warehouse.routetracker;

import static org.assertj.core.api.Assertions.assertThat;

import java.io.IOException;
import java.lang.reflect.Method;
import java.lang.reflect.Modifier;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Arrays;
import java.util.List;
import java.util.stream.Stream;

import org.junit.jupiter.api.Test;

import com.warehouse.routetracker.application.port.primary.RouteTrackerLogPort;
import com.warehouse.routetracker.application.port.primary.RouteTrackerLogPortImpl;
import com.warehouse.routetracker.domain.model.RouteLogRecord;

class RouteTrackerArchitectureTest {

    @Test
    void shouldUseLocalShipmentContractWithoutShipmentManagementDependency() throws IOException {
        final String pom = Files.readString(Path.of("pom.xml"));
        final String dockerfile = Files.readString(Path.of("Dockerfile"));
        final Path sourceRoot = Path.of("src/main/java");

        try (Stream<Path> sourceFiles = Files.walk(sourceRoot)) {
            final String sources = sourceFiles
                    .filter(path -> path.toString().endsWith(".java"))
                    .map(this::readSource)
                    .reduce("", String::concat);

            assertThat(pom).doesNotContain("ShipmentManagement");
            assertThat(pom).doesNotContain("<artifactId>Common</artifactId>");
            assertThat(dockerfile).doesNotContain("Common");
            assertThat(sources).doesNotContain("com.warehouse.shipment");
            assertThat(sources).doesNotContain("com.warehouse.commonassets");
        }

        assertThat(Path.of(
                "src/main/java/com/warehouse/routetracker/infrastructure/adapter/primary/kafka/event/ShipmentChangedIntegrationEvent.java"))
                .exists();
        final Path snapshotPackage = Path.of(
                "src/main/java/com/warehouse/routetracker/infrastructure/adapter/primary/kafka/event/snapshot");
        assertThat(snapshotPackage.resolve("ShipmentEventData.java")).exists();
        assertThat(snapshotPackage.resolve("ShipmentSnapshot.java")).doesNotExist();
        assertThat(snapshotPackage.resolve("PartySnapshot.java")).doesNotExist();
        assertThat(snapshotPackage.resolve("MoneySnapshot.java")).doesNotExist();
        assertThat(snapshotPackage.resolve("SignatureSnapshot.java")).doesNotExist();

        final String changedMessage = Files.readString(Path.of(
                "src/main/java/com/warehouse/routetracker/infrastructure/adapter/primary/kafka/event/ShipmentChangedIntegrationEvent.java"));
        assertThat(changedMessage)
                .contains("final class ShipmentChangedIntegrationEvent")
                .contains("extends TenantAwareContext")
                .contains("ShipmentEventData payload")
                .contains("private final String eventType")
                .contains("private final UUID eventId")
                .doesNotContain("Instant occurredAt")
                .doesNotContain("int version");
        assertThat(Path.of(
                "src/main/java/com/warehouse/routetracker/infrastructure/adapter/primary/kafka/event/ShipmentCreatedIntegrationEvent.java"))
                .doesNotExist();
        assertThat(Path.of(
                "src/main/java/com/warehouse/routetracker/infrastructure/adapter/primary/kafka/event/ShipmentStatusChangedIntegrationEvent.java"))
                .doesNotExist();
        assertThat(Path.of(
                "src/main/java/com/warehouse/routetracker/infrastructure/adapter/primary/kafka/event/ShipmentChangedEventPayload.java"))
                .doesNotExist();
        assertThat(Path.of(
                "src/main/java/com/warehouse/routetracker/infrastructure/adapter/primary/kafka/event/TenantAwareContext.java"))
                .exists();

        final String listener = Files.readString(Path.of(
                "src/main/java/com/warehouse/routetracker/infrastructure/adapter/primary/kafka/ShipmentKafkaListener.java"));
        assertThat(listener)
                .contains("handle(final ShipmentChangedIntegrationEvent message)")
                .contains("shipmentKafkaEventMapper.map(message)")
                .doesNotContain("handle(final ShipmentStatusChangedIntegrationEvent message)")
                .doesNotContain("@Header")
                .doesNotContain("ConsumerRecord")
                .doesNotContain("ObjectMapper")
                .doesNotContain("fromIntegrationEvent")
                .doesNotContain("new ShipmentStatusStateChangeCommand")
                .doesNotContain("com.warehouse.commonassets");

        try (Stream<Path> eventSources = Files.walk(Path.of(
                "src/main/java/com/warehouse/routetracker/infrastructure/adapter/primary/kafka/event"))) {
            final String localContracts = eventSources
                    .filter(path -> path.toString().endsWith(".java"))
                    .map(this::readSource)
                    .reduce("", String::concat);
            assertThat(localContracts).doesNotContain("com.warehouse.commonassets");
        }
    }

    @Test
    void kafkaConfigurationShouldNotDependOnProducerJavaTypeHeaders() throws IOException {
        final String configuration = Files.readString(Path.of(
                "src/main/java/com/warehouse/routetracker/configuration/ShipmentKafkaConfiguration.java"));

        assertThat(configuration)
                .doesNotContain("DefaultJackson2JavaTypeMapper")
                .doesNotContain("idClassMapping")
                .doesNotContain("__TypeId__")
                .doesNotContain("TYPE_ID");
    }

    @Test
    void routeLogRecordDetailEntityShouldUsePersistenceSpecificIdentifiers() throws IOException {
        final String entity = Files.readString(Path.of(
                "src/main/java/com/warehouse/routetracker/infrastructure/adapter/secondary/entity/RouteLogRecordDetailEntity.java"));

        assertThat(entity)
                .contains("private RouteLogRecordId routeLogRecordId")
                .doesNotContain("RouteLogRecordEntity")
                .doesNotContain("@ManyToOne")
                .contains("private TenantId tenantId")
                .contains("private UserId userId")
                .contains("private DepartmentId departmentId")
                .doesNotContain("private Long tenantId")
                .doesNotContain("private Long userId")
                .doesNotContain("private Long departmentId");
    }

    @Test
    void routeLogRecordEntityShouldUsePersistenceSpecificIdentifier() throws IOException {
        final String entity = Files.readString(Path.of(
                "src/main/java/com/warehouse/routetracker/infrastructure/adapter/secondary/entity/RouteLogRecordEntity.java"));

        assertThat(entity)
                .contains("private RouteLogRecordId id")
                .doesNotContain("private String id");
    }

    @Test
    void domainShouldNotDependOnOuterLayersOrFrameworks() throws IOException {
        assertThat(importsOf("domain"))
                .filteredOn(line -> line.contains("com.warehouse.routetracker.application")
                        || line.contains("com.warehouse.routetracker.infrastructure")
                        || line.contains("com.warehouse.routetracker.configuration")
                        || line.contains("org.springframework")
                        || line.contains("jakarta.persistence")
                        || line.contains("com.fasterxml")
                        || line.contains("tools.jackson"))
                .isEmpty();
    }

    @Test
    void applicationShouldNotDependOnInfrastructure() throws IOException {
        assertThat(importsOf("application"))
                .filteredOn(line -> line.contains("com.warehouse.routetracker.infrastructure")
                        || line.contains("com.warehouse.routetracker.configuration"))
                .isEmpty();
    }

    @Test
    void routeLogRecordShouldNotExposePublicConstructorsOrSetters() {
        assertThat(RouteLogRecord.class.getConstructors()).isEmpty();
        assertThat(Arrays.stream(RouteLogRecord.class.getDeclaredMethods()).map(Method::getName))
                .filteredOn(name -> name.startsWith("set"))
                .isEmpty();
        assertThat(Arrays.stream(RouteLogRecord.class.getDeclaredFields()).filter(field -> !field.isSynthetic()))
                .allMatch(field -> Modifier.isPrivate(field.getModifiers()));
    }

    @Test
    void primaryPortShouldNotExposeAggregate() {
        assertThat(Arrays.stream(RouteTrackerLogPort.class.getMethods()).map(Method::getGenericReturnType))
                .filteredOn(type -> type.getTypeName().matches(".*\\.domain\\.model\\.RouteLogRecord\\b.*"))
                .isEmpty();
        assertThat(RouteTrackerLogPort.class).isAssignableFrom(RouteTrackerLogPortImpl.class);
    }

    private List<String> importsOf(final String layer) throws IOException {
        try (Stream<Path> sourceFiles = Files.walk(Path.of("src/main/java/com/warehouse/routetracker", layer))) {
            return sourceFiles
                    .filter(path -> path.toString().endsWith(".java"))
                    .flatMap(path -> readSource(path).lines())
                    .filter(line -> line.startsWith("import "))
                    .toList();
        }
    }

    private String readSource(final Path path) {
        try {
            return Files.readString(path);
        } catch (final IOException exception) {
            throw new IllegalStateException("Cannot read source file: " + path, exception);
        }
    }
}
