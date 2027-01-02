package com.warehouse.deliveryhandover.infrastructure.adapter.secondary;

import static org.assertj.core.api.Assertions.assertThat;
import com.warehouse.commonassets.enumeration.HandoverPlace;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.inOrder;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.math.BigDecimal;
import java.util.UUID;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.mockito.InOrder;
import org.springframework.transaction.PlatformTransactionManager;
import org.springframework.transaction.support.SimpleTransactionStatus;
import org.springframework.transaction.support.TransactionTemplate;

import com.warehouse.commonassets.enumeration.ShipmentStatus;
import com.warehouse.commonassets.enumeration.delivery.DeliveryTargetType;
import com.warehouse.commonassets.identificator.ProcessId;
import com.warehouse.commonassets.identificator.ShipmentId;
import com.warehouse.commonassets.identificator.TrackingNumber;
import com.warehouse.delivery.api.DeliveryApiService;
import com.warehouse.delivery.api.dto.DeliveryTargetDto;
import com.warehouse.delivery.api.dto.RecipientSignatureDto;
import com.warehouse.deliveryhandover.domain.vo.HandoverResponse;
import com.warehouse.deliveryhandover.domain.vo.RecipientConfirmation;
import com.warehouse.process.ProcessHubEventPublisher;
import com.warehouse.shipment.infrastructure.ShipmentApiService;
import com.warehouse.shipment.infrastructure.dto.ShipmentDetailsDto;
import com.warehouse.shipment.infrastructure.dto.HandoverReceiptDto;
import com.warehouse.shipment.infrastructure.dto.ShipmentHandoverRequestDto;
import com.warehouse.xmlconverter.ObjectConvertToStringService;

class ShipmentHandoverServiceAdapterTest {

    private static final ProcessId PROCESS_ID =
            new ProcessId(UUID.fromString("5a0b7c1d-2e3f-4a5b-8c6d-7e8f9a0b1c2d"));
    private static final TrackingNumber TRACKING_NUMBER = new TrackingNumber("TRK-001");
    private static final ShipmentId SHIPMENT_ID = new ShipmentId(100L);
    private static final DeliveryTargetDto TARGET = new DeliveryTargetDto(DeliveryTargetType.SHIPMENT, "100");

    private final ShipmentApiService shipmentApiService = mock(ShipmentApiService.class);
    private final DeliveryApiService deliveryApiService = mock(DeliveryApiService.class);
    private final PlatformTransactionManager transactionManager = mock(PlatformTransactionManager.class);

    private final SimpleTransactionStatus transaction = new SimpleTransactionStatus();

    private final ShipmentHandoverServiceAdapter adapter = new ShipmentHandoverServiceAdapter(shipmentApiService,
            new DeliveryTargetSignatureServiceAdapter(deliveryApiService), new TransactionTemplate(transactionManager),
            mock(ProcessHubEventPublisher.class), mock(ObjectConvertToStringService.class));

    @BeforeEach
    void setUp() {
        when(transactionManager.getTransaction(any())).thenReturn(transaction);
        when(shipmentApiService.getShipment(TRACKING_NUMBER)).thenReturn(shipment(ShipmentStatus.SENT));
        when(shipmentApiService.handOverShipment(any())).thenReturn(shipment(ShipmentStatus.DELIVERY));
    }

    @Test
    void shouldRegisterSignatureAndHandOverShipmentInOneTransaction() {
        final HandoverResponse response = adapter.handOver(PROCESS_ID, TRACKING_NUMBER,
                new RecipientConfirmation("Jan Kowalski", "<svg/>", null, null));

        final ArgumentCaptor<RecipientSignatureDto> signature =
                ArgumentCaptor.forClass(RecipientSignatureDto.class);
        final ArgumentCaptor<ShipmentHandoverRequestDto> handover =
                ArgumentCaptor.forClass(ShipmentHandoverRequestDto.class);
        final InOrder inOrder = inOrder(transactionManager, deliveryApiService, shipmentApiService);
        inOrder.verify(transactionManager).getTransaction(any());
        inOrder.verify(deliveryApiService).registerRecipientSignature(signature.capture());
        inOrder.verify(shipmentApiService).handOverShipment(handover.capture());
        inOrder.verify(transactionManager).commit(transaction);
        assertThat(response).isEqualTo(HandoverResponse.handedOver(TRACKING_NUMBER, SHIPMENT_ID));
        assertThat(signature.getValue().target()).isEqualTo(TARGET);
        assertThat(signature.getValue().signerName()).isEqualTo("Jan Kowalski");
        assertThat(signature.getValue().signature()).isEqualTo("<svg/>");
        assertThat(signature.getValue().signatureId()).isNotNull().isEqualTo(handover.getValue().signatureId());
        assertThat(handover.getValue().handoverReceipt())
                .isEqualTo(new HandoverReceiptDto(HandoverPlace.RECIPIENT, "Jan Kowalski", null));
    }

