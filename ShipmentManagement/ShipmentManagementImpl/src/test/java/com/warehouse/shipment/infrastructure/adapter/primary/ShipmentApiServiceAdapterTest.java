package com.warehouse.shipment.infrastructure.adapter.primary;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import com.warehouse.commonassets.context.OperatorContext;
import com.warehouse.commonassets.enumeration.DeliveryStatus;
import com.warehouse.commonassets.enumeration.ProcessType;
import com.warehouse.commonassets.enumeration.CountryCode;
import com.warehouse.commonassets.enumeration.ShipmentStatus;
import com.warehouse.commonassets.identificator.BillingCustomerId;
import com.warehouse.commonassets.identificator.DepartmentId;
import com.warehouse.commonassets.identificator.OperatorId;
import com.warehouse.commonassets.identificator.PriceQuoteId;
import com.warehouse.commonassets.identificator.ProcessId;
import com.warehouse.commonassets.identificator.TrackingNumber;
import com.warehouse.commonassets.identificator.ShipmentId;
import com.warehouse.shipment.application.port.primary.ShipmentPort;
import com.warehouse.shipment.application.port.primary.command.ShipmentDeliveryCommand;
import com.warehouse.shipment.application.port.primary.result.ShipmentRejectionResult;
import com.warehouse.shipment.application.port.primary.result.ShipmentRerouteResult;
import com.warehouse.shipment.application.port.primary.result.ShipmentResult;
import com.warehouse.shipment.application.port.primary.result.ShipmentReturnResult;
import com.warehouse.shipment.application.port.primary.result.ShipmentRouteLog;
import com.warehouse.shipment.api.event.snapshot.PaymentStateDto;
import com.warehouse.shipment.domain.enumeration.DeliveryMethod;
import com.warehouse.shipment.domain.enumeration.PaymentState;
import com.warehouse.shipment.domain.model.Shipment;
import com.warehouse.shipment.domain.model.ShipmentFixture;
import com.warehouse.shipment.domain.vo.Party;
import com.warehouse.shipment.domain.vo.RouteLogRecord;
import com.warehouse.shipment.domain.vo.RouteLogRecordDetail;
import com.warehouse.shipment.domain.vo.RouteLogRecordDetails;
import com.warehouse.shipment.infrastructure.adapter.primary.mapper.ShipmentApiServiceMapper;
import com.warehouse.shipment.infrastructure.dto.ShipmentBillingPartyDto;
import com.warehouse.shipment.infrastructure.dto.ShipmentPaymentReferenceDto;
import com.warehouse.shipment.infrastructure.dto.ShipmentRejectRequestDto;
import com.warehouse.shipment.infrastructure.dto.ShipmentRejectRequestItemDto;
import com.warehouse.shipment.infrastructure.dto.ShipmentRejectResponseDto;
import com.warehouse.shipment.infrastructure.dto.ShipmentRejectResponseItemDto;
import com.warehouse.shipment.infrastructure.dto.ShipmentReturnRequestDetailsDto;
import com.warehouse.shipment.infrastructure.dto.ShipmentReturnResponseDto;
import com.warehouse.shipment.infrastructure.dto.ShipmentTrackingDto;
import com.warehouse.shipment.infrastructure.dto.SourceShipmentDto;

@ExtendWith(MockitoExtension.class)
class ShipmentApiServiceAdapterTest {

    @Mock
    private ShipmentPort shipmentPort;

    private ShipmentApiServiceAdapter adapter;

    @BeforeEach
    void setUp() {
        this.adapter = new ShipmentApiServiceAdapter(this.shipmentPort, new ShipmentApiServiceMapper(), new OperatorContext());
    }

    @Test
    void shouldReturnSourceShipmentOfRelatedShipment() {
        when(this.shipmentPort.findSourceShipment(new ShipmentId(2L)))
                .thenReturn(Optional.of(shipmentResult(new ShipmentId(2L))));

        final Optional<SourceShipmentDto> sourceShipment = this.adapter.findSourceShipment(new ShipmentId(2L));

        assertTrue(sourceShipment.isPresent());
        assertEquals(new ShipmentId(1L), sourceShipment.get().shipmentId());
    }

