package com.warehouse.deliveryhandover;

import static org.junit.jupiter.api.Assertions.assertEquals;
import com.warehouse.deliveryhandover.domain.vo.RecipientConfirmation;
import com.warehouse.commonassets.enumeration.HandoverPlace;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.lenient;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.verifyNoMoreInteractions;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.util.List;
import java.util.Optional;
import java.util.UUID;
import java.util.stream.Stream;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.EnumSource;
import org.junit.jupiter.params.provider.NullSource;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.params.provider.ValueSource;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import com.warehouse.commonassets.identificator.ProcessId;
import com.warehouse.commonassets.identificator.ShipmentId;
import com.warehouse.commonassets.identificator.TrackingNumber;
import com.warehouse.deliveryhandover.application.port.primary.DeliveryHandoverPortImpl;
import com.warehouse.deliveryhandover.application.port.primary.command.DeliveryHandoverRequest;
import com.warehouse.deliveryhandover.application.port.primary.result.DeliveryHandoverResponse;
import com.warehouse.deliveryhandover.application.port.secondary.HandoverTokenServicePort;
import com.warehouse.deliveryhandover.application.port.secondary.OperatorConfigurationServicePort;
import com.warehouse.deliveryhandover.application.port.secondary.ProcessHubServicePort;
import com.warehouse.deliveryhandover.application.port.secondary.ShipmentHandoverServicePort;
import com.warehouse.deliveryhandover.application.port.secondary.SupplierConfigurationServicePort;
import com.warehouse.deliveryhandover.application.service.HandoverCodeVerifier;
import com.warehouse.deliveryhandover.domain.exception.EmptyDeliveryHandoverException;
import com.warehouse.deliveryhandover.domain.enumeration.HandoverFailureReason;
import com.warehouse.deliveryhandover.domain.enumeration.HandoverTokenCheck;
import com.warehouse.deliveryhandover.domain.enumeration.HandoverType;
import com.warehouse.deliveryhandover.domain.validator.DeliveryScanValidator;
import com.warehouse.deliveryhandover.domain.vo.HandoverCode;
import com.warehouse.deliveryhandover.domain.vo.HandoverShipment;
import com.warehouse.deliveryhandover.domain.vo.HandoverResponse;
import com.warehouse.deliveryhandover.domain.vo.SupplierConfigRequirements;
import com.warehouse.deliveryhandover.domain.vo.ReceiverPolicy;

@ExtendWith(MockitoExtension.class)
class DeliveryHandoverPortImplTest {

    private static final ProcessId PROCESS_ID = new ProcessId(UUID.fromString("0b9a1f2e-6c4d-4a7e-8f11-3d2c1b0a9e87"));
    private static final TrackingNumber TRACKING_NUMBER = new TrackingNumber("TRK-001");
    private static final TrackingNumber OTHER_TRACKING_NUMBER = new TrackingNumber("TRK-002");
    private static final ShipmentId SHIPMENT_ID = new ShipmentId(100L);
    private static final ShipmentId OTHER_SHIPMENT_ID = new ShipmentId(200L);
    private static final HandoverCode CODE = new HandoverCode("123456");
    private static final String FALLBACK_MESSAGE =
            "Recipient signature is required because the handover code could not be verified";
    private static final String SIGNATURE = "<svg><path d=\"M0 0 L10 10\"/></svg>";

    @Mock
    private ShipmentHandoverServicePort shipmentHandoverServicePort;

    @Mock
    private SupplierConfigurationServicePort supplierConfigurationServicePort;

    @Mock
    private HandoverTokenServicePort handoverTokenServicePort;

    @Mock
    private OperatorConfigurationServicePort operatorConfigurationServicePort;

    @Mock
    private ProcessHubServicePort processHubServicePort;

    private DeliveryHandoverPortImpl deliveryHandoverPort;

    @BeforeEach
    void setUp() {
        deliveryHandoverPort = new DeliveryHandoverPortImpl(shipmentHandoverServicePort, supplierConfigurationServicePort,
                operatorConfigurationServicePort,
                new HandoverCodeVerifier(shipmentHandoverServicePort, handoverTokenServicePort),
                new DeliveryScanValidator(), processHubServicePort);
        givenSignatureRequired(false);
        lenient().when(operatorConfigurationServicePort.getReceiverPolicy(PROCESS_ID)).thenReturn(ReceiverPolicy.none());
    }

