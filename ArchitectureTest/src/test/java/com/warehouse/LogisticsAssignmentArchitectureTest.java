package com.warehouse;

import com.tngtech.archunit.base.DescribedPredicate;
import com.tngtech.archunit.core.domain.JavaClasses;
import com.tngtech.archunit.core.importer.ClassFileImporter;
import com.tngtech.archunit.core.importer.ImportOption;
import org.junit.jupiter.api.Test;

import static com.tngtech.archunit.lang.syntax.ArchRuleDefinition.classes;
import static com.tngtech.archunit.lang.syntax.ArchRuleDefinition.noClasses;

class LogisticsAssignmentArchitectureTest {

    private static final String ASSIGNMENT = "com.warehouse.logisticsassignment";

    private static final JavaClasses ASSIGNMENT_CLASSES = new ClassFileImporter()
            .withImportOption(new ImportOption.DoNotIncludeTests())
            .importPackages(ASSIGNMENT);

    private static final JavaClasses LOGISTICS_CLASSES = new ClassFileImporter()
            .withImportOption(new ImportOption.DoNotIncludeTests())
            .importPackages("com.warehouse.logistics");

    @Test
    void shouldKeepDomainIndependentOfApplicationAdaptersAndFrameworks() {
        noClasses().that().resideInAPackage(ASSIGNMENT + ".domain..")
                .should().dependOnClassesThat().resideInAnyPackage(
                        ASSIGNMENT + ".application..", ASSIGNMENT + ".infrastructure..", ASSIGNMENT + ".configuration..",
                        ASSIGNMENT + ".api..", "org.springframework..", "jakarta.persistence..",
                        "com.fasterxml.jackson..", "org.slf4j..")
                .check(ASSIGNMENT_CLASSES);
    }

    @Test
    void shouldKeepApplicationIndependentOfAdapters() {
        noClasses().that().resideInAPackage(ASSIGNMENT + ".application..")
                .should().dependOnClassesThat().resideInAnyPackage(
                        ASSIGNMENT + ".infrastructure..", ASSIGNMENT + ".configuration..", "jakarta.persistence..")
                .check(ASSIGNMENT_CLASSES);
    }

    @Test
    void shouldConnectPrimaryAdaptersOnlyToPrimaryPorts() {
        noClasses().that().resideInAPackage(ASSIGNMENT + ".infrastructure.adapter.primary..")
                .should().dependOnClassesThat().resideInAnyPackage(
                        ASSIGNMENT + ".infrastructure.adapter.secondary..", ASSIGNMENT + ".application.port.secondary..")
                .check(ASSIGNMENT_CLASSES);
    }

    @Test
    void shouldImplementSecondaryPortsInSecondaryAdapters() {
        classes().that().resideInAPackage(ASSIGNMENT + ".infrastructure.adapter.secondary")
                .and().haveSimpleNameEndingWith("ServiceAdapter")
                .should().implement(DescribedPredicate.describe("an application secondary port",
                        javaClass -> javaClass.getPackageName().equals(ASSIGNMENT + ".application.port.secondary")))
                .check(ASSIGNMENT_CLASSES);
        classes().that().haveSimpleName("DepartmentAssignmentRunRepositoryImpl")
                .should().implement(ASSIGNMENT + ".application.port.secondary.DepartmentAssignmentRunRepository")
                .check(ASSIGNMENT_CLASSES);
    }

    @Test
    void shouldAccessAssignmentFromOtherLogisticsPackagesOnlyThroughApi() {
        noClasses().that().resideInAPackage("com.warehouse.logistics..")
                .and().resideOutsideOfPackage(ASSIGNMENT + "..")
                .should().dependOnClassesThat().resideInAnyPackage(
                        ASSIGNMENT + ".domain..", ASSIGNMENT + ".application..", ASSIGNMENT + ".infrastructure..",
                        ASSIGNMENT + ".configuration..")
                .check(LOGISTICS_CLASSES);
    }
}
