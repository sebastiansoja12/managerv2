package com.warehouse.deliveryreturn;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.lenient;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.util.List;
import java.util.UUID;

import com.warehouse.deliveryreturn.domain.vo.ReturnToken;

import com.warehouse.deliveryreturn.domain.vo.ReturnShipmentIdentity;
import java.util.Optional;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.api.function.Executable;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import com.warehouse.commonassets.enumeration.DeliveryStatus;
import com.warehouse.commonassets.enumeration.ProcessType;
import com.warehouse.commonassets.enumeration.ShipmentStatus;
import com.warehouse.commonassets.exception.ProcessFailureDetails;
import com.warehouse.commonassets.identificator.ProcessId;
import com.warehouse.commonassets.identificator.DepartmentCode;
import com.warehouse.commonassets.identificator.ShipmentId;
import com.warehouse.commonassets.identificator.TrackingNumber;
import com.warehouse.commonassets.identificator.SupplierCode;
import com.warehouse.deliveryreturn.domain.exception.DeliveryRequestException;
import com.warehouse.deliveryreturn.domain.exception.DeliveryReturnDetailsException;
import com.warehouse.deliveryreturn.domain.exception.ShipmentNotIdentifiedException;
import com.warehouse.deliveryreturn.application.port.secondary.ShipmentIdentificationServicePort;
import com.warehouse.deliveryreturn.domain.exception.WrongDeliveryStatusException;
import com.warehouse.deliveryreturn.domain.exception.WrongProcessTypeException;
import com.warehouse.deliveryreturn.application.port.primary.DeliveryReturnPortImpl;
import com.warehouse.deliveryreturn.domain.vo.DeliveryReturnRequest;
import com.warehouse.deliveryreturn.domain.vo.DeliveryReturnResponse;
import com.warehouse.deliveryreturn.domain.model.DeliveryReturnFactory;
import com.warehouse.deliveryreturn.domain.vo.ReturnCourier;
import com.warehouse.deliveryreturn.domain.vo.ReturnItemDetails;
import com.warehouse.deliveryreturn.domain.vo.DeliveryReturnResponseDetails;
import com.warehouse.deliveryreturn.application.port.secondary.*;
import com.warehouse.deliveryreturn.domain.vo.ReturnTokenValidationResult;
import com.warehouse.deliveryreturn.domain.vo.IdentifiedShipment;
import com.warehouse.deliveryreturn.domain.vo.ShipmentReturnResult;
import com.warehouse.terminal.DeviceInformation;

@ExtendWith(MockitoExtension.class)
public class DeliveryReturnPortImplTest {

	private static final ShipmentId RETURN_SHIPMENT_ID = new ShipmentId(77L);

	@Mock
	private ReturnShipmentServicePort returnShipmentServicePort;

	@Mock
	private ReturnTokenServicePort returnTokenServicePort;

	@Mock
	private ShipmentIdentificationServicePort shipmentIdentificationServicePort;

	@Mock
	private SupplierConfigurationServicePort supplierConfigurationServicePort;

	private DeliveryReturnPortImpl returnPort;

	private final DeviceInformation deviceInformation = DeviceInformation.builder()
			.departmentCode(new DepartmentCode("KT1")).username("s-soja").build();

	@BeforeEach
	void setup() {
		returnPort = new DeliveryReturnPortImpl(new DeliveryReturnFactory(), shipmentIdentificationServicePort,
				supplierConfigurationServicePort, returnTokenServicePort, returnShipmentServicePort);
		lenient().when(shipmentIdentificationServicePort.identify(new TrackingNumber("TN-1")))
				.thenReturn(Optional.of(new IdentifiedShipment(RETURN_SHIPMENT_ID, ShipmentStatus.PLANNED, new ShipmentId(1L))));
	}