    @Test
    void shouldHandOverShipmentsWithRecipientSignature() {
        givenSignatureRequired(true);
        when(shipmentHandoverServicePort.handOver(eq(PROCESS_ID), eq(TRACKING_NUMBER), any()))
                .thenReturn(HandoverResponse.handedOver(TRACKING_NUMBER, new ShipmentId(100L)));

        final DeliveryHandoverResponse result = deliveryHandoverPort.handOver(
                new DeliveryHandoverRequest(PROCESS_ID, shipments(TRACKING_NUMBER), "Jan Kowalski", SIGNATURE, false, null, null));

        assertTrue(result.recipientSigned());
        assertTrue(result.results().getFirst().handedOver());
        assertEquals(new ShipmentId(100L), result.results().getFirst().shipmentId());
    }

    @Test
    void shouldRejectHandoverWithoutSignatureWhenConfigurationRequiresIt() {
        givenSignatureRequired(true);

        final DeliveryHandoverResponse result = deliveryHandoverPort.handOver(
                new DeliveryHandoverRequest(PROCESS_ID, shipments(TRACKING_NUMBER), null, null, false, null, null));

        assertFalse(result.results().getFirst().handedOver());
        assertEquals("Recipient signature is required", result.results().getFirst().errorMessage());
        verify(shipmentHandoverServicePort, never()).handOver(any(), any(), any());
    }

    @Test
    void shouldRejectHandoverWithoutSignatureAndCodeWhenProofOfDeliveryIsRequired() {
        givenProofOfDeliveryRequired();

        final DeliveryHandoverResponse result = deliveryHandoverPort.handOver(command(null, null, false, shipment(null)));

        assertEquals(List.of(HandoverResponse.failed(TRACKING_NUMBER, HandoverFailureReason.MISSING_PROOF_OF_DELIVERY)),
                result.results());
        verify(shipmentHandoverServicePort, never()).handOver(any(), any(), any());
    }

    @Test
    void shouldRejectUncheckedCodeAsProofOfDeliveryWhenOperatorDoesNotRequireCodes() {
        givenProofOfDeliveryRequired();

        final DeliveryHandoverResponse result = deliveryHandoverPort.handOver(command(null, null, false, shipment(CODE)));

        assertEquals(List.of(HandoverResponse.failed(TRACKING_NUMBER, HandoverFailureReason.MISSING_PROOF_OF_DELIVERY)),
                result.results());
        verifyNoInteractions(handoverTokenServicePort);
    }

    @Test
    void shouldAcceptSignatureAsProofOfDelivery() {
        givenProofOfDeliveryRequired();
        givenHandOver(TRACKING_NUMBER, SHIPMENT_ID);

        final DeliveryHandoverResponse result = deliveryHandoverPort.handOver(
                command("Jan Kowalski", SIGNATURE, false, shipment(null)));

        assertTrue(result.results().getFirst().handedOver());
    }

    @Test
    void shouldAcceptConfirmedCodeAsProofOfDelivery() {
        givenProofOfDeliveryRequired();
        givenTokenRequired();
        givenShipment(TRACKING_NUMBER, SHIPMENT_ID);
        givenRedeem(SHIPMENT_ID, HandoverTokenCheck.CONFIRMED, false);
        givenHandOver(TRACKING_NUMBER, SHIPMENT_ID);

        final DeliveryHandoverResponse result = deliveryHandoverPort.handOver(command(null, null, false, shipment(CODE)));

        assertTrue(result.results().getFirst().handedOver());
        assertFalse(result.recipientSigned());
    }

    @Test
    void shouldRequireRecipientNameWhenShipmentIsSigned() {
        givenSignatureRequired(false);

        final DeliveryHandoverResponse result = deliveryHandoverPort.handOver(
                new DeliveryHandoverRequest(PROCESS_ID, shipments(TRACKING_NUMBER), " ", SIGNATURE, false, null, null));

        assertFalse(result.results().getFirst().handedOver());
        assertEquals("Recipient name is required when the recipient signs", result.results().getFirst().errorMessage());
        verify(shipmentHandoverServicePort, never()).handOver(any(), any(), any());
    }

    @Test
    void shouldHandOverRepeatedShipmentOnceWithoutSignatureWhenNotRequired() {
        givenSignatureRequired(false);
        when(shipmentHandoverServicePort.handOver(eq(PROCESS_ID), eq(TRACKING_NUMBER), any()))
                .thenReturn(HandoverResponse.handedOver(TRACKING_NUMBER, new ShipmentId(100L)));

        final DeliveryHandoverResponse result = deliveryHandoverPort.handOver(
                new DeliveryHandoverRequest(PROCESS_ID, shipments(TRACKING_NUMBER, TRACKING_NUMBER), null, null, false, null, null));

        assertFalse(result.recipientSigned());
        assertEquals(1, result.results().size());
        assertTrue(result.results().getFirst().handedOver());
        verify(shipmentHandoverServicePort, times(1)).handOver(any(), any(), any());
    }

