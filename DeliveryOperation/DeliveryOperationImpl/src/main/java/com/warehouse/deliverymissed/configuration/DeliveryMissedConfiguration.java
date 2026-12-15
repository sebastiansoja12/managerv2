package com.warehouse.deliverymissed.configuration;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import com.warehouse.deliverymissed.application.port.primary.DeliveryMissedPort;
import com.warehouse.deliverymissed.application.port.primary.DeliveryMissedPortImpl;
import com.warehouse.deliverymissed.application.port.secondary.DeliveryInstructionServicePort;
import com.warehouse.deliverymissed.application.port.secondary.DeliveryMissedDetailsRepository;
import com.warehouse.deliverymissed.application.port.secondary.ShipmentIdentificationServicePort;
import com.warehouse.deliverymissed.domain.model.DeliveryMissedFactory;
import com.warehouse.deliverymissed.domain.service.SuggestedActionDetermineService;
import com.warehouse.deliverymissed.domain.service.SuggestedActionDetermineServiceImpl;
import com.warehouse.deliverymissed.infrastructure.adapter.secondary.DeliveryInstructionServiceAdapter;
import com.warehouse.deliverymissed.infrastructure.adapter.secondary.DeliveryMissedDetailsReadRepository;
import com.warehouse.deliverymissed.infrastructure.adapter.secondary.DeliveryMissedDetailsRepositoryImpl;
import com.warehouse.deliverymissed.infrastructure.adapter.secondary.ShipmentIdentificationServiceAdapter;
import com.warehouse.logisticsdelivery.api.DeliveryManagementApiService;
import com.warehouse.process.ProcessHubEventPublisher;
import com.warehouse.shipment.infrastructure.ShipmentApiService;
import com.warehouse.xmlconverter.ObjectConvertToStringService;

@Configuration
public class DeliveryMissedConfiguration {

	@Bean
	public DeliveryMissedPort deliveryMissedPort(final ShipmentIdentificationServicePort shipmentIdentificationServicePort,
												 final DeliveryInstructionServicePort deliveryInstructionServicePort,
												 final DeliveryMissedDetailsRepository deliveryMissedDetailsRepository,
												 final SuggestedActionDetermineService suggestedActionDetermineService) {
		return new DeliveryMissedPortImpl(shipmentIdentificationServicePort, deliveryInstructionServicePort,
				deliveryMissedDetailsRepository, new DeliveryMissedFactory(), suggestedActionDetermineService);
	}

	@Bean("deliveryMissed.shipmentIdentificationServicePort")
	public ShipmentIdentificationServicePort shipmentIdentificationServicePort(final ShipmentApiService shipmentApiService,
			final ProcessHubEventPublisher processHubEventPublisher,
			final ObjectConvertToStringService objectConvertToStringService) {
		return new ShipmentIdentificationServiceAdapter(shipmentApiService, processHubEventPublisher,
				objectConvertToStringService);
	}

	@Bean
	public DeliveryInstructionServicePort deliveryInstructionServicePort(
			final DeliveryManagementApiService deliveryManagementApiService,
			final ProcessHubEventPublisher processHubEventPublisher,
			final ObjectConvertToStringService objectConvertToStringService) {
		return new DeliveryInstructionServiceAdapter(deliveryManagementApiService, processHubEventPublisher,
				objectConvertToStringService);
	}

	@Bean
	public SuggestedActionDetermineService suggestedActionDetermineService() {
		return new SuggestedActionDetermineServiceImpl();
	}

	@Bean
	public DeliveryMissedDetailsRepository deliveryMissedDetailsRepository(
			final DeliveryMissedDetailsReadRepository deliveryMissedDetailsReadRepository) {
		return new DeliveryMissedDetailsRepositoryImpl(deliveryMissedDetailsReadRepository);
	}
}
