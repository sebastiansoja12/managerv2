package com.warehouse.deliveryreturn.configuration;


import com.warehouse.auth.CurrentUserApiService;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Primary;
import org.springframework.web.client.RestClient;

import com.warehouse.deliveryreturn.domain.port.primary.DeliveryReturnPort;
import com.warehouse.deliveryreturn.domain.port.primary.DeliveryReturnPortImpl;
import com.warehouse.deliveryreturn.domain.port.secondary.*;
import com.warehouse.deliveryreturn.domain.service.DeliveryReturnService;
import com.warehouse.deliveryreturn.domain.service.DeliveryReturnServiceImpl;
import com.warehouse.deliveryreturn.infrastructure.adapter.secondary.*;
import com.warehouse.mail.infrastructure.adapter.primary.event.NotificationEventPublisher;
import com.warehouse.process.ProcessHubEventPublisher;
import com.warehouse.shipment.infrastructure.ShipmentApiService;
import com.warehouse.tools.returning.ReturnProperties;
import com.warehouse.xmlconverter.XmlToStringService;
import com.warehouse.tools.returntoken.ReturnTokenProperties;
import com.warehouse.tools.shipment.ShipmentProperties;

@Configuration
public class DeliveryReturnConfiguration {

	@Bean
	public DeliveryReturnPort deliveryReturnPort(final DeliveryReturnRepository deliveryReturnRepository,
                                                 final ReturnTokenServicePort returnTokenServicePort,
                                                 final ReturnShipmentServicePort returnShipmentServicePort,
                                                 final ShipmentRepositoryServicePort shipmentRepositoryServicePort,
                                                 final MailServicePort mailServicePort,
                                                 final ShipmentIdentificationServicePort shipmentIdentificationServicePort) {
		final DeliveryReturnService deliveryReturnService = new DeliveryReturnServiceImpl(deliveryReturnRepository,
                returnTokenServicePort, shipmentRepositoryServicePort, mailServicePort);
		return new DeliveryReturnPortImpl(deliveryReturnService, returnTokenServicePort, returnShipmentServicePort,
                shipmentIdentificationServicePort);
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

    @Bean("deliveryReturn.mailServicePort")
    public MailServicePort mailServicePort(final NotificationEventPublisher eventPublisher) {
        return new MailAdapter(eventPublisher);
    }

    @Bean(name = "deliveryreturn.shipmentProperties")
    public ShipmentProperties shipmentProperties() {
        return new ShipmentProperties();
    }

    @Bean
    public ShipmentRepositoryServicePort parcelRepositoryServicePort(final ShipmentApiService shipmentApiService) {
        return new ShipmentRepositoryServiceAdapter(shipmentApiService);
    }

    @Bean
    public DeliveryReturnRepository deliveryReturnRepository(DeliveryReturnReadRepository deliveryReturnReadRepository) {
        return new DeliveryReturnRepositoryImpl(deliveryReturnReadRepository);
    }

    @Bean("deliveryReturn.returnTokenProperties")
    @Primary
    public ReturnTokenProperties returnTokenProperties() {
        return new ReturnTokenProperties();
    }

    @Bean
    @ConditionalOnProperty(name = "services.mock", havingValue = "false")
    public ReturnTokenServicePort deliveryReturnTokenServicePort(ReturnTokenProperties returnTokenProperties,
                                                                 final ReturnProperties returnProperties,
                                                                 ProcessHubEventPublisher processHubEventPublisher,
                                                                 final CurrentUserApiService currentUserApiService) {
        return ReturnTokenServiceAdapter
                .builder()
                .returnTokenProperties(returnTokenProperties)
                .restClient(RestClient.builder().baseUrl(returnTokenProperties.getUrl()).build())
                .returningTrackManagerClient(RestClient.builder().baseUrl(returnProperties.getUrl()).build())
                .processHubEventPublisher(processHubEventPublisher)
                .currentUserApiService(currentUserApiService)
                .build();
    }

    @Bean
    @ConditionalOnProperty(name = "services.mock", havingValue = "true", matchIfMissing = true)
    public ReturnTokenServicePort deliveryReturnTokenMockServicePort() {
        return new ReturnTokenServiceMockAdapter();
    }
}