    @Test
    void shouldHandOverManuallyEnteredShipmentSignedOfflineWhenScanIsRequired() {
        givenScanRequired(false);
        givenHandOver(TRACKING_NUMBER, SHIPMENT_ID);

        final DeliveryHandoverResponse result = deliveryHandoverPort.handOver(command("Jan Kowalski", SIGNATURE, true,
                new HandoverShipment(TRACKING_NUMBER, null, HandoverType.MANUAL)));

        assertTrue(result.results().getFirst().handedOver());
    }

    @Test
    void shouldRejectWholeRequestWithManuallyEnteredShipmentWhenInvalidShipmentsAreNotSkipped() {
        givenScanRequired(false);
        final HandoverShipment manual = new HandoverShipment(TRACKING_NUMBER, null, HandoverType.MANUAL);
        final HandoverShipment scanned = new HandoverShipment(OTHER_TRACKING_NUMBER, null, HandoverType.SCANNED);

        final DeliveryHandoverResponse result = deliveryHandoverPort.handOver(command(null, null, false, scanned, manual));

        assertEquals(List.of(
                HandoverResponse.failed(OTHER_TRACKING_NUMBER, HandoverFailureReason.REQUEST_REJECTED),
                HandoverResponse.failed(TRACKING_NUMBER, HandoverFailureReason.SCAN_REQUIRED)), result.results());
        verify(shipmentHandoverServicePort, never()).handOver(any(), any(), any());
        verify(processHubServicePort).registerHandoverRejection(PROCESS_ID, scanned, HandoverFailureReason.REQUEST_REJECTED);
        verify(processHubServicePort).registerHandoverRejection(PROCESS_ID, manual, HandoverFailureReason.SCAN_REQUIRED);
    }

    @Test
    void shouldRejectOnlyManuallyEnteredShipmentWhenInvalidShipmentsAreSkipped() {
        givenScanRequired(true);
        when(shipmentHandoverServicePort.handOver(eq(PROCESS_ID), eq(OTHER_TRACKING_NUMBER), any()))
                .thenReturn(HandoverResponse.handedOver(OTHER_TRACKING_NUMBER, OTHER_SHIPMENT_ID));

        final DeliveryHandoverResponse result = deliveryHandoverPort.handOver(command(null, null, false,
                new HandoverShipment(TRACKING_NUMBER, null, HandoverType.MANUAL),
                new HandoverShipment(OTHER_TRACKING_NUMBER, null, HandoverType.SCANNED)));

        assertEquals(List.of(
                new HandoverResponse(TRACKING_NUMBER, null, false, "SCAN_REQUIRED",
                        "Shipment must be scanned at delivery"),
                HandoverResponse.handedOver(OTHER_TRACKING_NUMBER, OTHER_SHIPMENT_ID)), result.results());
        verify(shipmentHandoverServicePort, never()).handOver(any(), eq(TRACKING_NUMBER), any());
        verify(processHubServicePort).registerHandoverRejection(PROCESS_ID,
                new HandoverShipment(TRACKING_NUMBER, null, HandoverType.MANUAL), HandoverFailureReason.SCAN_REQUIRED);
        verifyNoMoreInteractions(processHubServicePort);
    }

    @Test
    void shouldNotRedeemCodeOfManuallyEnteredShipmentWhenScanIsRequired() {
        givenScanRequired(false);
        givenTokenRequired();

        final DeliveryHandoverResponse result = deliveryHandoverPort.handOver(command(null, null, false,
                new HandoverShipment(TRACKING_NUMBER, CODE, HandoverType.MANUAL)));

        assertFalse(result.results().getFirst().handedOver());
        verifyNoInteractions(handoverTokenServicePort);
    }

    @Test
    void shouldReportMissingScanBeforeMissingSignature() {
        when(supplierConfigurationServicePort.getSupplierConfigRequirements(PROCESS_ID))
                .thenReturn(new SupplierConfigRequirements(true, true, true, true));

        final DeliveryHandoverResponse result = deliveryHandoverPort.handOver(command(null, null, false,
                new HandoverShipment(TRACKING_NUMBER, null, HandoverType.MANUAL),
                new HandoverShipment(OTHER_TRACKING_NUMBER, null, HandoverType.SCANNED)));

        assertEquals(List.of(
                HandoverResponse.failed(TRACKING_NUMBER, HandoverFailureReason.SCAN_REQUIRED),
                HandoverResponse.failed(OTHER_TRACKING_NUMBER, HandoverFailureReason.MISSING_SIGNATURE)), result.results());
    }

