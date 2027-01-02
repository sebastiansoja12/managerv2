package com.warehouse;

import static com.tngtech.archunit.lang.syntax.ArchRuleDefinition.noClasses;

import org.junit.jupiter.api.Test;

import com.tngtech.archunit.core.domain.JavaClasses;
import com.tngtech.archunit.core.importer.ClassFileImporter;
import com.tngtech.archunit.core.importer.ImportOption;

class DeliveryIndependenceArchitectureTest {

    private static final String DELIVERY = "com.warehouse.delivery";

    private static final JavaClasses DELIVERY_CLASSES = new ClassFileImporter()
            .withImportOption(new ImportOption.DoNotIncludeTests())
            .importPackages(DELIVERY);

    @Test
    void shouldNotKnowShipmentsPalletsOrOrchestrator() {
        noClasses().that().resideInAPackage(DELIVERY + "..")
                .should().dependOnClassesThat().resideInAnyPackage(
                        "com.warehouse.shipment..", "com.warehouse.pallet..", "com.warehouse.palletmanagement..",
                        "com.warehouse.logistics..", "com.warehouse.logisticsassignment..")
                .check(DELIVERY_CLASSES);
    }

    @Test
    void shouldKeepApiIndependentOfImplementation() {
        noClasses().that().resideInAPackage(DELIVERY + ".api..")
                .should().dependOnClassesThat().resideInAnyPackage(
                        DELIVERY + ".domain..", DELIVERY + ".application..", DELIVERY + ".infrastructure..",
                        DELIVERY + ".configuration..")
                .check(DELIVERY_CLASSES);
    }
}
