package com.warehouse.organisationstructure.operatorconfiguration.domain.enumeration;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;

class EnumValueTest {

    @Test
    void shouldExposeRegionalEnumAsEnumValue() {
        assertThat(WeightUnit.values()[0]).isInstanceOf(EnumValue.class);
    }

    @Test
    void shouldExposeDepartmentEnumAsEnumValue() {
        assertThat(DeliveryAreaMode.values()[0]).isInstanceOf(EnumValue.class);
    }

    @Test
    void shouldExposeShipmentEnumAsEnumValue() {
        assertThat(LabelFormat.values()[0]).isInstanceOf(EnumValue.class);
    }
}