    @Test
    void shouldHandOverShipmentFromTerminalThatSendsNoIdentificationMethodWhenScanIsRequired() {
        givenScanRequired(false);
        givenHandOver(TRACKING_NUMBER, SHIPMENT_ID);

        final DeliveryHandoverResponse result = deliveryHandoverPort.handOver(command(null, null, false,
                new HandoverShipment(TRACKING_NUMBER, null, HandoverType.UNKNOWN)));

        assertTrue(result.results().getFirst().handedOver());
    }

    @Test
    void shouldHandOverManuallyEnteredShipmentWhenScanIsNotRequired() {
        givenHandOver(TRACKING_NUMBER, SHIPMENT_ID);

        final DeliveryHandoverResponse result = deliveryHandoverPort.handOver(command(null, null, false,
                new HandoverShipment(TRACKING_NUMBER, null, HandoverType.MANUAL)));

        assertTrue(result.results().getFirst().handedOver());
    }

    @Test
    void shouldRejectHandoverWithoutShipments() {
        assertThrows(EmptyDeliveryHandoverException.class, () -> deliveryHandoverPort.handOver(
                new DeliveryHandoverRequest(PROCESS_ID, null, null, null, false, null, null)));
    }

    @Test
    void shouldRejectEmptyHandover() {
        assertThrows(EmptyDeliveryHandoverException.class, () -> deliveryHandoverPort.handOver(
                new DeliveryHandoverRequest(PROCESS_ID, List.of(), null, null, false, null, null)));
    }

    @Test
    void shouldNotCheckCodeWhenOperatorDoesNotRequireIt() {
        when(operatorConfigurationServicePort.getReceiverPolicy(PROCESS_ID)).thenReturn(ReceiverPolicy.none());
        when(shipmentHandoverServicePort.handOver(eq(PROCESS_ID), eq(TRACKING_NUMBER), any()))
                .thenReturn(HandoverResponse.handedOver(TRACKING_NUMBER, SHIPMENT_ID));

        final DeliveryHandoverResponse result = deliveryHandoverPort.handOver(command(null, null, false, shipment(CODE)));

        assertTrue(result.results().getFirst().handedOver());
        verifyNoInteractions(handoverTokenServicePort);
        verify(shipmentHandoverServicePort, never()).findShipmentId(any());
    }

    @Test
    void shouldReadOperatorSwitchOncePerRequest() {
        when(operatorConfigurationServicePort.getReceiverPolicy(PROCESS_ID)).thenReturn(ReceiverPolicy.none());
        when(shipmentHandoverServicePort.handOver(any(), any(), any()))
                .thenReturn(HandoverResponse.handedOver(TRACKING_NUMBER, SHIPMENT_ID));

        deliveryHandoverPort.handOver(command(null, null, false,
                shipment(TRACKING_NUMBER, CODE), shipment(OTHER_TRACKING_NUMBER, CODE)));

        verify(operatorConfigurationServicePort, times(1)).getReceiverPolicy(PROCESS_ID);
    }

    @Test
    void shouldHandOverWithConfirmedCodeWithoutSignature() {
        givenTokenRequired();
        givenShipment(TRACKING_NUMBER, SHIPMENT_ID);
        givenRedeem(SHIPMENT_ID, HandoverTokenCheck.CONFIRMED, false);
        givenHandOver(TRACKING_NUMBER, SHIPMENT_ID);

        final DeliveryHandoverResponse result = deliveryHandoverPort.handOver(command(null, null, false, shipment(CODE)));

        assertTrue(result.results().getFirst().handedOver());
        assertFalse(result.recipientSigned());
    }

    @Test
    void shouldStillRequireSignatureWhenCourierConfigurationDemandsIt() {
        givenTokenRequired();
        givenSignatureRequired(true);

        final DeliveryHandoverResponse result = deliveryHandoverPort.handOver(command(null, null, false, shipment(CODE)));

        assertFalse(result.results().getFirst().handedOver());
        assertEquals("Recipient signature is required", result.results().getFirst().errorMessage());
        verifyNoInteractions(handoverTokenServicePort);
        verify(shipmentHandoverServicePort, never()).handOver(any(), any(), any());
    }

    @ParameterizedTest
    @MethodSource("refusals")
    void shouldRefuseShipment(final HandoverTokenCheck check, final String message) {
        givenTokenRequired();
        givenShipment(TRACKING_NUMBER, SHIPMENT_ID);
        givenRedeem(SHIPMENT_ID, check, false);

        final DeliveryHandoverResponse result = deliveryHandoverPort.handOver(command("Jan Kowalski", SIGNATURE, false, shipment(CODE)));

        assertFalse(result.results().getFirst().handedOver());
        assertEquals(message, result.results().getFirst().errorMessage());
        verify(shipmentHandoverServicePort, never()).handOver(any(), any(), any());
    }