	@Test
	void shouldThrowWhenTrackingNumberIsUnknown() {
		final List<ReturnItemDetails> items = buildReturnDetails(2L, DeliveryStatus.RETURN, "KT1",
				"abc", "12345");
		final DeliveryReturnRequest request = buildDeliveryReturnRequest(ProcessType.RETURN,
				deviceInformation, items);
		when(shipmentIdentificationServicePort.identify(new TrackingNumber("TN-2"))).thenReturn(Optional.empty());
		final Executable executable = () -> returnPort.deliverReturn(request);
		final ShipmentNotIdentifiedException exception = assertThrows(ShipmentNotIdentifiedException.class, executable);
		assertEquals("Shipment with tracking number TN-2 not found", exception.getMessage());
		verify(returnTokenServicePort, never()).validate(any());
	}

	@Test
	void shouldNotRedeemTokenWhenReturnShipmentAlreadyCollected() {
		final List<ReturnItemDetails> items = buildReturnDetails(3L, DeliveryStatus.RETURN, "KT1",
				"abc", "123456");
		final DeliveryReturnRequest request = buildDeliveryReturnRequest(ProcessType.RETURN,
				deviceInformation, items);
		when(shipmentIdentificationServicePort.identify(new TrackingNumber("TN-3")))
				.thenReturn(Optional.of(new IdentifiedShipment(RETURN_SHIPMENT_ID, ShipmentStatus.COLLECTED,
						new ShipmentId(3L))));

		assertThrows(ShipmentNotIdentifiedException.class, () -> returnPort.deliverReturn(request));

		verify(returnTokenServicePort, never()).validate(any());
	}

	@Test
	void shouldThrowEmptyDeliveryReturnRequestException() {
		final String message = "Delivery return request cannot be null";
		final Executable executable = () -> returnPort.deliverReturn(null);
		final DeliveryRequestException exception = assertThrows(DeliveryRequestException.class, executable);
		assertEquals(message, exception.getMessage());
	}

	@Test
	void shouldThrowEmptyDeliveryReturnDetailsException() {
		final String message = "Delivery return details cannot be null";

		final DeliveryReturnRequest request = buildDeliveryReturnRequest(ProcessType.RETURN,
				deviceInformation, null);
		final Executable executable = () -> returnPort.deliverReturn(request);
		final DeliveryReturnDetailsException exception = assertThrows(DeliveryReturnDetailsException.class, executable);
		assertEquals(message, exception.getMessage());
	}

	@Test
	void shouldThrowProcessTypeException() {
		final String message = "Wrong process type";
		final List<ReturnItemDetails> items = buildReturnDetails(1L, DeliveryStatus.DELIVERY, "KT1",
				"abc", "token");
		final DeliveryReturnRequest request = buildDeliveryReturnRequest(ProcessType.REJECT,
				deviceInformation, items);
		final Executable executable = () -> returnPort.deliverReturn(request);
		final WrongProcessTypeException exception = assertThrows(WrongProcessTypeException.class, executable);
		assertEquals(message, exception.getMessage());
	}

	@Test
	void shouldStopProcessWithProcessFailureWhenDeliveryStatusIsWrong() {
		final ProcessId processId = new ProcessId(UUID.fromString("4f6e2a8c-1b3d-4c5e-9f70-0a1b2c3d4e5f"));
		final List<ReturnItemDetails> items = buildReturnDetails(1L, DeliveryStatus.SENDER, "KT1",
				"abc", "token");
		final DeliveryReturnRequest request = new DeliveryReturnRequest(processId, ProcessType.RETURN,
				deviceInformation, items);
		final Executable executable = () -> returnPort.deliverReturn(request);
		final WrongDeliveryStatusException exception = assertThrows(WrongDeliveryStatusException.class, executable);
		final ProcessFailureDetails failureDetails = exception.getProcessFailureDetails();
		assertEquals(processId, failureDetails.getProcessId());
		assertEquals("LOGISTICS_ORCHESTRATOR", failureDetails.getSourceService());
		assertEquals("DELIVERY_OPERATION", failureDetails.getTargetService());
		assertEquals("Wrong delivery status SENDER for shipment TN-1", failureDetails.getExceptionMessage());
		verify(shipmentIdentificationServicePort, never()).identify(any());
	}

