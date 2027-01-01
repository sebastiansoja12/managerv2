package com.warehouse.deliveryhandover.infrastructure.adapter.secondary;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.math.BigDecimal;
import java.util.UUID;

import org.junit.jupiter.api.Test;
import org.springframework.transaction.support.TransactionOperations;

import com.warehouse.commonassets.enumeration.ShipmentStatus;
import com.warehouse.commonassets.enumeration.delivery.DeliveryTargetType;
import com.warehouse.commonassets.identificator.ProcessId;
import com.warehouse.commonassets.identificator.ShipmentId;
import com.warehouse.commonassets.identificator.SignatureId;
import com.warehouse.commonassets.identificator.TrackingNumber;
import com.warehouse.delivery.api.DeliveryApiService;
import com.warehouse.delivery.api.dto.DeliveryTargetDto;
import com.warehouse.delivery.api.dto.RecipientSignatureDto;
import com.warehouse.deliveryhandover.domain.vo.HandoverResponse;
import com.warehouse.deliveryhandover.domain.vo.RecipientConfirmation;
import com.warehouse.process.ProcessHubEventPublisher;
import com.warehouse.shipment.infrastructure.ShipmentApiService;
import com.warehouse.shipment.infrastructure.dto.ShipmentDetailsDto;
import com.warehouse.xmlconverter.ObjectConvertToStringService;

class DeliveryTargetSignatureServiceAdapterTest {

    private static final ShipmentId SHIPMENT_ID = new ShipmentId(100L);
    private static final SignatureId SIGNATURE_ID = new SignatureId(77L);
    private static final TrackingNumber TRACKING_NUMBER = new TrackingNumber("TRK-001");
    private static final DeliveryTargetDto TARGET = new DeliveryTargetDto(DeliveryTargetType.SHIPMENT, "100");

    private final DeliveryApiService deliveryApiService = mock(DeliveryApiService.class);
    private final DeliveryTargetSignatureServiceAdapter adapter =
            new DeliveryTargetSignatureServiceAdapter(deliveryApiService);

    @Test
    void shouldRegisterSignatureOfShipmentRecipient() {
        adapter.registerRecipientSignature(SHIPMENT_ID, SIGNATURE_ID,
                new RecipientConfirmation("Jan Kowalski", "<svg/>", null, null));

        verify(deliveryApiService).registerRecipientSignature(
                new RecipientSignatureDto(TARGET, SIGNATURE_ID, "Jan Kowalski", "<svg/>"));
    }

    @Test
    void shouldReportMissingSignature() {
        adapter.registerRecipientSignature(SHIPMENT_ID, null, new RecipientConfirmation(null, null, null, null));

        verify(deliveryApiService).registerRecipientSignature(new RecipientSignatureDto(TARGET, null, null, null));
    }

    @Test
    void shouldNotHandOverShipmentWhenDeliveryRefusesMissingSignature() {
        final ShipmentApiService shipmentApiService = mock(ShipmentApiService.class);
        when(shipmentApiService.getShipment(TRACKING_NUMBER)).thenReturn(
                new ShipmentDetailsDto(SHIPMENT_ID, ShipmentStatus.SENT, null, BigDecimal.ONE));
        doThrow(new IllegalStateException("Recipient signature is required for this delivery"))
                .when(deliveryApiService).registerRecipientSignature(any());
        final ShipmentHandoverServiceAdapter handoverAdapter = new ShipmentHandoverServiceAdapter(shipmentApiService,
                adapter, TransactionOperations.withoutTransaction(), mock(ProcessHubEventPublisher.class),
                mock(ObjectConvertToStringService.class));

        final HandoverResponse response = handoverAdapter.handOver(new ProcessId(UUID.randomUUID()), TRACKING_NUMBER,
                new RecipientConfirmation(null, null, null, null));

        assertThat(response).isEqualTo(HandoverResponse.failed(TRACKING_NUMBER,
                "Recipient signature is required for this delivery"));
        verify(shipmentApiService, never()).handOverShipment(any());
    }
}