    @ParameterizedTest
    @EnumSource(value = HandoverTokenCheck.class, names = {"NOT_ISSUED", "UNAVAILABLE"})
    void shouldHandOverOnSignature(final HandoverTokenCheck check) {
        givenTokenRequired();
        givenShipment(TRACKING_NUMBER, SHIPMENT_ID);
        givenRedeem(SHIPMENT_ID, check, false);
        givenHandOver(TRACKING_NUMBER, SHIPMENT_ID);

        final DeliveryHandoverResponse result = deliveryHandoverPort.handOver(command("Jan Kowalski", SIGNATURE, false, shipment(CODE)));

        assertTrue(result.results().getFirst().handedOver());
        assertTrue(result.recipientSigned());
    }

    @ParameterizedTest
    @EnumSource(value = HandoverTokenCheck.class, names = {"NOT_ISSUED", "UNAVAILABLE"})
    void shouldRefuseFallbackWithoutSignature(final HandoverTokenCheck check) {
        givenTokenRequired();
        givenShipment(TRACKING_NUMBER, SHIPMENT_ID);
        givenRedeem(SHIPMENT_ID, check, false);

        final DeliveryHandoverResponse result = deliveryHandoverPort.handOver(command(null, null, false, shipment(CODE)));

        assertFalse(result.results().getFirst().handedOver());
        assertEquals(FALLBACK_MESSAGE, result.results().getFirst().errorMessage());
        verify(shipmentHandoverServicePort, never()).handOver(any(), any(), any());
    }

    @Test
    void shouldRefuseSignatureWithoutRecipientNameBeforeCheckingCode() {
        givenTokenRequired();

        final DeliveryHandoverResponse result = deliveryHandoverPort.handOver(command(" ", SIGNATURE, false, shipment(CODE)));

        assertFalse(result.results().getFirst().handedOver());
        assertEquals("Recipient name is required when the recipient signs", result.results().getFirst().errorMessage());
        verifyNoInteractions(handoverTokenServicePort);
    }

    @ParameterizedTest
    @EnumSource(value = HandoverTokenCheck.class, mode = EnumSource.Mode.EXCLUDE, names = {"NOT_REQUIRED", "CONFIRMED"})
    void shouldAcceptOfflineHandoverOnSignature(final HandoverTokenCheck check) {
        givenTokenRequired();
        givenShipment(TRACKING_NUMBER, SHIPMENT_ID);
        givenRedeem(SHIPMENT_ID, check, true);
        givenHandOver(TRACKING_NUMBER, SHIPMENT_ID);

        final DeliveryHandoverResponse result = deliveryHandoverPort.handOver(command("Jan Kowalski", SIGNATURE, true, shipment(null)));

        assertTrue(result.results().getFirst().handedOver());
    }

    @ParameterizedTest
    @EnumSource(value = HandoverTokenCheck.class, mode = EnumSource.Mode.EXCLUDE, names = {"NOT_REQUIRED", "CONFIRMED"})
    void shouldRefuseOfflineHandoverWithoutSignature(final HandoverTokenCheck check) {
        givenTokenRequired();
        givenShipment(TRACKING_NUMBER, SHIPMENT_ID);
        givenRedeem(SHIPMENT_ID, check, true);

        final DeliveryHandoverResponse result = deliveryHandoverPort.handOver(command(null, null, true, shipment(CODE)));

        assertFalse(result.results().getFirst().handedOver());
        assertEquals(FALLBACK_MESSAGE, result.results().getFirst().errorMessage());
        verify(shipmentHandoverServicePort, never()).handOver(any(), any(), any());
    }

    @Test
    void shouldRefuseOnlyShipmentWithWrongCode() {
        givenTokenRequired();
        givenShipment(TRACKING_NUMBER, SHIPMENT_ID);
        givenShipment(OTHER_TRACKING_NUMBER, OTHER_SHIPMENT_ID);
        givenRedeem(SHIPMENT_ID, HandoverTokenCheck.CONFIRMED, false);
        givenRedeem(OTHER_SHIPMENT_ID, HandoverTokenCheck.INVALID, false);
        givenHandOver(TRACKING_NUMBER, SHIPMENT_ID);

        final DeliveryHandoverResponse result = deliveryHandoverPort.handOver(command(null, null, false,
                shipment(TRACKING_NUMBER, CODE), shipment(OTHER_TRACKING_NUMBER, CODE)));

        assertTrue(result.results().get(0).handedOver());
        assertFalse(result.results().get(1).handedOver());
        assertEquals("Handover code is invalid", result.results().get(1).errorMessage());
    }

