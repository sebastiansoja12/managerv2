package com.warehouse.shipment.infrastructure.adapter.secondary;

import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import org.junit.jupiter.api.Test;

import com.warehouse.commonassets.identificator.ShipmentId;
import com.warehouse.commonassets.resilience.ServiceUnavailableException;
import com.warehouse.returning.api.ReturningApiService;
import com.warehouse.shipment.domain.exception.ReturnDetailsUnavailableException;

class ReturningServiceClientTest {

    private final ReturningApiService returningApiService = mock(ReturningApiService.class);
    private final ReturningServiceClient returningServiceClient = new ReturningServiceClient(returningApiService);

    @Test
    void shouldReportUnavailableReturnDetailsWhenReturningServiceIsCutOff() {
        final ShipmentId shipmentId = new ShipmentId(1L);
        when(returningApiService.findByShipmentId(shipmentId))
                .thenThrow(new ServiceUnavailableException("returning-track-manager"));

        assertThrows(ReturnDetailsUnavailableException.class,
                () -> returningServiceClient.findReturnByShipmentId(shipmentId));
    }
}