    @Test
    void shouldSendNeighbourNameAndCourierNoteWithHandover() {
        adapter.handOver(PROCESS_ID, TRACKING_NUMBER,
                new RecipientConfirmation(" Ewa Sąsiadka ", "<svg/>", HandoverPlace.NEIGHBOUR, " nr 5 "));

        final ArgumentCaptor<ShipmentHandoverRequestDto> handover =
                ArgumentCaptor.forClass(ShipmentHandoverRequestDto.class);
        verify(shipmentApiService).handOverShipment(handover.capture());
        assertThat(handover.getValue().handoverReceipt())
                .isEqualTo(new HandoverReceiptDto(HandoverPlace.NEIGHBOUR, "Ewa Sąsiadka", "nr 5"));
    }

    @Test
    void shouldNotNameAnyoneWhenShipmentWasLeftInSafePlace() {
        adapter.handOver(PROCESS_ID, TRACKING_NUMBER,
                new RecipientConfirmation("Ewa Sąsiadka", null, HandoverPlace.SAFE_PLACE, "za furtką"));

        verify(shipmentApiService).handOverShipment(new ShipmentHandoverRequestDto(TRACKING_NUMBER, null,
                new HandoverReceiptDto(HandoverPlace.SAFE_PLACE, null, "za furtką")));
    }

    @Test
    void shouldHandOverShipmentWithoutSignatureIdWhenRecipientDidNotSign() {
        adapter.handOver(PROCESS_ID, TRACKING_NUMBER, new RecipientConfirmation(null, null, null, null));

        verify(deliveryApiService).registerRecipientSignature(
                new RecipientSignatureDto(TARGET, null, null, null));
        verify(shipmentApiService).handOverShipment(new ShipmentHandoverRequestDto(TRACKING_NUMBER, null,
                new HandoverReceiptDto(HandoverPlace.RECIPIENT, null, null)));
    }

    @Test
    void shouldNotHandOverShipmentWhenDeliveryRefusesMissingSignature() {
        doThrow(new IllegalStateException("Recipient signature is required for this delivery"))
                .when(deliveryApiService).registerRecipientSignature(any());

        final HandoverResponse response = adapter.handOver(PROCESS_ID, TRACKING_NUMBER,
                new RecipientConfirmation(null, null, null, null));

        assertThat(response).isEqualTo(HandoverResponse.failed(TRACKING_NUMBER,
                "Recipient signature is required for this delivery"));
        verify(shipmentApiService, never()).handOverShipment(any());
        verify(transactionManager).rollback(transaction);
        verify(transactionManager, never()).commit(any());
    }

    @Test
    void shouldRollBackRegisteredSignatureWhenShipmentCannotBeHandedOver() {
        when(shipmentApiService.handOverShipment(any()))
                .thenThrow(new IllegalStateException("Shipment cannot be handed over from status DELIVERY"));

        final HandoverResponse response = adapter.handOver(PROCESS_ID, TRACKING_NUMBER,
                new RecipientConfirmation("Jan Kowalski", "<svg/>", null, null));

        assertThat(response).isEqualTo(HandoverResponse.failed(TRACKING_NUMBER,
                "Shipment cannot be handed over from status DELIVERY"));
        verify(transactionManager).rollback(transaction);
        verify(transactionManager, never()).commit(any());
    }

    private static ShipmentDetailsDto shipment(final ShipmentStatus status) {
        return new ShipmentDetailsDto(SHIPMENT_ID, status, null, BigDecimal.ONE);
    }
}
