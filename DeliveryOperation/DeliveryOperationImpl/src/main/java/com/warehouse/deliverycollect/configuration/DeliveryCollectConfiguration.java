package com.warehouse.deliverycollect.configuration;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import com.warehouse.commonassets.repository.OperatorContextProvider;
import com.warehouse.deliverycollect.api.DeliveryCollectApiService;
import com.warehouse.deliverycollect.application.port.primary.DeliveryCollectPort;
import com.warehouse.deliverycollect.application.port.primary.DeliveryCollectPortImpl;
import com.warehouse.deliverycollect.application.port.secondary.ProcessHubServicePort;
import com.warehouse.deliverycollect.application.port.secondary.ShipmentCollectServicePort;
import com.warehouse.deliverycollect.application.port.secondary.SupplierConfigurationServicePort;
import com.warehouse.deliverycollect.domain.validator.PickupScanValidator;
import com.warehouse.deliverycollect.infrastructure.adapter.primary.DeliveryCollectApiServiceAdapter;
import com.warehouse.deliverycollect.infrastructure.adapter.primary.mapper.DeliveryCollectApiMapper;
import com.warehouse.deliverycollect.infrastructure.adapter.secondary.ProcessHubServiceAdapter;
import com.warehouse.deliverycollect.infrastructure.adapter.secondary.ShipmentCollectServiceAdapter;
import com.warehouse.deliverycollect.infrastructure.adapter.secondary.SupplierConfigurationServiceAdapter;
import com.warehouse.process.ProcessHubEventPublisher;
import com.warehouse.shipment.infrastructure.ShipmentApiService;
import com.warehouse.supplier.api.SupplierConfigurationApiService;
import com.warehouse.xmlconverter.ObjectConvertToStringService;

@Configuration
public class DeliveryCollectConfiguration {

    @Bean
    public DeliveryCollectApiService deliveryCollectApiService(final DeliveryCollectPort deliveryCollectPort) {
        return new DeliveryCollectApiServiceAdapter(deliveryCollectPort, new DeliveryCollectApiMapper());
    }

    @Bean
    public DeliveryCollectPort deliveryCollectPort(
            final ShipmentCollectServicePort shipmentCollectServicePort,
            final SupplierConfigurationServicePort deliveryCollectSupplierConfigurationServicePort,
            final ProcessHubServicePort deliveryCollectProcessHubServicePort) {
        return new DeliveryCollectPortImpl(shipmentCollectServicePort, deliveryCollectSupplierConfigurationServicePort,
                deliveryCollectProcessHubServicePort, new PickupScanValidator());
    }

    @Bean
    public ProcessHubServicePort deliveryCollectProcessHubServicePort(
            final ProcessHubEventPublisher processHubEventPublisher,
            final ObjectConvertToStringService objectConvertToStringService) {
        return new ProcessHubServiceAdapter(processHubEventPublisher, objectConvertToStringService);
    }

    @Bean
    public SupplierConfigurationServicePort deliveryCollectSupplierConfigurationServicePort(
            final SupplierConfigurationApiService supplierConfigurationApiService,
            final OperatorContextProvider operatorContextProvider,
            final ProcessHubEventPublisher processHubEventPublisher,
            final ObjectConvertToStringService objectConvertToStringService) {
        return new SupplierConfigurationServiceAdapter(supplierConfigurationApiService, operatorContextProvider,
                processHubEventPublisher, objectConvertToStringService);
    }

    @Bean
    public ShipmentCollectServicePort shipmentCollectServicePort(final ShipmentApiService shipmentApiService,
                                                                 final ProcessHubEventPublisher processHubEventPublisher) {
        return new ShipmentCollectServiceAdapter(shipmentApiService, processHubEventPublisher);
    }
}
