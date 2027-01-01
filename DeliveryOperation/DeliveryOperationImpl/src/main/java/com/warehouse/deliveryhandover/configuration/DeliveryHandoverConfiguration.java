package com.warehouse.deliveryhandover.configuration;

import com.warehouse.auth.CurrentUserApiService;
import com.warehouse.commonassets.repository.TenantContextProvider;
import com.warehouse.commonassets.resilience.ResiliencePolicy;
import com.warehouse.commonassets.resilience.ResilientCallExecutor;
import com.warehouse.deliveryhandover.api.DeliveryHandoverApiService;
import com.warehouse.deliveryhandover.application.port.primary.DeliveryHandoverPort;
import com.warehouse.deliveryhandover.application.port.primary.DeliveryHandoverPortImpl;
import com.warehouse.deliveryhandover.application.port.primary.HandoverRequirementsPort;
import com.warehouse.deliveryhandover.application.port.primary.HandoverRequirementsPortImpl;
import com.warehouse.deliveryhandover.application.port.secondary.HandoverTokenServicePort;
import com.warehouse.deliveryhandover.application.port.secondary.TenantConfigurationServicePort;
import com.warehouse.deliveryhandover.application.port.secondary.ProcessHubServicePort;
import com.warehouse.deliveryhandover.application.port.secondary.RecipientSignatureServicePort;
import com.warehouse.deliveryhandover.application.port.secondary.ShipmentHandoverServicePort;
import com.warehouse.deliveryhandover.application.port.secondary.SupplierConfigurationServicePort;
import com.warehouse.deliveryhandover.application.service.HandoverCodeVerifier;
import com.warehouse.deliveryhandover.domain.validator.DeliveryScanValidator;
import com.warehouse.deliveryhandover.infrastructure.adapter.primary.DeliveryHandoverApiServiceAdapter;
import com.warehouse.deliveryhandover.infrastructure.adapter.primary.mapper.DeliveryHandoverApiMapper;
import com.warehouse.deliveryhandover.infrastructure.adapter.secondary.*;
import com.warehouse.logisticsdelivery.api.DeliveryApiService;
import com.warehouse.organisationstructure.api.TenantConfigurationApiService;
import com.warehouse.process.ProcessHubEventPublisher;
import com.warehouse.shipment.infrastructure.ShipmentApiService;
import com.warehouse.supplier.api.SupplierConfigurationApiService;
import com.warehouse.xmlconverter.ObjectConvertToStringService;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.client.JdkClientHttpRequestFactory;
import org.springframework.transaction.support.TransactionOperations;
import org.springframework.web.client.RestClient;

import java.net.http.HttpClient;
import java.time.Duration;

@Configuration
public class DeliveryHandoverConfiguration {

    @Bean
    public DeliveryHandoverApiService deliveryHandoverApiService(final DeliveryHandoverPort deliveryHandoverPort) {
        return new DeliveryHandoverApiServiceAdapter(deliveryHandoverPort, new DeliveryHandoverApiMapper());
    }

    @Bean
    public DeliveryHandoverPort deliveryHandoverPort(
            final ShipmentHandoverServicePort shipmentHandoverServicePort,
            final SupplierConfigurationServicePort deliveryHandoverSupplierConfigurationServicePort,
            final TenantConfigurationServicePort tenantConfigurationServicePort,
            final HandoverCodeVerifier handoverCodeVerifier,
            final ProcessHubServicePort deliveryHandoverProcessHubServicePort) {
        return new DeliveryHandoverPortImpl(shipmentHandoverServicePort, deliveryHandoverSupplierConfigurationServicePort,
                tenantConfigurationServicePort, handoverCodeVerifier, new DeliveryScanValidator(),
                deliveryHandoverProcessHubServicePort);
    }

    @Bean
    public ProcessHubServicePort deliveryHandoverProcessHubServicePort(
            final ProcessHubEventPublisher processHubEventPublisher,
            final ObjectConvertToStringService objectConvertToStringService) {
        return new ProcessHubServiceAdapter(processHubEventPublisher, objectConvertToStringService);
    }

    @Bean
    public HandoverCodeVerifier handoverCodeVerifier(final ShipmentHandoverServicePort shipmentHandoverServicePort,
                                                     final HandoverTokenServicePort handoverTokenServicePort) {
        return new HandoverCodeVerifier(shipmentHandoverServicePort, handoverTokenServicePort);
    }

    @Bean
    public RecipientSignatureServicePort recipientSignatureServicePort(final DeliveryApiService deliveryApiService) {
        return new RecipientSignatureServiceAdapter(deliveryApiService);
    }

