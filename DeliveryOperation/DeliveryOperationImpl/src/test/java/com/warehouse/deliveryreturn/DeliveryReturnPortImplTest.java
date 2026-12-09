package com.warehouse.deliveryreturn;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.lenient;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.util.List;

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
import com.warehouse.commonassets.identificator.DepartmentCode;
import com.warehouse.commonassets.identificator.DeviceId;
import com.warehouse.commonassets.identificator.ShipmentId;
import com.warehouse.commonassets.identificator.TrackingNumber;
import com.warehouse.commonassets.identificator.SupplierCode;
import com.warehouse.deliveryreturn.domain.exception.DeliveryRequestException;
import com.warehouse.deliveryreturn.domain.exception.DeliveryReturnDetailsException;
import com.warehouse.deliveryreturn.domain.exception.ShipmentNotIdentifiedException;
import com.warehouse.deliveryreturn.domain.port.secondary.ShipmentIdentificationServicePort;
import com.warehouse.deliveryreturn.domain.exception.WrongDeliveryStatusException;
import com.warehouse.deliveryreturn.domain.exception.WrongProcessTypeException;
import com.warehouse.deliveryreturn.domain.model.DeliveryReturnDetails;
import com.warehouse.deliveryreturn.domain.model.DeliveryReturnRequest;
import com.warehouse.deliveryreturn.domain.port.primary.DeliveryReturnPortImpl;
import com.warehouse.deliveryreturn.domain.port.secondary.*;
import com.warehouse.deliveryreturn.domain.service.DeliveryReturnService;
import com.warehouse.deliveryreturn.domain.service.DeliveryReturnServiceImpl;
import com.warehouse.deliveryreturn.domain.vo.DeliveryReturnResponse;
import com.warehouse.deliveryreturn.domain.vo.ReturnTokenValidationResult;
import com.warehouse.deliveryreturn.domain.vo.DeliverableShipment;
import com.warehouse.deliveryreturn.domain.vo.UpdateStatus;
import com.warehouse.deliveryreturn.domain.vo.ShipmentReturnResult;
import com.warehouse.terminal.DeviceInformation;

@ExtendWith(MockitoExtension.class)
public class DeliveryReturnPortImplTest {

	private static final ShipmentId RETURN_SHIPMENT_ID = new ShipmentId(77L);

	@Mock
	private ReturnShipmentServicePort returnShipmentServicePort;

	@Mock
	private DeliveryReturnRepository deliveryReturnRepository;

	@Mock
	private ReturnTokenServicePort returnTokenServicePort;

	@Mock
	private ShipmentRepositoryServicePort shipmentRepositoryServicePort;

	@Mock
	private MailServicePort mailServicePort;

	@Mock
	private ShipmentIdentificationServicePort shipmentIdentificationServicePort;

	private DeliveryReturnPortImpl returnPort;

	private final DeviceInformation deviceInformation = DeviceInformation.builder()
			.version("1")
			.deviceId(new DeviceId(""))
			.username("s-soja")
			.departmentCode(new DepartmentCode("KT1"))
			.build();

	@BeforeEach
	void setup() {
		final DeliveryReturnService deliveryReturnService = new DeliveryReturnServiceImpl(deliveryReturnRepository,
				returnTokenServicePort, shipmentRepositoryServicePort, mailServicePort);
		returnPort = new DeliveryReturnPortImpl(deliveryReturnService, returnTokenServicePort,
				returnShipmentServicePort, shipmentIdentificationServicePort);
		lenient().when(shipmentIdentificationServicePort.identifyReturnShipment(new TrackingNumber("TN-1")))
				.thenReturn(Optional.of(new ReturnShipmentIdentity(new ShipmentId(1L), RETURN_SHIPMENT_ID)));
	}

	@Test
	void shouldThrowWhenTrackingNumberIsUnknown() {
		final List<DeliveryReturnDetails> deliveryReturnDetails = buildReturnDetails(2L, DeliveryStatus.RETURN, "KT1",
				"abc", "12345");
		final DeliveryReturnRequest deliveryReturnRequest = buildDeliveryReturnRequest(ProcessType.RETURN,
				deviceInformation, deliveryReturnDetails);
		when(shipmentIdentificationServicePort.identifyReturnShipment(new TrackingNumber("TN-2"))).thenReturn(Optional.empty());
		final Executable executable = () -> returnPort.deliverReturn(deliveryReturnRequest);
		final ShipmentNotIdentifiedException exception = assertThrows(ShipmentNotIdentifiedException.class, executable);
		assertEquals("Shipment with tracking number TN-2 not found", exception.getMessage());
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

		final DeliveryReturnRequest deliveryReturnRequest = buildDeliveryReturnRequest(ProcessType.RETURN,
				deviceInformation, null);
		final Executable executable = () -> returnPort.deliverReturn(deliveryReturnRequest);
		final DeliveryReturnDetailsException exception = assertThrows(DeliveryReturnDetailsException.class, executable);
		assertEquals(message, exception.getMessage());
	}

