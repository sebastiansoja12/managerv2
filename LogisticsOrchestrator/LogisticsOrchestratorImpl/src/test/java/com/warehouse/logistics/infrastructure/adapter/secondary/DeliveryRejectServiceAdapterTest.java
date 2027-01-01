package com.warehouse.logistics.infrastructure.adapter.secondary;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.util.List;
import java.util.UUID;

import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;

import com.warehouse.commonassets.enumeration.DeliveryStatus;
import com.warehouse.commonassets.identificator.DepartmentCode;
import com.warehouse.commonassets.identificator.ProcessId;
import com.warehouse.commonassets.identificator.SupplierCode;
import com.warehouse.commonassets.identificator.TrackingNumber;
import com.warehouse.deliveryreject.DeliveryRejectService;
import com.warehouse.deliveryreject.dto.DeliveryRejectResponseDetailsDto;
import com.warehouse.deliveryreject.dto.request.DeliveryRejectRequestDto;
import com.warehouse.deliveryreject.dto.response.DeliveryRejectResponseDto;
import com.warehouse.logistics.application.port.primary.command.DeliveryRejectRequest;
import com.warehouse.logistics.application.port.primary.command.ShipmentRejectItem;
import com.warehouse.logistics.application.port.primary.result.DeliveryRejectResponse;
import com.warehouse.logistics.domain.vo.RejectReason;
import com.warehouse.logistics.infrastructure.adapter.secondary.mapper.DeliveryRejectRequestMapper;
import com.warehouse.logistics.infrastructure.adapter.secondary.mapper.DeliveryRejectResponseMapper;
import com.warehouse.logistics.infrastructure.adapter.secondary.mapper.DeviceInformationDtoMapper;

class DeliveryRejectServiceAdapterTest {

    private static final ProcessId PROCESS_ID = new ProcessId(UUID.fromString("7c2d9e3f-4a5b-4c6d-8e7f-9a0b1c2d3e4f"));
    private static final TrackingNumber TRACKING_NUMBER = new TrackingNumber("TRK-1");

    private final DeliveryRejectService deliveryRejectService = mock(DeliveryRejectService.class);
    private final DeliveryRejectServiceAdapter adapter = new DeliveryRejectServiceAdapter(deliveryRejectService,
            new DeliveryRejectRequestMapper(mock(DeviceInformationDtoMapper.class)), new DeliveryRejectResponseMapper());

    @Test
    void shouldPassRejectionToDeliveryOperationAndReturnItsResult() {
        when(deliveryRejectService.processDeliveryReject(any())).thenReturn(new DeliveryRejectResponseDto(List.of(
                new DeliveryRejectResponseDetailsDto(null, null, null, null, null, null, false, "Already delivered",
                        TRACKING_NUMBER, null)), null));

        final DeliveryRejectResponse response = adapter.reject(command());

        final ArgumentCaptor<DeliveryRejectRequestDto> request = ArgumentCaptor.forClass(DeliveryRejectRequestDto.class);
        verify(deliveryRejectService).processDeliveryReject(request.capture());
        assertEquals(PROCESS_ID.value(), request.getValue().getProcessId());
        assertEquals(1, request.getValue().getDeliveryRejectDetails().size());
        assertEquals(TRACKING_NUMBER, response.details().getFirst().trackingNumber());
        assertEquals("Already delivered", response.failureDescription());
    }

    @Test
    void shouldRethrowWhenDeliveryOperationFails() {
        final IllegalStateException exception = new IllegalStateException("Boom");
        when(deliveryRejectService.processDeliveryReject(any())).thenThrow(exception);

        assertSame(exception, assertThrows(IllegalStateException.class, () -> adapter.reject(command())));
    }

    private static DeliveryRejectRequest command() {
        return new DeliveryRejectRequest(PROCESS_ID, null, List.of(new ShipmentRejectItem(TRACKING_NUMBER,
                new DepartmentCode("KT1"), new SupplierCode("SUP-01"), DeliveryStatus.REJECTED, new RejectReason("Damaged"))));
    }
}
