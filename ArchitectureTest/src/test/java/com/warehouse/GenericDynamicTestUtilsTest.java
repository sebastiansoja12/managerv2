package com.warehouse;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertThrows;

import org.junit.jupiter.api.Test;
import org.opentest4j.AssertionFailedError;

import com.tngtech.archunit.core.domain.JavaClass;
import com.tngtech.archunit.core.importer.ClassFileImporter;
import com.warehouse.organisationstructure.operatorconfiguration.application.port.primary.OperatorConfigurationPortImpl;
import com.warehouse.eventoutbox.consumption.IntegrationEventRetryTopics;
import com.warehouse.organisationstructure.operatorconfiguration.domain.vo.ShipmentLimits;

class GenericDynamicTestUtilsTest {

    @Test
    void shouldNotTreatContextNameContainingConfigurationAsConfigurationPackage() {
        final JavaClass javaClass = new ClassFileImporter().importClass(ShipmentLimits.class);

        assertDoesNotThrow(() -> GenericDynamicTestUtils
                .classShouldNotHaveDependenciesToPackage(javaClass, "configuration").getExecutable().execute());
    }

    @Test
    void shouldReportDependencyToConfigurationPackageSegment() {
        final JavaClass javaClass = new ClassFileImporter().importClass(IntegrationEventRetryTopics.class);

        assertThrows(AssertionFailedError.class, () -> GenericDynamicTestUtils
                .classShouldNotHaveDependenciesToPackage(javaClass, "configuration").getExecutable().execute());
    }

    @Test
    void shouldReportDependencyToSubpackageOfNotAllowedPackage() {
        final JavaClass javaClass = new ClassFileImporter().importClass(OperatorConfigurationPortImpl.class);

        assertThrows(AssertionFailedError.class, () -> GenericDynamicTestUtils
                .classShouldNotHaveDependenciesToPackage(javaClass, "org.springframework").getExecutable().execute());
    }
}