	@Test
	void shouldStopProcessAndReturnErrorWhenReturnTokenIsWrong() {
		final List<ReturnItemDetails> items = buildReturnDetails(1L, DeliveryStatus.RETURN, "KT1",
				"abc", "wrong-token");
		final DeliveryReturnRequest request = buildDeliveryReturnRequest(ProcessType.RETURN,
				deviceInformation, items);
		when(returnTokenServicePort.validate(any()))
				.thenReturn(ReturnTokenValidationResult.invalid(new ShipmentId(1L)));

		final DeliveryReturnResponse response = returnPort.deliverReturn(request);

		assertEquals(1, response.deliveryReturnResponseDetails().size());
		assertEquals("Wrong return token", response.deliveryReturnResponseDetails().getFirst().returnResult().errorMessage());
		assertFalse(response.deliveryReturnResponseDetails().getFirst().returnResult().returned());
		verify(returnShipmentServicePort, never()).returnShipment(any(), any());
	}

	@Test
	void shouldUpdateShipmentWhenReturnTokenIsValid() {
		final List<ReturnItemDetails> items = buildReturnDetails(1L, DeliveryStatus.RETURN, "KT1",
				"abc", "12345");
		final DeliveryReturnRequest request = buildDeliveryReturnRequest(ProcessType.RETURN,
				deviceInformation, items);
		when(returnTokenServicePort.validate(any()))
				.thenReturn(ReturnTokenValidationResult.valid(new ShipmentId(1L)));
		when(returnShipmentServicePort.returnShipment(any(), any()))
				.thenReturn(ShipmentReturnResult.returned(new ShipmentId(77L), new TrackingNumber("FTM-RET-77")));

		final DeliveryReturnResponse response = returnPort.deliverReturn(request);

		assertTrue(response.deliveryReturnResponseDetails().getFirst().returnResult().returned());
		assertEquals("12345", response.deliveryReturnResponseDetails().getFirst().details().returnToken().value());
		assertEquals(new ShipmentId(77L), response.deliveryReturnResponseDetails().getFirst().returnResult().newShipmentId());
		assertEquals(new TrackingNumber("FTM-RET-77"), response.deliveryReturnResponseDetails().getFirst().returnResult().newTrackingNumber());
		assertEquals(new TrackingNumber("TN-1"), response.deliveryReturnResponseDetails().getFirst().details().trackingNumber());
		verify(returnShipmentServicePort).returnShipment(any(),
				org.mockito.ArgumentMatchers.eq(new ReturnShipmentIdentity(new ShipmentId(1L), RETURN_SHIPMENT_ID)));
	}

	@Test
	void shouldValidateReturnTokenOnReturnShipmentAndReturnOriginalShipment() {
		final List<ReturnItemDetails> items = buildReturnDetails(1L, DeliveryStatus.RETURN, "KT1",
				"abc", "12345");
		final DeliveryReturnRequest request = buildDeliveryReturnRequest(ProcessType.RETURN,
				deviceInformation, items);
		when(returnTokenServicePort.validate(any()))
				.thenReturn(ReturnTokenValidationResult.valid(RETURN_SHIPMENT_ID));
		when(returnShipmentServicePort.returnShipment(any(), any()))
				.thenReturn(ShipmentReturnResult.returned(RETURN_SHIPMENT_ID, new TrackingNumber("TN-1")));

		returnPort.deliverReturn(request);

		verify(returnTokenServicePort).validate(org.mockito.ArgumentMatchers.argThat(validation ->
				RETURN_SHIPMENT_ID.equals(validation.shipmentId())
						&& new ReturnToken("12345").equals(validation.returnToken())));
		verify(returnShipmentServicePort).returnShipment(any(),
				org.mockito.ArgumentMatchers.eq(new ReturnShipmentIdentity(new ShipmentId(1L), RETURN_SHIPMENT_ID)));
	}

