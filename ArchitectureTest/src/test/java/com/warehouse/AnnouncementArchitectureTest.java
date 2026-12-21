package com.warehouse;

import com.tngtech.archunit.base.DescribedPredicate;
import com.tngtech.archunit.core.domain.JavaClasses;
import com.tngtech.archunit.core.importer.ClassFileImporter;
import com.tngtech.archunit.core.importer.ImportOption;
import org.junit.jupiter.api.Test;

import static com.tngtech.archunit.lang.syntax.ArchRuleDefinition.classes;
import static com.tngtech.archunit.lang.syntax.ArchRuleDefinition.noClasses;

class AnnouncementArchitectureTest {

    private static final String ROOT = "com.warehouse.organisationstructure.announcement";

    private static final JavaClasses ANNOUNCEMENT_CLASSES = new ClassFileImporter()
            .withImportOption(new ImportOption.DoNotIncludeTests())
            .importPackages(ROOT);

    @Test
    void shouldKeepDomainIndependentOfApplicationAdaptersAndFrameworks() {
        noClasses().that().resideInAPackage(ROOT + ".domain..")
                .should().dependOnClassesThat().resideInAnyPackage(
                        ROOT + ".application..", ROOT + ".infrastructure..", ROOT + ".configuration..",
                        "com.warehouse.auth..", "com.warehouse.organisationstructure.api..",
                        "org.springframework..", "jakarta.persistence..", "jakarta.validation..")
                .check(ANNOUNCEMENT_CLASSES);
    }

    @Test
    void shouldKeepApplicationIndependentOfAdaptersAndExternalContracts() {
        noClasses().that().resideInAPackage(ROOT + ".application..")
                .should().dependOnClassesThat().resideInAnyPackage(
                        ROOT + ".infrastructure..", ROOT + ".configuration..", "com.warehouse.auth..",
                        "com.warehouse.organisationstructure.api..", "jakarta.persistence..")
                .check(ANNOUNCEMENT_CLASSES);
    }

    @Test
    void shouldConnectPrimaryAdaptersOnlyToPrimaryPorts() {
        noClasses().that().resideInAPackage(ROOT + ".infrastructure.adapter.primary..")
                .should().dependOnClassesThat().resideInAnyPackage(
                        ROOT + ".infrastructure.adapter.secondary..", ROOT + ".application.port.secondary..",
                        ROOT + ".application.service..", ROOT + ".domain.model..")
                .check(ANNOUNCEMENT_CLASSES);
    }

    @Test
    void shouldImplementOutboundPortsInSecondaryAdapters() {
        classes().that().resideInAPackage(ROOT + ".infrastructure.adapter.secondary")
                .and().haveSimpleNameEndingWith("ServiceAdapter")
                .should().implement(DescribedPredicate.describe("an application secondary port",
                        javaClass -> javaClass.getPackageName().equals(ROOT + ".application.port.secondary")))
                .check(ANNOUNCEMENT_CLASSES);
        classes().that().haveSimpleName("AnnouncementRepositoryImpl")
                .should().implement(ROOT + ".application.port.secondary.AnnouncementRepository")
                .check(ANNOUNCEMENT_CLASSES);
    }
}