    @Test
    void shouldReturnEmptyWhenShipmentHasNoSourceShipment() {
        when(this.shipmentPort.findSourceShipment(new ShipmentId(2L))).thenReturn(Optional.empty());

        assertTrue(this.adapter.findSourceShipment(new ShipmentId(2L)).isEmpty());
    }

    @Test
    void shouldMapRejectionResultToResponse() {
        when(this.shipmentPort.rejectShipment(org.mockito.ArgumentMatchers.any(ShipmentDeliveryCommand.class)))
                .thenReturn(new ShipmentRejectionResult(new ShipmentId(1L), new ShipmentId(99L),
                        new TrackingNumber("FTM-REDIRECT-99")));

        final ShipmentRejectResponseItemDto response = reject(1L, "REJECTED").shipments().getFirst();

        assertEquals(1L, response.shipmentId());
        assertEquals(99L, response.newShipmentId());
        assertEquals("FTM-REDIRECT-99", response.newTrackingNumber());
        assertTrue(response.loggedInTracker());
        assertTrue(response.success());
        assertNull(response.errorMessage());
    }

    @Test
    void shouldMapRejectionRequestToDeliveryCommand() {
        final ArgumentCaptor<ShipmentDeliveryCommand> commandCaptor =
                ArgumentCaptor.forClass(ShipmentDeliveryCommand.class);
        when(this.shipmentPort.rejectShipment(commandCaptor.capture()))
                .thenReturn(new ShipmentRejectionResult(new ShipmentId(7L), new ShipmentId(7L), null));

        reject(7L, "REJECTED");

        assertEquals(new ShipmentId(7L), commandCaptor.getValue().getShipmentId());
        assertEquals(DeliveryMethod.COURIER, commandCaptor.getValue().getDeliveryMethod());
        assertEquals(DeliveryStatus.REJECTED, commandCaptor.getValue().getDeliveryStatus());
    }

    @Test
    void shouldReturnFailureResponseWhenPortRejectsOperation() {
        doThrow(new IllegalStateException("Cannot reject shipment"))
                .when(this.shipmentPort).rejectShipment(
                        org.mockito.ArgumentMatchers.any(ShipmentDeliveryCommand.class));

        final ShipmentRejectResponseItemDto response = reject(5L, "REJECTED").shipments().getFirst();

        assertEquals(5L, response.shipmentId());
        assertEquals(5L, response.newShipmentId());
        assertFalse(response.loggedInTracker());
        assertFalse(response.success());
        assertEquals("Cannot reject shipment", response.errorMessage());
    }

    @Test
    void shouldMapReturnResultToResponse() {
        when(this.shipmentPort.returnShipment(new ShipmentId(3L), new ShipmentId(30L)))
                .thenReturn(new ShipmentReturnResult(new ShipmentId(3L), new ShipmentId(30L),
                        new TrackingNumber("FTM-RETURN-30")));

        final ShipmentReturnResponseDto response = this.adapter.returnShipment(new ShipmentId(3L), new ShipmentId(30L));

        assertEquals(new ShipmentId(30L), response.newShipmentId());
        assertEquals("FTM-RETURN-30", response.newTrackingNumber());
    }

    private ShipmentRejectResponseDto reject(final long shipmentId, final String deliveryStatus) {
        final ShipmentRejectRequestItemDto item = new ShipmentRejectRequestItemDto(
                shipmentId,
                "RETURN",
                deliveryStatus,
                "RETURN"
        );
        return this.adapter.rejectShipment(new ShipmentRejectRequestDto(List.of(item)));
    }

    private ShipmentResult shipmentResult(final ShipmentId relatedShipmentId) {
        final Shipment shipment = ShipmentFixture.builder()
                .shipmentRelatedId(relatedShipmentId)
                .build();
        return new ShipmentResult(shipment.snapshot());
    }

