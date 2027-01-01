package com.warehouse.deliverymissed.configuration;

import com.warehouse.commonassets.repository.TenantContextProvider;
import com.warehouse.commonassets.repository.TenantFilteredRepository;
import com.warehouse.deliverymissed.application.port.primary.DeliveryMissedPort;
import com.warehouse.deliverymissed.application.port.primary.DeliveryMissedPortImpl;
import com.warehouse.deliverymissed.application.port.secondary.DeliveryInstructionServicePort;
import com.warehouse.deliverymissed.application.port.secondary.DeliveryMissedDetailsRepository;
import com.warehouse.deliverymissed.application.port.secondary.ShipmentIdentificationServicePort;
import com.warehouse.deliverymissed.application.port.secondary.ShipmentNotificationServicePort;
import com.warehouse.deliverymissed.application.port.secondary.SupplierConfigurationServicePort;
import com.warehouse.deliverymissed.domain.model.DeliveryMissedFactory;
import com.warehouse.deliverymissed.domain.service.SuggestedActionDetermineService;
import com.warehouse.deliverymissed.domain.service.SuggestedActionDetermineServiceImpl;
import com.warehouse.deliverymissed.infrastructure.adapter.secondary.DeliveryInstructionServiceAdapter;
import com.warehouse.deliverymissed.infrastructure.adapter.secondary.DeliveryMissedDetailsRepositoryImpl;
import com.warehouse.deliverymissed.infrastructure.adapter.secondary.ShipmentIdentificationServiceAdapter;
import com.warehouse.deliverymissed.infrastructure.adapter.secondary.ShipmentNotificationServiceAdapter;
import com.warehouse.deliverymissed.infrastructure.adapter.secondary.SupplierConfigurationServiceAdapter;
import com.warehouse.deliverymissed.infrastructure.adapter.secondary.entity.DeliveryMissedDetailsEntity;
import com.warehouse.logisticsdelivery.api.DeliveryManagementApiService;
import com.warehouse.process.ProcessHubEventPublisher;
import com.warehouse.shipment.infrastructure.ShipmentApiService;
import com.warehouse.supplier.api.SupplierConfigurationApiService;
import com.warehouse.xmlconverter.ObjectConvertToStringService;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.time.Clock;

@Configuration
public class DeliveryMissedConfiguration {

	@Bean
	public DeliveryMissedPort deliveryMissedPort(final ShipmentIdentificationServicePort shipmentIdentificationServicePort,
												 final DeliveryInstructionServicePort deliveryInstructionServicePort,
												 final DeliveryMissedDetailsRepository deliveryMissedDetailsRepository,
												 final SuggestedActionDetermineService suggestedActionDetermineService,
												 final SupplierConfigurationServicePort supplierConfigurationServicePort,
												 final ShipmentNotificationServicePort shipmentNotificationServicePort) {
		final Clock clock = Clock.systemDefaultZone();
		return new DeliveryMissedPortImpl(shipmentIdentificationServicePort, deliveryInstructionServicePort,
				deliveryMissedDetailsRepository, new DeliveryMissedFactory(clock), suggestedActionDetermineService,
				supplierConfigurationServicePort, shipmentNotificationServicePort, clock);
	}

	@Bean("deliveryMissed.shipmentNotificationServicePort")
	public ShipmentNotificationServicePort shipmentNotificationServicePort(final ShipmentApiService shipmentApiService,
			final ProcessHubEventPublisher processHubEventPublisher,
			final ObjectConvertToStringService objectConvertToStringService) {
		return new ShipmentNotificationServiceAdapter(shipmentApiService, processHubEventPublisher,
				objectConvertToStringService);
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
			final TenantFilteredRepository<DeliveryMissedDetailsEntity> repository) {
		return new DeliveryMissedDetailsRepositoryImpl(repository);
	}

	@Bean("deliveryMissed.supplierConfigurationServicePort")
	public SupplierConfigurationServicePort supplierConfigurationServicePort(
			final SupplierConfigurationApiService supplierConfigurationApiService,
			final TenantContextProvider tenantContextProvider,
			final ProcessHubEventPublisher processHubEventPublisher,
			final ObjectConvertToStringService objectConvertToStringService) {
		return new SupplierConfigurationServiceAdapter(supplierConfigurationApiService, tenantContextProvider,
				processHubEventPublisher, objectConvertToStringService);
	}
}