    @Test
    void shouldFailUnknownShipmentWithoutRedeeming() {
        givenTokenRequired();
        when(shipmentHandoverServicePort.findShipmentId(TRACKING_NUMBER)).thenReturn(Optional.empty());

        final DeliveryHandoverResponse result = deliveryHandoverPort.handOver(command(null, null, false, shipment(CODE)));

        assertFalse(result.results().getFirst().handedOver());
        assertEquals("Shipment not found", result.results().getFirst().errorMessage());
        verifyNoInteractions(handoverTokenServicePort);
    }

    @ParameterizedTest
    @ValueSource(booleans = {false, true})
    void shouldFailWhenShipmentLookupFailsAndContinueWithOthers(final boolean registeredOffline) {
        givenTokenRequired();
        when(shipmentHandoverServicePort.findShipmentId(TRACKING_NUMBER)).thenThrow(new IllegalStateException("boom"));
        givenShipment(OTHER_TRACKING_NUMBER, OTHER_SHIPMENT_ID);
        givenRedeem(OTHER_SHIPMENT_ID, HandoverTokenCheck.CONFIRMED, registeredOffline);
        givenHandOver(OTHER_TRACKING_NUMBER, OTHER_SHIPMENT_ID);

        final DeliveryHandoverResponse result = deliveryHandoverPort.handOver(command("Jan Kowalski", SIGNATURE,
                registeredOffline, shipment(TRACKING_NUMBER, CODE), shipment(OTHER_TRACKING_NUMBER, CODE)));

        assertFalse(result.results().get(0).handedOver());
        assertEquals("Handover code could not be checked, try again", result.results().get(0).errorMessage());
        assertTrue(result.results().get(1).handedOver());
        verify(handoverTokenServicePort, times(1)).redeem(any(), any(), any(), eq(registeredOffline));
        verify(shipmentHandoverServicePort, never()).handOver(any(), eq(TRACKING_NUMBER), any());
    }

    @Test
    void shouldRefuseShipmentWhenRedeemFailsOnlineAndContinueWithOthers() {
        givenTokenRequired();
        givenShipment(TRACKING_NUMBER, SHIPMENT_ID);
        givenShipment(OTHER_TRACKING_NUMBER, OTHER_SHIPMENT_ID);
        when(handoverTokenServicePort.redeem(PROCESS_ID, SHIPMENT_ID, CODE, false))
                .thenThrow(new IllegalStateException("boom"));
        givenRedeem(OTHER_SHIPMENT_ID, HandoverTokenCheck.CONFIRMED, false);
        givenHandOver(OTHER_TRACKING_NUMBER, OTHER_SHIPMENT_ID);

        final DeliveryHandoverResponse result = deliveryHandoverPort.handOver(command(null, null, false,
                shipment(TRACKING_NUMBER, CODE), shipment(OTHER_TRACKING_NUMBER, CODE)));

        assertFalse(result.results().get(0).handedOver());
        assertEquals("Handover code could not be checked, try again", result.results().get(0).errorMessage());
        assertTrue(result.results().get(1).handedOver());
        verify(shipmentHandoverServicePort, never()).handOver(any(), eq(TRACKING_NUMBER), any());
    }

    @Test
    void shouldAcceptOfflineShipmentOnSignatureWhenRedeemFails() {
        givenTokenRequired();
        givenShipment(TRACKING_NUMBER, SHIPMENT_ID);
        when(handoverTokenServicePort.redeem(PROCESS_ID, SHIPMENT_ID, CODE, true))
                .thenThrow(new IllegalStateException("boom"));
        givenHandOver(TRACKING_NUMBER, SHIPMENT_ID);

        final DeliveryHandoverResponse result = deliveryHandoverPort.handOver(
                command("Jan Kowalski", SIGNATURE, true, shipment(CODE)));

        assertTrue(result.results().getFirst().handedOver());
    }

    @Test
    void shouldRefuseOfflineShipmentWithoutSignatureWhenRedeemFails() {
        givenTokenRequired();
        givenShipment(TRACKING_NUMBER, SHIPMENT_ID);
        when(handoverTokenServicePort.redeem(PROCESS_ID, SHIPMENT_ID, CODE, true))
                .thenThrow(new IllegalStateException("boom"));

        final DeliveryHandoverResponse result = deliveryHandoverPort.handOver(command(null, null, true, shipment(CODE)));

        assertFalse(result.results().getFirst().handedOver());
        assertEquals(FALLBACK_MESSAGE, result.results().getFirst().errorMessage());
        verify(shipmentHandoverServicePort, never()).handOver(any(), any(), any());
    }