    @Test
    void shouldReturnBillingPartyOfShipmentWithPriceQuote() {
        final Shipment shipment = Shipment.rehydrate(new ShipmentId(1L),
                new Party("Jan", "Kowalski", "jan@example.com", "500600700", "Kraków", "31-147", "Długa 1",
                        CountryCode.PL), null, ShipmentStatus.CREATED, null, null, null, null, null, false, false,
                null, new TrackingNumber("TRK-INV"), null, null, null, null, null, null, null, null, null, null,
                null, null, PaymentState.PAID, new PriceQuoteId(20L), new BillingCustomerId(7L), null);
        when(shipmentPort.findByPriceQuote(new PriceQuoteId(20L)))
                .thenReturn(Optional.of(new ShipmentResult(shipment.snapshot())));

        final ShipmentBillingPartyDto party = adapter.findBillingParty(new PriceQuoteId(20L)).orElseThrow();

        assertEquals("Kowalski", party.sender().lastName());
        assertEquals("jan@example.com", party.sender().email());
        assertEquals("PL", party.sender().countryCode());
        assertEquals(new BillingCustomerId(7L), party.billingCustomerId());
    }

    @Test
    void shouldReturnNoBillingPartyWhenNoShipmentHasPriceQuote() {
        when(shipmentPort.findByPriceQuote(new PriceQuoteId(21L))).thenReturn(Optional.empty());

        assertTrue(adapter.findBillingParty(new PriceQuoteId(21L)).isEmpty());
    }

    @Test
    void shouldReturnPaymentReferenceOfShipmentOperator() {
        final TrackingNumber trackingNumber = new TrackingNumber("TRK-PAY");
        final Shipment shipment = Shipment.rehydrate(new ShipmentId(1L), null, null, ShipmentStatus.CREATED, null,
                null, null, null, null, false, false, null, trackingNumber, null, null, null, null, null, null, null,
                null, null, null, null, null, PaymentState.UNPAID, new PriceQuoteId(20L), new BillingCustomerId(55L), null);
        when(shipmentPort.findOperator(trackingNumber)).thenReturn(Optional.of(OperatorId.of(10L)));
        when(shipmentPort.loadShipment(trackingNumber)).thenReturn(new ShipmentResult(shipment.snapshot()));

        final ShipmentPaymentReferenceDto reference = adapter.findPaymentReference(trackingNumber).orElseThrow();

        assertEquals(OperatorId.of(10L), reference.operatorId());
        assertEquals(PaymentStateDto.UNPAID, reference.paymentState());
        assertEquals(new PriceQuoteId(20L), reference.priceQuoteId());
        assertEquals(new BillingCustomerId(55L), reference.billingCustomerId());
    }

    @Test
    void shouldReturnPaymentReferenceWithoutStateForLegacyShipment() {
        final TrackingNumber trackingNumber = new TrackingNumber("TRK-LEGACY");
        final Shipment shipment = Shipment.rehydrate(new ShipmentId(1L), null, null, ShipmentStatus.CREATED, null,
                null, null, null, null, false, false, null, trackingNumber, null, null, null, null, null, null, null,
                null, null, null, null, null, null, null, null, null);
        when(shipmentPort.findOperator(trackingNumber)).thenReturn(Optional.of(OperatorId.of(10L)));
        when(shipmentPort.loadShipment(trackingNumber)).thenReturn(new ShipmentResult(shipment.snapshot()));

        final ShipmentPaymentReferenceDto reference = adapter.findPaymentReference(trackingNumber).orElseThrow();

        assertNull(reference.paymentState());
        assertNull(reference.priceQuoteId());
    }

    @Test
    void shouldReturnNoPaymentReferenceWhenShipmentDoesNotExist() {
        final TrackingNumber trackingNumber = new TrackingNumber("UNKNOWN");
        when(shipmentPort.findOperator(trackingNumber)).thenReturn(Optional.empty());

        assertTrue(adapter.findPaymentReference(trackingNumber).isEmpty());
    }

    @Test
    void shouldReturnEmptyRerouteDetailsWhenShipmentDoesNotExist() {
        final TrackingNumber trackingNumber = new TrackingNumber("UNKNOWN");
        when(shipmentPort.findOperator(trackingNumber)).thenReturn(Optional.empty());

        assertTrue(adapter.getShipmentForReroute(trackingNumber).isEmpty());
    }

