package com.warehouse;

import static com.tngtech.archunit.lang.syntax.ArchRuleDefinition.noClasses;

import org.junit.jupiter.api.Test;

import com.tngtech.archunit.core.domain.JavaClasses;
import com.tngtech.archunit.core.importer.ClassFileImporter;
import com.tngtech.archunit.core.importer.ImportOption;

class ProcessHubArchitectureTest {

    private static final String PROCESS = "com.warehouse.process";

    private static final JavaClasses PROCESS_CLASSES = new ClassFileImporter()
            .withImportOption(new ImportOption.DoNotIncludeTests())
            .importPackages(PROCESS);

    @Test
    void shouldKeepDomainIndependentOfApplicationAdaptersAndFrameworks() {
        noClasses().that().resideInAPackage(PROCESS + ".domain..")
                .should().dependOnClassesThat().resideInAnyPackage(
                        PROCESS + ".application..", PROCESS + ".infrastructure..", PROCESS + ".configuration..",
                        PROCESS + ".api..", "org.springframework..", "jakarta.persistence..", "org.slf4j..")
                .check(PROCESS_CLASSES);
    }

    @Test
    void shouldKeepApplicationIndependentOfAdapters() {
        noClasses().that().resideInAPackage(PROCESS + ".application..")
                .should().dependOnClassesThat().resideInAnyPackage(
                        PROCESS + ".infrastructure..", PROCESS + ".configuration..", "jakarta.persistence..",
                        "org.springframework.data..", "org.springframework.web..")
                .check(PROCESS_CLASSES);
    }

    @Test
    void shouldConnectPrimaryAdaptersOnlyToPrimaryPorts() {
        noClasses().that().resideInAPackage(PROCESS + ".infrastructure.adapter.primary..")
                .should().dependOnClassesThat().resideInAnyPackage(
                        PROCESS + ".infrastructure.adapter.secondary..", PROCESS + ".application.port.secondary..",
                        PROCESS + ".application.service..")
                .check(PROCESS_CLASSES);
    }

    @Test
    void shouldReadProcessReadModelOnlyForSyncAndListQueries() {
        noClasses().that().haveSimpleNameNotStartingWith("ProcessReadModel")
                .and().doNotHaveSimpleName("ProcessQueryPortImpl")
                .and().doNotHaveSimpleName("ProcessConfiguration")
                .should().dependOnClassesThat().haveSimpleName("ProcessReadModelRepository")
                .check(PROCESS_CLASSES);
    }
}
