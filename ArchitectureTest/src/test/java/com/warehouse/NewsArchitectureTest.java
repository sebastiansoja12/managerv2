package com.warehouse;

import com.tngtech.archunit.core.domain.JavaClasses;
import com.tngtech.archunit.core.importer.ClassFileImporter;
import com.tngtech.archunit.core.importer.ImportOption;
import org.junit.jupiter.api.Test;

import static com.tngtech.archunit.lang.syntax.ArchRuleDefinition.classes;
import static com.tngtech.archunit.lang.syntax.ArchRuleDefinition.noClasses;

class NewsArchitectureTest {

    private static final String ROOT = "com.warehouse.organisationstructure.news";

    private static final JavaClasses NEWS_CLASSES = new ClassFileImporter()
            .withImportOption(new ImportOption.DoNotIncludeTests())
            .importPackages(ROOT);

    @Test
    void shouldKeepDomainIndependentOfApplicationAdaptersAndFrameworks() {
        noClasses().that().resideInAPackage(ROOT + ".domain..")
                .should().dependOnClassesThat().resideInAnyPackage(
                        ROOT + ".application..", ROOT + ".infrastructure..", ROOT + ".configuration..",
                        "com.warehouse.auth..", "com.warehouse.organisationstructure.api..",
                        "org.springframework..", "jakarta.persistence..", "jakarta.validation..")
                .check(NEWS_CLASSES);
    }

    @Test
    void shouldKeepApplicationIndependentOfAdaptersAndExternalContracts() {
        noClasses().that().resideInAPackage(ROOT + ".application..")
                .should().dependOnClassesThat().resideInAnyPackage(
                        ROOT + ".infrastructure..", ROOT + ".configuration..", "com.warehouse.auth..",
                        "com.warehouse.organisationstructure.api..", "jakarta.persistence..")
                .check(NEWS_CLASSES);
    }

    @Test
    void shouldConnectPrimaryAdaptersOnlyToPrimaryPorts() {
        noClasses().that().resideInAPackage(ROOT + ".infrastructure.adapter.primary..")
                .should().dependOnClassesThat().resideInAnyPackage(
                        ROOT + ".infrastructure.adapter.secondary..", ROOT + ".application.port.secondary..",
                        ROOT + ".application.service..", ROOT + ".domain.model..")
                .check(NEWS_CLASSES);
    }

    @Test
    void shouldImplementRepositoryInSecondaryAdapter() {
        classes().that().haveSimpleName("NewsRepositoryImpl")
                .should().implement(ROOT + ".application.port.secondary.NewsRepository")
                .check(NEWS_CLASSES);
    }
}
