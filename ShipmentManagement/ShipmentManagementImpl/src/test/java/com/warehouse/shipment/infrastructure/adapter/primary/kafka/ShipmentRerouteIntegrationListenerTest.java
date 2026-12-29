package com.warehouse.shipment.infrastructure.adapter.primary.kafka;

import com.warehouse.commonassets.context.TenantContext;
import com.warehouse.commonassets.identificator.ShipmentId;
import com.warehouse.commonassets.identificator.TenantId;
import com.warehouse.commonassets.identificator.TrackingNumber;
import com.warehouse.reroute.api.event.ShipmentRerouteRequestedIntegrationEvent;
import com.warehouse.reroute.api.event.snapshot.ReroutePartyData;
import com.warehouse.shipment.application.port.primary.ShipmentPort;
import com.warehouse.shipment.domain.exception.ShipmentRequestRejectedException;
import com.warehouse.shipment.domain.exception.enumeration.ErrorCode;
import com.warehouse.shipment.domain.vo.ShipmentOwnerContext;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.time.Instant;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

class ShipmentRerouteIntegrationListenerTest {

    private static final String TRACKING_NUMBER = "KT1-0001";

    private final ShipmentPort shipmentPort = mock(ShipmentPort.class);

    private final ShipmentRerouteIntegrationListener listener =
            new ShipmentRerouteIntegrationListener(this.shipmentPort, new TenantContext());

    @BeforeEach
    void setUp() {
        when(this.shipmentPort.findContext(new TrackingNumber(TRACKING_NUMBER)))
                .thenReturn(new ShipmentOwnerContext(new TenantId(77L)));
    }

    @Test
    void shouldRetryRerouteWhenDepartmentLookupIsUnavailable() {
        rejectWith(ErrorCode.SERVICE_UNAVAILABLE);

        assertThrows(ShipmentRequestRejectedException.class, () -> this.listener.handle(event()));
    }

    @Test
    void shouldSkipRerouteWhenNoDepartmentServesNewAddress() {
        rejectWith(ErrorCode.DESTINATION_DEPARTMENT_NOT_AVAILABLE);

        assertDoesNotThrow(() -> this.listener.handle(event()));
    }

    private void rejectWith(final ErrorCode errorCode) {
        doThrow(new ShipmentRequestRejectedException(errorCode)).when(this.shipmentPort).reroute(any());
    }

    private ShipmentRerouteRequestedIntegrationEvent event() {
        final ReroutePartyData party = new ReroutePartyData("Jan", "Kowalski", "jan@example.com", "123456789",
                "Katowice", "40-001", "Mariacka 1", "PL");
        return new ShipmentRerouteRequestedIntegrationEvent(1L, new ShipmentId(1L), TRACKING_NUMBER, party, party,
                Instant.parse("2026-12-29T12:00:00Z"));
    }
}
