package com.warehouse.logistics.infrastructure.adapter.primary.mapper;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;
import java.util.UUID;

import org.junit.jupiter.api.Test;

import com.warehouse.commonassets.identificator.ProcessId;
import com.warehouse.commonassets.identificator.TrackingNumber;
import com.warehouse.logistics.application.port.primary.result.ShipmentMissedDetail;
import com.warehouse.logistics.application.port.primary.result.ShipmentMissedResult;
import com.warehouse.logistics.infrastructure.adapter.primary.TerminalProcessContext;
import com.warehouse.terminal.jaxb.DeliveryMissedResponseDetailType;
import com.warehouse.terminal.jaxb.MissedResponse;

class MissedMapperTest {

    private static final ProcessId PROCESS_ID = new ProcessId(UUID.randomUUID());

    @Test
    void shouldMapAttemptNumberAndLimitToResponse() {
        final TerminalProcessContext context = new TerminalProcessContext(PROCESS_ID, null);

        final MissedResponse response = new MissedMapper().map(context, new ShipmentMissedResult(List.of(
                new ShipmentMissedDetail(new TrackingNumber("TRK-1"), 1, 3))));

        assertEquals(PROCESS_ID.value().toString(), response.getProcessId());
        assertTrue(response.isSuccess());
        final DeliveryMissedResponseDetailType detail =
                response.getDeliveryMissedResponseDetails().getDeliveryMissedResponseDetail().getFirst();
        assertEquals("TRK-1", detail.getTrackingNumber());
        assertEquals(1, detail.getDeliveryAttemptNumber());
        assertEquals(3, detail.getMaxDeliveryAttempts());
    }
}