	@Test
	void shouldThrowProcessTypeException() {
		final String message = "Wrong process type";
		final List<DeliveryReturnDetails> deliveryReturnDetails = buildReturnDetails(1L, DeliveryStatus.DELIVERY, "KT1",
				"abc", "token");
		final DeliveryReturnRequest deliveryReturnRequest = buildDeliveryReturnRequest(ProcessType.REJECT,
				deviceInformation, deliveryReturnDetails);
		final Executable executable = () -> returnPort.deliverReturn(deliveryReturnRequest);
		final WrongProcessTypeException exception = assertThrows(WrongProcessTypeException.class, executable);
		assertEquals(message, exception.getMessage());
	}

	@Test
	void shouldThrowWrongDeliveryException() {
		final String message = "Wrong delivery status";
		final List<DeliveryReturnDetails> deliveryReturnDetails = buildReturnDetails(1L, DeliveryStatus.SENDER, "KT1",
				"abc", "token");
		final DeliveryReturnRequest deliveryReturnRequest = buildDeliveryReturnRequest(ProcessType.RETURN,
				deviceInformation, deliveryReturnDetails);
		final Executable executable = () -> returnPort.deliverReturn(deliveryReturnRequest);
		final WrongDeliveryStatusException exception = assertThrows(WrongDeliveryStatusException.class, executable);
		assertEquals(message, exception.getMessage());
	}

	@Test
	void shouldStopProcessAndReturnErrorWhenReturnTokenIsWrong() {
		final List<DeliveryReturnDetails> deliveryReturnDetails = buildReturnDetails(1L, DeliveryStatus.RETURN, "KT1",
				"abc", "wrong-token");
		final DeliveryReturnRequest deliveryReturnRequest = buildDeliveryReturnRequest(ProcessType.RETURN,
				deviceInformation, deliveryReturnDetails);
		when(returnTokenServicePort.validate(any()))
				.thenReturn(ReturnTokenValidationResult.invalid(new ShipmentId(1L)));

		final DeliveryReturnResponse response = returnPort.deliverReturn(deliveryReturnRequest);

		assertEquals(1, response.getDeliveryReturnResponseDetails().size());
		assertEquals("Wrong return token", response.getDeliveryReturnResponseDetails().getFirst().getErrorMessage());
		assertEquals(UpdateStatus.NOT_OK, response.getDeliveryReturnResponseDetails().getFirst().getUpdateStatus());
		verify(returnShipmentServicePort, never()).returnShipment(any(), any());
		verify(shipmentRepositoryServicePort, never()).downloadShipment(any());
		verify(mailServicePort, never()).sendNotification(any());
	}

	@Test
	void shouldUpdateShipmentWhenReturnTokenIsValid() {
		final List<DeliveryReturnDetails> deliveryReturnDetails = buildReturnDetails(1L, DeliveryStatus.RETURN, "KT1",
				"abc", "12345");
		final DeliveryReturnRequest deliveryReturnRequest = buildDeliveryReturnRequest(ProcessType.RETURN,
				deviceInformation, deliveryReturnDetails);
		when(returnTokenServicePort.validate(any()))
				.thenReturn(ReturnTokenValidationResult.valid(new ShipmentId(1L)));
		when(shipmentRepositoryServicePort.downloadShipment(any()))
				.thenReturn(new DeliverableShipment(null, null, null, null));
		when(returnShipmentServicePort.returnShipment(any(), any()))
				.thenReturn(ShipmentReturnResult.returned(new ShipmentId(77L), new TrackingNumber("FTM-RET-77")));

		final DeliveryReturnResponse response = returnPort.deliverReturn(deliveryReturnRequest);

		assertEquals(UpdateStatus.OK, response.getDeliveryReturnResponseDetails().getFirst().getUpdateStatus());
		assertEquals("12345", response.getDeliveryReturnResponseDetails().getFirst().getReturnToken().value());
		assertEquals(new ShipmentId(77L), response.getDeliveryReturnResponseDetails().getFirst().getNewShipmentId());
		assertEquals(new TrackingNumber("FTM-RET-77"), response.getDeliveryReturnResponseDetails().getFirst().getNewTrackingNumber());
		assertEquals(new TrackingNumber("TN-1"), response.getDeliveryReturnResponseDetails().getFirst().getTrackingNumber());
		verify(returnShipmentServicePort).returnShipment(any(),
				org.mockito.ArgumentMatchers.eq(new ReturnShipmentIdentity(new ShipmentId(1L), RETURN_SHIPMENT_ID)));
	}