    @Bean
    public ShipmentHandoverServicePort shipmentHandoverServicePort(final ShipmentApiService shipmentApiService,
                                                                   final RecipientSignatureServicePort recipientSignatureServicePort,
                                                                   final TransactionOperations transactionOperations,
                                                                   final ProcessHubEventPublisher processHubEventPublisher,
                                                                   final ObjectConvertToStringService objectConvertToStringService) {
        return new ShipmentHandoverServiceAdapter(shipmentApiService, recipientSignatureServicePort,
                transactionOperations, processHubEventPublisher,
                objectConvertToStringService);
    }

    @Bean
    public ObjectConvertToStringService objectConvertToStringService() {
        return new ObjectConvertToStringService();
    }

    @Bean
    public SupplierConfigurationServicePort deliveryHandoverSupplierConfigurationServicePort(
            final SupplierConfigurationApiService supplierConfigurationApiService,
            final TenantContextProvider tenantContextProvider,
            final ProcessHubEventPublisher processHubEventPublisher,
            final ObjectConvertToStringService objectConvertToStringService) {
        return new SupplierConfigurationServiceAdapter(supplierConfigurationApiService, tenantContextProvider,
                processHubEventPublisher, objectConvertToStringService);
    }

    @Bean
    public HandoverRequirementsPort handoverRequirementsPort(
            final TenantConfigurationServicePort tenantConfigurationServicePort) {
        return new HandoverRequirementsPortImpl(tenantConfigurationServicePort);
    }

    @Bean
    public TenantConfigurationServicePort tenantConfigurationServicePort(
            final TenantConfigurationApiService tenantConfigurationApiService,
            final ProcessHubEventPublisher processHubEventPublisher,
            final ObjectConvertToStringService objectConvertToStringService) {
        return new TenantConfigurationServiceAdapter(tenantConfigurationApiService, processHubEventPublisher,
                objectConvertToStringService);
    }

    @Bean
    @ConditionalOnProperty(name = "services.mock", havingValue = "false")
    public HandoverTokenServicePort handoverTokenServicePort(
            @Value("${deliveryprotection.url}") final String deliveryProtectionUrl,
            @Value("${deliveryprotection.timeout:PT3S}") final Duration timeout,
            @Qualifier("deliveryProtectionResilientCallExecutor") final ResilientCallExecutor resilientCallExecutor,
            final ProcessHubEventPublisher processHubEventPublisher,
            final CurrentUserApiService currentUserApiService,
            final ObjectConvertToStringService objectConvertToStringService) {
        final JdkClientHttpRequestFactory requestFactory = new JdkClientHttpRequestFactory(HttpClient.newBuilder()
                .version(HttpClient.Version.HTTP_1_1)
                .connectTimeout(timeout)
                .build());
        requestFactory.setReadTimeout(timeout);
        return new HandoverTokenServiceAdapter(RestClient.builder()
                .baseUrl(deliveryProtectionUrl)
                .requestFactory(requestFactory)
                .build(), resilientCallExecutor, processHubEventPublisher, currentUserApiService,
                objectConvertToStringService);
    }

    @Bean
    @ConditionalOnProperty(name = "services.mock", havingValue = "true", matchIfMissing = true)
    public HandoverTokenServicePort handoverTokenMockServicePort(
            final ProcessHubEventPublisher processHubEventPublisher,
            final ObjectConvertToStringService objectConvertToStringService) {
        return new HandoverTokenServiceMockAdapter(processHubEventPublisher, objectConvertToStringService);
    }

    @Bean("deliveryProtectionResilientCallExecutor")
    public ResilientCallExecutor deliveryProtectionResilientCallExecutor(
            @Value("${deliveryprotection.resilience.circuit-breaker.failure-rate-threshold:50}") final float failureRateThreshold,
            @Value("${deliveryprotection.resilience.circuit-breaker.sliding-window-size:20}") final int slidingWindowSize,
            @Value("${deliveryprotection.resilience.circuit-breaker.minimum-number-of-calls:10}") final int minimumNumberOfCalls,
            @Value("${deliveryprotection.resilience.circuit-breaker.wait-in-open-state:PT30S}") final Duration waitInOpenState) {
        return ResilientCallExecutor.of("delivery-protection", new ResiliencePolicy(1, Duration.ofMillis(500), 1,
                failureRateThreshold, slidingWindowSize, minimumNumberOfCalls, waitInOpenState));
    }
}