	@Test
	void shouldProcessRedeemedItemsWhenAnotherTokenIsRejected() {
		final ReturnItemDetails validDetail = buildReturnDetails(1L, DeliveryStatus.RETURN, "KT1", "abc", "111111")
				.getFirst();
		final ReturnItemDetails rejectedDetail = buildReturnDetails(2L, DeliveryStatus.RETURN, "KT1", "abc",
				"222222").getFirst();
		final DeliveryReturnRequest request = buildDeliveryReturnRequest(ProcessType.RETURN,
				deviceInformation, List.of(validDetail, rejectedDetail));
		when(shipmentIdentificationServicePort.identify(new TrackingNumber("TN-2")))
				.thenReturn(Optional.of(new IdentifiedShipment(new ShipmentId(88L), ShipmentStatus.PLANNED, new ShipmentId(2L))));
		when(returnTokenServicePort.validate(any())).thenAnswer(invocation -> {
			final com.warehouse.deliveryreturn.domain.vo.ReturnTokenValidationRequest validation = invocation.getArgument(0);
			return new ReturnToken("111111").equals(validation.returnToken())
					? ReturnTokenValidationResult.valid(RETURN_SHIPMENT_ID)
					: ReturnTokenValidationResult.invalid(new ShipmentId(88L));
		});
		when(returnShipmentServicePort.returnShipment(any(), any()))
				.thenReturn(ShipmentReturnResult.returned(new ShipmentId(99L), new TrackingNumber("FTM-RET-99")));

		final DeliveryReturnResponse response = returnPort.deliverReturn(request);

		verify(returnShipmentServicePort).returnShipment(any(),
				org.mockito.ArgumentMatchers.eq(new ReturnShipmentIdentity(new ShipmentId(1L), RETURN_SHIPMENT_ID)));
		verify(returnShipmentServicePort, org.mockito.Mockito.times(1)).returnShipment(any(), any());
		assertEquals(2, response.deliveryReturnResponseDetails().size());
		final DeliveryReturnResponseDetails okDetail = response.deliveryReturnResponseDetails().stream()
				.filter(detail -> new TrackingNumber("TN-1").equals(detail.details().trackingNumber()))
				.findFirst().orElseThrow();
		final DeliveryReturnResponseDetails failedDetail = response.deliveryReturnResponseDetails().stream()
				.filter(detail -> new TrackingNumber("TN-2").equals(detail.details().trackingNumber()))
				.findFirst().orElseThrow();
		assertTrue(okDetail.returnResult().returned());
		assertFalse(failedDetail.returnResult().returned());
		assertEquals("Wrong return token", failedDetail.returnResult().errorMessage());
	}

	@Test
	void shouldReportShipmentThatCouldNotBeReturned() {
		final List<ReturnItemDetails> items = buildReturnDetails(1L, DeliveryStatus.RETURN, "KT1",
				"abc", "12345");
		final DeliveryReturnRequest request = buildDeliveryReturnRequest(ProcessType.RETURN,
				deviceInformation, items);
		when(returnTokenServicePort.validate(any()))
				.thenReturn(ReturnTokenValidationResult.valid(new ShipmentId(1L)));
		when(returnShipmentServicePort.returnShipment(any(), any()))
				.thenReturn(ShipmentReturnResult.failed("Cannot return shipment in current status"));

		final DeliveryReturnResponse response = returnPort.deliverReturn(request);

		assertFalse(response.deliveryReturnResponseDetails().getFirst().returnResult().returned());
		assertEquals("Cannot return shipment in current status",
				response.deliveryReturnResponseDetails().getFirst().returnResult().errorMessage());
		assertEquals(null, response.deliveryReturnResponseDetails().getFirst().returnResult().newShipmentId());
	}