    @Test
    void shouldNotExposeCodeInToString() {
        assertFalse(CODE.toString().contains("123456"));
        assertFalse(shipment(CODE).toString().contains("123456"));
    }

    static Stream<Arguments> refusals() {
        return Stream.of(
                Arguments.of(HandoverTokenCheck.CODE_REQUIRED, "Handover code is required"),
                Arguments.of(HandoverTokenCheck.INVALID, "Handover code is invalid"),
                Arguments.of(HandoverTokenCheck.EXPIRED, "Handover code has expired"),
                Arguments.of(HandoverTokenCheck.LOCKED, "Handover code is locked after too many attempts"),
                Arguments.of(HandoverTokenCheck.REFUSED, "Handover code could not be checked, try again"));
    }

    @ParameterizedTest
    @EnumSource(value = HandoverPlace.class, names = {"NEIGHBOUR", "SAFE_PLACE"})
    void shouldRejectHandoverToPlaceNotAllowedByOperator(final HandoverPlace handoverPlace) {
        givenReceiverPolicy(new ReceiverPolicy(false, false, false));

        final DeliveryHandoverResponse result = deliveryHandoverPort.handOver(
                placeCommand(handoverPlace, "Anna Nowak", SIGNATURE, "za furtką"));

        final HandoverResponse response = result.results().getFirst();
        assertFalse(response.handedOver());
        assertEquals(handoverPlace == HandoverPlace.NEIGHBOUR ? "NEIGHBOUR_DELIVERY_NOT_ALLOWED"
                : "SAFE_PLACE_DELIVERY_NOT_ALLOWED", response.errorCode());
        verify(shipmentHandoverServicePort, never()).handOver(any(), any(), any());
    }

    @Test
    void shouldHandOverToNeighbourWhenOperatorAllowsIt() {
        givenReceiverPolicy(new ReceiverPolicy(false, true, false));
        givenHandOver(TRACKING_NUMBER, SHIPMENT_ID);

        final DeliveryHandoverResponse result = deliveryHandoverPort.handOver(
                placeCommand(HandoverPlace.NEIGHBOUR, "Anna Nowak", SIGNATURE, "nr 5"));

        assertTrue(result.results().getFirst().handedOver());
        verify(shipmentHandoverServicePort).handOver(PROCESS_ID, TRACKING_NUMBER,
                new RecipientConfirmation("Anna Nowak", SIGNATURE, HandoverPlace.NEIGHBOUR, "nr 5"));
    }

    @Test
    void shouldRequireNeighbourSignatureEvenWhenSupplierDoesNotRequireIt() {
        givenReceiverPolicy(new ReceiverPolicy(false, true, false));

        final DeliveryHandoverResponse result = deliveryHandoverPort.handOver(
                placeCommand(HandoverPlace.NEIGHBOUR, "Anna Nowak", null));

        assertEquals("MISSING_NEIGHBOUR_SIGNATURE", result.results().getFirst().errorCode());
        verify(shipmentHandoverServicePort, never()).handOver(any(), any(), any());
    }

    @Test
    void shouldLeaveShipmentInSafePlaceWithoutSignatureOrCode() {
        givenSignatureRequired(true);
        givenReceiverPolicy(new ReceiverPolicy(true, false, true));
        givenHandOver(TRACKING_NUMBER, SHIPMENT_ID);

        final DeliveryHandoverResponse result = deliveryHandoverPort.handOver(
                placeCommand(HandoverPlace.SAFE_PLACE, null, null, "za furtką"));

        assertTrue(result.results().getFirst().handedOver());
        verifyNoInteractions(handoverTokenServicePort);
    }

    @ParameterizedTest
    @NullSource
    @ValueSource(strings = {"", "   "})
    void shouldRequireSafePlaceDescription(final String handoverNote) {
        givenReceiverPolicy(new ReceiverPolicy(false, false, true));

        final DeliveryHandoverResponse result = deliveryHandoverPort.handOver(
                placeCommand(HandoverPlace.SAFE_PLACE, null, null, handoverNote));

        assertEquals("MISSING_SAFE_PLACE_DESCRIPTION", result.results().getFirst().errorCode());
        verify(shipmentHandoverServicePort, never()).handOver(any(), any(), any());
    }

    @Test
    void shouldNotAskNeighbourForHandoverCode() {
        givenReceiverPolicy(new ReceiverPolicy(true, true, false));
        givenHandOver(TRACKING_NUMBER, SHIPMENT_ID);

        final DeliveryHandoverResponse result = deliveryHandoverPort.handOver(
                placeCommand(HandoverPlace.NEIGHBOUR, "Anna Nowak", SIGNATURE));

        assertTrue(result.results().getFirst().handedOver());
        verifyNoInteractions(handoverTokenServicePort);
    }

