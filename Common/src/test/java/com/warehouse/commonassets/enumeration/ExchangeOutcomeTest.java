package com.warehouse.commonassets.enumeration;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.Test;

class ExchangeOutcomeTest {

    @Test
    void shouldBeSuccessfulWithoutFault() {
        assertEquals(ExchangeOutcome.SUCCESS, ExchangeOutcome.of(null));
    }

    @Test
    void shouldFailWhenFaultIsDescribed() {
        assertEquals(ExchangeOutcome.FAILURE, ExchangeOutcome.of("Shipment not found"));
    }
}