	@Test
	void shouldValidateReturnTokenOnReturnShipmentAndReturnOriginalShipment() {
		final List<DeliveryReturnDetails> deliveryReturnDetails = buildReturnDetails(1L, DeliveryStatus.RETURN, "KT1",
				"abc", "12345");
		final DeliveryReturnRequest deliveryReturnRequest = buildDeliveryReturnRequest(ProcessType.RETURN,
				deviceInformation, deliveryReturnDetails);
		when(returnTokenServicePort.validate(any()))
				.thenReturn(ReturnTokenValidationResult.valid(RETURN_SHIPMENT_ID));
		when(shipmentRepositoryServicePort.downloadShipment(any()))
				.thenReturn(new DeliverableShipment(null, null, null, null));
		when(returnShipmentServicePort.returnShipment(any(), any()))
				.thenReturn(ShipmentReturnResult.returned(RETURN_SHIPMENT_ID, new TrackingNumber("TN-1")));

		returnPort.deliverReturn(deliveryReturnRequest);

		verify(returnTokenServicePort).validate(org.mockito.ArgumentMatchers.argThat(request ->
				RETURN_SHIPMENT_ID.equals(request.shipmentId())
						&& new ReturnToken("12345").equals(request.returnToken())));
		verify(returnShipmentServicePort).returnShipment(any(),
				org.mockito.ArgumentMatchers.eq(new ReturnShipmentIdentity(new ShipmentId(1L), RETURN_SHIPMENT_ID)));
	}

	@Test
	void shouldReportShipmentThatCouldNotBeReturned() {
		final List<DeliveryReturnDetails> deliveryReturnDetails = buildReturnDetails(1L, DeliveryStatus.RETURN, "KT1",
				"abc", "12345");
		final DeliveryReturnRequest deliveryReturnRequest = buildDeliveryReturnRequest(ProcessType.RETURN,
				deviceInformation, deliveryReturnDetails);
		when(returnTokenServicePort.validate(any()))
				.thenReturn(ReturnTokenValidationResult.valid(new ShipmentId(1L)));
		when(shipmentRepositoryServicePort.downloadShipment(any()))
				.thenReturn(new DeliverableShipment(null, null, null, null));
		when(returnShipmentServicePort.returnShipment(any(), any()))
				.thenReturn(ShipmentReturnResult.failed("Cannot return shipment in current status"));

		final DeliveryReturnResponse response = returnPort.deliverReturn(deliveryReturnRequest);

		assertEquals(UpdateStatus.NOT_OK, response.getDeliveryReturnResponseDetails().getFirst().getUpdateStatus());
		assertEquals("Cannot return shipment in current status",
				response.getDeliveryReturnResponseDetails().getFirst().getErrorMessage());
		assertEquals(null, response.getDeliveryReturnResponseDetails().getFirst().getNewShipmentId());
	}

	private DeliveryReturnRequest buildDeliveryReturnRequest(ProcessType processType,
			DeviceInformation deviceInformation, List<DeliveryReturnDetails> deliveryReturnDetails) {
		return new DeliveryReturnRequest(null, processType, deviceInformation, deliveryReturnDetails);
	}

	private List<DeliveryReturnDetails> buildReturnDetails(Long parcelId, DeliveryStatus deliveryStatus,
			String depotCode, String supplierCode, String token) {

		final DeliveryReturnDetails deliveryReturnDetails = DeliveryReturnDetails.builder()
				.deliveryStatus(deliveryStatus)
				.trackingNumber(new TrackingNumber("TN-" + parcelId))
				.supplierCode(new SupplierCode(supplierCode))
				.departmentCode(new DepartmentCode(depotCode))
				.returnToken(new com.warehouse.deliveryreturn.domain.vo.ReturnToken(token))
				.build();

		return List.of(deliveryReturnDetails);
	}
}