    @ParameterizedTest
    @MethodSource("receiverPolicies")
    void shouldHandOverToRecipientWhateverPlaceSettings(final ReceiverPolicy receiverPolicy) {
        givenReceiverPolicy(receiverPolicy);
        givenHandOver(TRACKING_NUMBER, SHIPMENT_ID);

        final DeliveryHandoverResponse result = deliveryHandoverPort.handOver(
                placeCommand(null, "Jan Kowalski", SIGNATURE));

        assertTrue(result.results().getFirst().handedOver());
        verify(shipmentHandoverServicePort).handOver(PROCESS_ID, TRACKING_NUMBER,
                new RecipientConfirmation("Jan Kowalski", SIGNATURE, HandoverPlace.RECIPIENT, null));
    }

    private static Stream<ReceiverPolicy> receiverPolicies() {
        return Stream.of(new ReceiverPolicy(false, false, false), new ReceiverPolicy(false, true, false),
                new ReceiverPolicy(false, false, true), new ReceiverPolicy(false, true, true));
    }

    private void givenReceiverPolicy(final ReceiverPolicy receiverPolicy) {
        when(operatorConfigurationServicePort.getReceiverPolicy(PROCESS_ID)).thenReturn(receiverPolicy);
    }

    private DeliveryHandoverRequest placeCommand(final HandoverPlace handoverPlace, final String recipientName,
                                                 final String signature) {
        return placeCommand(handoverPlace, recipientName, signature, null);
    }

    private DeliveryHandoverRequest placeCommand(final HandoverPlace handoverPlace, final String recipientName,
                                                 final String signature, final String handoverNote) {
        return new DeliveryHandoverRequest(PROCESS_ID, shipments(TRACKING_NUMBER), recipientName, signature, false,
                handoverPlace, handoverNote);
    }

    private void givenScanRequired(final boolean skipInvalidShipments) {
        when(supplierConfigurationServicePort.getSupplierConfigRequirements(PROCESS_ID))
                .thenReturn(new SupplierConfigRequirements(false, true, skipInvalidShipments, false));
    }

    private void givenSignatureRequired(final boolean signatureRequired) {
        lenient().when(supplierConfigurationServicePort.getSupplierConfigRequirements(PROCESS_ID))
                .thenReturn(new SupplierConfigRequirements(signatureRequired, false, false, false));
    }

    private void givenProofOfDeliveryRequired() {
        when(supplierConfigurationServicePort.getSupplierConfigRequirements(PROCESS_ID))
                .thenReturn(new SupplierConfigRequirements(false, false, false, true));
    }

    private void givenTokenRequired() {
        when(operatorConfigurationServicePort.getReceiverPolicy(PROCESS_ID)).thenReturn(new ReceiverPolicy(true, false, false));
    }

    private void givenShipment(final TrackingNumber trackingNumber, final ShipmentId shipmentId) {
        when(shipmentHandoverServicePort.findShipmentId(trackingNumber)).thenReturn(Optional.of(shipmentId));
    }

    private void givenRedeem(final ShipmentId shipmentId, final HandoverTokenCheck check, final boolean registeredOffline) {
        when(handoverTokenServicePort.redeem(eq(PROCESS_ID), eq(shipmentId), any(), eq(registeredOffline))).thenReturn(check);
    }

    private void givenHandOver(final TrackingNumber trackingNumber, final ShipmentId shipmentId) {
        when(shipmentHandoverServicePort.handOver(eq(PROCESS_ID), eq(trackingNumber), any()))
                .thenReturn(HandoverResponse.handedOver(trackingNumber, shipmentId));
    }

    private HandoverShipment shipment(final HandoverCode code) {
        return new HandoverShipment(TRACKING_NUMBER, code, HandoverType.SCANNED);
    }

    private HandoverShipment shipment(final TrackingNumber trackingNumber, final HandoverCode code) {
        return new HandoverShipment(trackingNumber, code, HandoverType.SCANNED);
    }

    private List<HandoverShipment> shipments(final TrackingNumber... trackingNumbers) {
        return Stream.of(trackingNumbers)
                .map(trackingNumber -> new HandoverShipment(trackingNumber, null, HandoverType.SCANNED))
                .toList();
    }

    private DeliveryHandoverRequest command(final String recipientName,
                                            final String signature,
                                            final boolean registeredOffline,
                                            final HandoverShipment... shipments) {
        return new DeliveryHandoverRequest(PROCESS_ID, List.of(shipments), recipientName, signature, registeredOffline,
                null, null);
    }
}