    @Test
    void shouldNotFindShipmentForReturnRequestOfAnotherOperator() {
        final TrackingNumber trackingNumber = new TrackingNumber("MGR-RET-1");
        when(shipmentPort.findOperator(trackingNumber)).thenReturn(Optional.of(new OperatorId(7L)));

        assertTrue(adapter.findShipmentForReturnRequest(new OperatorId(8L), trackingNumber).isEmpty());
        verify(shipmentPort, never()).loadShipmentForReroute(trackingNumber);
    }

    @Test
    void shouldFindShipmentForReturnRequestWithRecipientAndDestination() {
        final TrackingNumber trackingNumber = new TrackingNumber("MGR-RET-1");
        final Shipment shipment = ShipmentFixture.builder()
                .shipmentId(new ShipmentId(5L))
                .trackingNumber(trackingNumber)
                .shipmentStatus(ShipmentStatus.DELIVERY)
                .sender(Party.builder().firstName("Jan").email("sender@x.pl").countryCode(CountryCode.PL).build())
                .recipient(Party.builder().firstName("Anna").email("anna@x.pl").countryCode(CountryCode.DE).build())
                .build();
        when(shipmentPort.findOperator(trackingNumber)).thenReturn(Optional.of(new OperatorId(7L)));
        when(shipmentPort.loadShipmentForReroute(trackingNumber))
                .thenReturn(new ShipmentRerouteResult(shipment.snapshot(), false));
        when(shipmentPort.resolveDestinationDepartment(new ShipmentId(5L)))
                .thenReturn(Optional.of(new DepartmentId(3L)));

        final ShipmentReturnRequestDetailsDto details = adapter
                .findShipmentForReturnRequest(new OperatorId(7L), trackingNumber)
                .orElseThrow();

        assertEquals(new ShipmentId(5L), details.shipmentId());
        assertEquals(ShipmentStatus.DELIVERY, details.status());
        assertEquals("anna@x.pl", details.recipient().email());
        assertEquals("DE", details.recipient().countryCode());
        assertEquals(new DepartmentId(3L), details.destinationDepartmentId());
    }

    @Test
    void shouldReturnTrackingEventsFromNewestToOldest() {
        final TrackingNumber trackingNumber = new TrackingNumber("TRK-001");
        final ProcessId processId = new ProcessId(UUID.fromString("6f0f3a5e-2d0c-4b8e-9a39-2f7d0d3c1a11"));
        final RouteLogRecord routeLog = new RouteLogRecord(processId, new ShipmentId(1L), new RouteLogRecordDetails(Set.of(
                routeEvent(1L, LocalDateTime.of(2026, 10, 20, 8, 0), ShipmentStatus.CREATED),
                routeEvent(2L, LocalDateTime.of(2026, 10, 21, 9, 30), ShipmentStatus.SENT))), null, null);
        when(this.shipmentPort.loadShipmentWithRouteLog(trackingNumber))
                .thenReturn(new ShipmentRouteLog(shipmentResult(null), routeLog, null, false));

        final ShipmentTrackingDto tracking = this.adapter.getShipmentTracking(trackingNumber);

        assertEquals(new ShipmentId(1L), tracking.shipmentId());
        assertEquals(2, tracking.events().size());
        assertEquals(ShipmentStatus.SENT, tracking.events().getFirst().status());
        assertEquals("KT1", tracking.events().getFirst().departmentCode());
        assertEquals(processId, tracking.events().getFirst().processId());
    }

    @Test
    void shouldReturnNoTrackingEventsWhenRouteLogIsUnavailable() {
        final TrackingNumber trackingNumber = new TrackingNumber("TRK-002");
        when(this.shipmentPort.loadShipmentWithRouteLog(trackingNumber))
                .thenReturn(new ShipmentRouteLog(shipmentResult(null), null, null, false));

        assertTrue(this.adapter.getShipmentTracking(trackingNumber).events().isEmpty());
    }

    private RouteLogRecordDetail routeEvent(final Long id, final LocalDateTime timestamp, final ShipmentStatus status) {
        return new RouteLogRecordDetail(id, null, "1.0.0", null, "courier", null, null, "KT1", status,
                "Status changed", timestamp, ProcessType.CREATED, "<request/>");
    }
}
