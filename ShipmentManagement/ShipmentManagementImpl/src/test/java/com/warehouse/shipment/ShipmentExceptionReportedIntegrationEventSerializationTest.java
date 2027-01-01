package com.warehouse.shipment;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;

import com.warehouse.commonassets.enumeration.ShipmentExceptionType;
import com.warehouse.commonassets.identificator.TenantId;
import com.warehouse.eventoutbox.integration.annotation.IntegrationEventType;
import com.warehouse.shipment.api.event.ShipmentExceptionReportedIntegrationEvent;
import com.warehouse.shipment.api.event.ShipmentTopics;
import com.warehouse.shipment.infrastructure.adapter.secondary.mapper.ShipmentEventDataMapper;

import tools.jackson.databind.json.JsonMapper;

class ShipmentExceptionReportedIntegrationEventSerializationTest {

    private final JsonMapper jsonMapper = JsonMapper.builder().configureForJackson2().build();

    @Test
    void shouldCarryExceptionTypeShipmentAndTenant() {
        final ShipmentExceptionReportedIntegrationEvent event = new ShipmentExceptionReportedIntegrationEvent(
                new ShipmentEventDataMapper().map(DataTestCreator.shipment().snapshot()),
                ShipmentExceptionType.DAMAGED);
        event.assignTenantId(TenantId.of(7L));

        final ShipmentExceptionReportedIntegrationEvent received = jsonMapper.readValue(
                jsonMapper.writeValueAsString(event), ShipmentExceptionReportedIntegrationEvent.class);

        assertThat(received.exceptionType()).isEqualTo(ShipmentExceptionType.DAMAGED);
        assertThat(received.payload().shipmentId()).isEqualTo(event.payload().shipmentId());
        assertThat(received.payload().sender().email()).isEqualTo(event.payload().sender().email());
        assertThat(received.tenantId()).isEqualTo(TenantId.of(7L));
    }

    @Test
    void shouldUseOwnTopicSoThatRouteTrackerDoesNotRecordExceptionsAsRouteChanges() {
        final String topic = ShipmentExceptionReportedIntegrationEvent.class
                .getAnnotation(IntegrationEventType.class).topic();

        assertThat(topic).isEqualTo("shipment.exception-reported").isNotEqualTo(ShipmentTopics.EVENTS);
    }
}
