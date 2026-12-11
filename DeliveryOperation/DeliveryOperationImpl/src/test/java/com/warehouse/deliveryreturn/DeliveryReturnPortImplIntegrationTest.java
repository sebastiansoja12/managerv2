package com.warehouse.deliveryreturn;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.*;

import java.util.List;

import java.util.Optional;
import java.util.UUID;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.autoconfigure.EnableAutoConfiguration;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import com.warehouse.commonassets.context.OperatorContext;
import com.warehouse.process.ProcessHubEventPublisher;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.ComponentScan;
import org.springframework.web.client.RestClient;

import com.warehouse.commonassets.enumeration.ShipmentStatus;
import com.warehouse.commonassets.identificator.ShipmentId;
import com.warehouse.commonassets.identificator.TrackingNumber;
import com.warehouse.deliveryreturn.application.port.secondary.ReturnTokenServicePort;
import com.warehouse.deliveryreturn.application.port.secondary.ShipmentIdentificationServicePort;
import com.warehouse.deliveryreturn.application.port.secondary.ReturnShipmentServicePort;
import com.warehouse.deliveryreturn.application.port.secondary.ReturnLabelServicePort;
import com.warehouse.deliveryreturn.application.port.secondary.SupplierConfigurationServicePort;
import com.warehouse.deliveryreturn.domain.vo.ReturnTokenValidationResult;
import com.warehouse.delivery.dto.DeliveryStatusDto;
import com.warehouse.delivery.dto.DepartmentCodeDto;
import com.warehouse.delivery.dto.DeviceIdDto;
import com.warehouse.delivery.dto.DeviceInformationDto;
import com.warehouse.delivery.dto.ProcessTypeDto;
import com.warehouse.delivery.dto.SupplierCodeDto;
import com.warehouse.delivery.dto.UsernameDto;
import com.warehouse.delivery.dto.VersionDto;
import com.warehouse.deliveryreturn.domain.vo.IdentifiedShipment;
import com.warehouse.deliveryreturn.domain.vo.ShipmentReturnResult;
import com.warehouse.deliveryreturn.infrastructure.api.DeliveryReturnService;
import com.warehouse.deliveryreturn.infrastructure.api.dto.DeliveryReturnDetailsDto;
import com.warehouse.deliveryreturn.infrastructure.api.dto.DeliveryReturnRequestDto;
import com.warehouse.deliveryreturn.infrastructure.api.dto.DeliveryReturnResponseDto;
import com.warehouse.deliveryreturn.infrastructure.api.dto.ProcessIdDto;
import com.warehouse.deliveryreturn.infrastructure.api.dto.ReturnTokenDto;
import com.warehouse.deliveryreturn.infrastructure.api.dto.UpdateStatusDto;
import com.warehouse.tools.shipment.ShipmentProperties;
import com.warehouse.tools.supplier.SupplierValidatorProperties;

@SpringBootTest(classes = DeliveryReturnPortImplIntegrationTest.DeliveryReturnPortIntegrationTestConfiguration.class, webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
public class DeliveryReturnPortImplIntegrationTest {

	@ComponentScan(basePackages = { "com.warehouse.deliveryreturn" })
	@EnableAutoConfiguration
	public static class DeliveryReturnPortIntegrationTestConfiguration {

		@Bean
		public RestClient restClient(RestClient.Builder builder) {
			return builder.baseUrl("http://localhost:8080").build();
		}
	}

	@Autowired
	private DeliveryReturnService deliveryReturnService;

	@MockitoBean
	private SupplierValidatorProperties supplierValidatorProperties;

	@Autowired
	private RestClient restClient;

	@MockitoBean
	private ShipmentProperties shipmentProperties;

	@MockitoBean
	private ReturnTokenServicePort returnTokenServicePort;

	@MockitoBean
	private ProcessHubEventPublisher processHubEventPublisher;

	@MockitoBean
	private OperatorContext operatorContext;

	@MockitoBean
	private ShipmentIdentificationServicePort shipmentIdentificationServicePort;

	@MockitoBean
	private ReturnShipmentServicePort returnShipmentServicePort;

	@MockitoBean
	private ReturnLabelServicePort returnLabelServicePort;

	@MockitoBean
	private SupplierConfigurationServicePort supplierConfigurationServicePort;

	@BeforeEach
	void setup() {
		reset(returnShipmentServicePort);
		when(shipmentIdentificationServicePort.identify(new TrackingNumber("TN-1")))
				.thenReturn(Optional.of(new IdentifiedShipment(new ShipmentId(77L), ShipmentStatus.PLANNED, new ShipmentId(1L))));
	}

	@Test
	void shouldReturnShipmentThroughApi() {
		when(returnTokenServicePort.validate(any()))
				.thenReturn(ReturnTokenValidationResult.valid(new ShipmentId(77L)));
		when(returnShipmentServicePort.returnShipment(any(), any()))
				.thenReturn(ShipmentReturnResult.returned(new ShipmentId(77L), new TrackingNumber("TN-1")));

		final DeliveryReturnResponseDto response = deliveryReturnService.processDeliveryReturn(request());

		assertEquals(1, response.getDeliveryReturnResponseDetails().size());
		assertEquals(UpdateStatusDto.OK, response.getDeliveryReturnResponseDetails().getFirst().getUpdateStatus());
		assertEquals(77L, response.getDeliveryReturnResponseDetails().getFirst().getNewShipmentId().value());
	}

	@Test
	void shouldBreakProcessWhenShipmentReturnFails() {
		when(returnTokenServicePort.validate(any()))
				.thenReturn(ReturnTokenValidationResult.valid(new ShipmentId(77L)));
		when(returnShipmentServicePort.returnShipment(any(), any()))
				.thenThrow(new IllegalStateException("Could not establish connection"));
		final DeliveryReturnRequestDto request = request();

		final IllegalStateException exception = assertThrows(IllegalStateException.class,
				() -> deliveryReturnService.processDeliveryReturn(request));

		assertEquals("Could not establish connection", exception.getMessage());
	}

	private DeliveryReturnRequestDto request() {
		return new DeliveryReturnRequestDto(
				new ProcessIdDto(UUID.fromString("4f6e2a8c-1b3d-4c5e-9f70-0a1b2c3d4e5f"), null), ProcessTypeDto.RETURN,
				new DeviceInformationDto(new DeviceIdDto("device-1"), new DepartmentCodeDto("KT1"), new VersionDto("1"),
						new UsernameDto("s-soja"), null, null),
				List.of(new DeliveryReturnDetailsDto(new TrackingNumber("TN-1"), DeliveryStatusDto.RETURN,
						new DepartmentCodeDto("KT1"), new SupplierCodeDto("abc"), new ReturnTokenDto("123456"))));
	}
}