	@Test
	void shouldTakeDepartmentAndSupplierFromDeviceWhenCourierCopiesThemFromDevice() {
		final DeliveryReturnRequest request = buildDeliveryReturnRequest(ProcessType.RETURN,
				deviceInformation, buildReturnDetails(1L, DeliveryStatus.RETURN, "KT2", "other-courier", "123456"));
		when(supplierConfigurationServicePort.isDepartmentCodeCopiedFromDevice(any())).thenReturn(true);
		when(returnTokenServicePort.validate(any())).thenReturn(ReturnTokenValidationResult.valid(new ShipmentId(1L)));
		when(returnShipmentServicePort.returnShipment(any(), any()))
				.thenReturn(ShipmentReturnResult.returned(new ShipmentId(2L), new TrackingNumber("TN-NEW")));

		final DeliveryReturnResponse response = returnPort.deliverReturn(request);

		assertEquals(new DepartmentCode("KT1"), response.deliveryReturnResponseDetails().getFirst().details().courier().departmentCode());
		assertEquals(new SupplierCode("s-soja"), response.deliveryReturnResponseDetails().getFirst().details().courier().supplierCode());
	}

	@Test
	void shouldKeepDepartmentAndSupplierFromRequestWhenCourierDoesNotCopyThemFromDevice() {
		final DeliveryReturnRequest request = buildDeliveryReturnRequest(ProcessType.RETURN,
				deviceInformation, buildReturnDetails(1L, DeliveryStatus.RETURN, "KT2", "other-courier", "123456"));
		when(supplierConfigurationServicePort.isDepartmentCodeCopiedFromDevice(any())).thenReturn(false);
		when(returnTokenServicePort.validate(any())).thenReturn(ReturnTokenValidationResult.valid(new ShipmentId(1L)));
		when(returnShipmentServicePort.returnShipment(any(), any()))
				.thenReturn(ShipmentReturnResult.returned(new ShipmentId(2L), new TrackingNumber("TN-NEW")));

		final DeliveryReturnResponse response = returnPort.deliverReturn(request);

		assertEquals(new DepartmentCode("KT2"), response.deliveryReturnResponseDetails().getFirst().details().courier().departmentCode());
		assertEquals(new SupplierCode("other-courier"),
				response.deliveryReturnResponseDetails().getFirst().details().courier().supplierCode());
	}

	@Test
	void shouldNotReturnAnyShipmentWhenTokenValidationBreaks() {
		final DeliveryReturnRequest request = buildDeliveryReturnRequest(ProcessType.RETURN,
				deviceInformation, List.of(
						buildReturnDetails(1L, DeliveryStatus.RETURN, "KT1", "abc", "111111").getFirst(),
						buildReturnDetails(2L, DeliveryStatus.RETURN, "KT1", "abc", "222222").getFirst()));
		when(shipmentIdentificationServicePort.identify(new TrackingNumber("TN-2")))
				.thenReturn(Optional.of(new IdentifiedShipment(new ShipmentId(88L), ShipmentStatus.PLANNED, new ShipmentId(2L))));
		when(returnTokenServicePort.validate(any()))
				.thenReturn(ReturnTokenValidationResult.valid(RETURN_SHIPMENT_ID))
				.thenThrow(new IllegalStateException("Boom"));

		assertThrows(IllegalStateException.class, () -> returnPort.deliverReturn(request));

		verify(returnShipmentServicePort, never()).returnShipment(any(), any());
	}

	private DeliveryReturnRequest buildDeliveryReturnRequest(final ProcessType processType,
			final DeviceInformation deviceInformation, final List<ReturnItemDetails> items) {
		return new DeliveryReturnRequest(null, processType, deviceInformation, items);
	}

	private List<ReturnItemDetails> buildReturnDetails(final Long parcelId, final DeliveryStatus deliveryStatus,
			final String departmentCode, final String supplierCode, final String token) {
		return List.of(new ReturnItemDetails(new TrackingNumber("TN-" + parcelId), deliveryStatus,
				new ReturnCourier(new DepartmentCode(departmentCode), new SupplierCode(supplierCode)),
				new ReturnToken(token)));
	}
}
