package com.warehouse.organisationstructure.operator.domain.model;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;

import java.time.Clock;
import java.time.Instant;
import java.time.ZoneOffset;

import org.junit.jupiter.api.Test;

import com.warehouse.organisationstructure.OperatorTestFixtures;
import com.warehouse.organisationstructure.operator.domain.enumeration.OperatorStatus;
import com.warehouse.organisationstructure.operator.domain.vo.OperatorSnapshot;

class OperatorFactoryTest {

    private static final Instant NOW = Instant.parse("2026-12-21T09:00:00Z");

    private final OperatorFactory factory = new OperatorFactory(Clock.fixed(NOW, ZoneOffset.UTC));

    @Test
    void shouldCreateActiveOperatorWithClockTimestamps() {
        final Operator operator = factory.create(OperatorTestFixtures.OPERATOR_ID, OperatorTestFixtures.details(),
                OperatorTestFixtures.provisioningDetails());

        final OperatorSnapshot snapshot = operator.snapshot();
        assertEquals(OperatorStatus.ACTIVE, snapshot.status());
        assertEquals(NOW, snapshot.createdAt());
        assertEquals(NOW, snapshot.updatedAt());
        assertNull(snapshot.registeringUserId());
        assertEquals(OperatorTestFixtures.OPERATOR_ID, snapshot.operatorId());
        assertEquals(OperatorTestFixtures.details(), operator.state().details());
    }
}
