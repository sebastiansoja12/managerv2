package com.warehouse.deliveryreturn.configuration;


import com.warehouse.commonassets.repository.OperatorContextProvider;
import com.warehouse.deliveryreturn.application.port.secondary.SupplierConfigurationServicePort;
import com.warehouse.deliveryreturn.infrastructure.adapter.secondary.SupplierConfigurationServiceAdapter;
import com.warehouse.supplier.api.SupplierConfigurationApiService;
import com.warehouse.auth.CurrentUserApiService;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.client.RestClient;

import com.warehouse.deliveryreturn.application.port.primary.DeliveryReturnPort;
import com.warehouse.deliveryreturn.application.port.primary.DeliveryReturnPortImpl;
import com.warehouse.deliveryreturn.application.port.primary.ReturnPickupLookupPort;
import com.warehouse.deliveryreturn.application.port.primary.ReturnPickupLookupPortImpl;
import com.warehouse.deliveryreturn.application.port.secondary.*;
import com.warehouse.deliveryreturn.domain.model.DeliveryReturnFactory;
import com.warehouse.deliveryreturn.infrastructure.adapter.primary.DeliveryReturnAdapter;
import com.warehouse.deliveryreturn.infrastructure.adapter.primary.mapper.DeliveryReturnApiMapper;
import com.warehouse.deliveryreturn.infrastructure.api.DeliveryReturnService;
import com.warehouse.deliveryreturn.infrastructure.adapter.secondary.*;
import com.warehouse.process.ProcessHubEventPublisher;
import com.warehouse.shipment.infrastructure.ShipmentApiService;
import com.warehouse.tools.returning.ReturnProperties;
import com.warehouse.xmlconverter.XmlToStringService;
import com.warehouse.tools.shipment.ShipmentProperties;

@Configuration
public class DeliveryReturnConfiguration {

    @Bean
    public DeliveryReturnService deliveryReturnService(final DeliveryReturnPort deliveryReturnPort) {
        return new DeliveryReturnAdapter(deliveryReturnPort, new DeliveryReturnApiMapper());
    }

    @Bean
    public DeliveryReturnPort deliveryReturnPort(final ShipmentIdentificationServicePort shipmentIdentificationServicePort,
                                                 final SupplierConfigurationServicePort supplierConfigurationServicePort,
                                                 final ReturnTokenServicePort returnTokenServicePort,
                                                 final ReturnShipmentServicePort returnShipmentServicePort) {
        return new DeliveryReturnPortImpl(new DeliveryReturnFactory(), shipmentIdentificationServicePort,
                supplierConfigurationServicePort, returnTokenServicePort, returnShipmentServicePort);
    }

    @Bean("deliveryReturn.supplierConfigurationServicePort")
    public SupplierConfigurationServicePort supplierConfigurationServicePort(
            final SupplierConfigurationApiService supplierConfigurationApiService,
            final OperatorContextProvider operatorContextProvider,
            final ProcessHubEventPublisher processHubEventPublisher,
            final XmlToStringService xmlToStringService) {
        return new SupplierConfigurationServiceAdapter(supplierConfigurationApiService, operatorContextProvider,
                processHubEventPublisher, xmlToStringService);
    }

    @Bean("deliveryReturn.returnShipmentServicePort")
    public ReturnShipmentServicePort returnShipmentServicePort(final ShipmentApiService shipmentApiService,
                                                               final ProcessHubEventPublisher processHubEventPublisher,
            final XmlToStringService xmlToStringService) {
        return new ReturnShipmentServiceAdapter(shipmentApiService, processHubEventPublisher,
                xmlToStringService);
    }

    @Bean("deliveryReturn.shipmentIdentificationServicePort")
    public ShipmentIdentificationServicePort shipmentIdentificationServicePort(final ShipmentApiService shipmentApiService) {
        return new ShipmentIdentificationServiceAdapter(shipmentApiService);
    }

    @Bean(name = "deliveryreturn.shipmentProperties")
    public ShipmentProperties shipmentProperties() {
        return new ShipmentProperties();
    }

    @Bean
    @ConditionalOnProperty(name = "services.mock", havingValue = "false")
    public ReturnTokenServicePort deliveryReturnTokenServicePort(final ReturnProperties returnProperties,
                                                                 final ProcessHubEventPublisher processHubEventPublisher,
                                                                 final CurrentUserApiService currentUserApiService) {
        return new ReturnTokenServiceAdapter(RestClient.builder().baseUrl(returnProperties.getUrl()).build(),
                processHubEventPublisher, currentUserApiService);
    }

    @Bean
    @ConditionalOnProperty(name = "services.mock", havingValue = "true", matchIfMissing = true)
    public ReturnTokenServicePort deliveryReturnTokenMockServicePort() {
        return new ReturnTokenServiceMockAdapter();
    }

    @Bean
    @ConditionalOnProperty(name = "services.mock", havingValue = "false")
    public ReturnLookupServicePort returnLookupServicePort(final ReturnProperties returnProperties,
                                                           final CurrentUserApiService currentUserApiService) {
        return new ReturnLookupServiceAdapter(RestClient.builder().baseUrl(returnProperties.getUrl()).build(),
                currentUserApiService);
    }

    @Bean
    @ConditionalOnProperty(name = "services.mock", havingValue = "true", matchIfMissing = true)
    public ReturnLookupServicePort returnLookupMockServicePort() {
        return new ReturnLookupServiceMockAdapter();
    }

    @Bean
    public ReturnLabelServicePort returnLabelServicePort(final ShipmentApiService shipmentApiService) {
        return new ReturnLabelServiceAdapter(shipmentApiService);
    }

    @Bean
    public ReturnPickupLookupPort returnPickupLookupPort(
            final ShipmentIdentificationServicePort shipmentIdentificationServicePort,
            final ReturnLookupServicePort returnLookupServicePort,
            final ReturnLabelServicePort returnLabelServicePort) {
        return new ReturnPickupLookupPortImpl(shipmentIdentificationServicePort, returnLookupServicePort,
                returnLabelServicePort);
    }
}
