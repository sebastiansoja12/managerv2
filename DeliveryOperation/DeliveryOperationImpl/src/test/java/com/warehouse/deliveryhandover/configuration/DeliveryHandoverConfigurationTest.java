package com.warehouse.deliveryhandover.configuration;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.mock;

import org.junit.jupiter.api.Test;
import org.springframework.boot.context.annotation.UserConfigurations;
import org.springframework.boot.convert.ApplicationConversionService;
import org.springframework.boot.test.context.runner.ApplicationContextRunner;
import org.springframework.transaction.support.TransactionOperations;

import com.warehouse.auth.CurrentUserApiService;
import com.warehouse.commonassets.repository.OperatorContextProvider;
import com.warehouse.deliveryhandover.application.port.primary.HandoverRequirementsPort;
import com.warehouse.deliveryhandover.application.port.secondary.HandoverTokenServicePort;
import com.warehouse.deliveryhandover.application.port.secondary.OperatorConfigurationServicePort;
import com.warehouse.deliveryhandover.infrastructure.adapter.secondary.HandoverTokenServiceAdapter;
import com.warehouse.deliveryhandover.infrastructure.adapter.secondary.HandoverTokenServiceMockAdapter;
import com.warehouse.logisticsdelivery.api.DeliveryApiService;
import com.warehouse.organisationstructure.api.OperatorConfigurationApiService;
import com.warehouse.process.ProcessHubEventPublisher;
import com.warehouse.shipment.infrastructure.ShipmentApiService;
import com.warehouse.supplier.api.SupplierConfigurationApiService;

class DeliveryHandoverConfigurationTest {

    private final ApplicationContextRunner contextRunner = new ApplicationContextRunner()
            .withInitializer(context -> context.getBeanFactory()
                    .setConversionService(ApplicationConversionService.getSharedInstance()))
            .withBean(ShipmentApiService.class, () -> mock(ShipmentApiService.class))
            .withBean(DeliveryApiService.class, () -> mock(DeliveryApiService.class))
            .withBean(TransactionOperations.class, () -> TransactionOperations.withoutTransaction())
            .withBean(SupplierConfigurationApiService.class, () -> mock(SupplierConfigurationApiService.class))
            .withBean(OperatorContextProvider.class, () -> mock(OperatorContextProvider.class))
            .withBean(ProcessHubEventPublisher.class, () -> mock(ProcessHubEventPublisher.class))
            .withBean(CurrentUserApiService.class, () -> mock(CurrentUserApiService.class))
            .withBean(OperatorConfigurationApiService.class, () -> mock(OperatorConfigurationApiService.class))
            .withConfiguration(UserConfigurations.of(DeliveryHandoverConfiguration.class));

    @Test
    void shouldUseDeliveryProtectionClientWhenServicesAreNotMocked() {
        contextRunner.withPropertyValues("services.mock=false", "deliveryprotection.url=http://localhost:8060")
                .run(context -> {
                    assertThat(context).hasSingleBean(HandoverTokenServicePort.class);
                    assertThat(context.getBean(HandoverTokenServicePort.class))
                            .isInstanceOf(HandoverTokenServiceAdapter.class);
                    assertThat(context).hasSingleBean(OperatorConfigurationServicePort.class);
                    assertThat(context).hasSingleBean(HandoverRequirementsPort.class);
                });
    }

    @Test
    void shouldUseMockWhenServicesAreMocked() {
        contextRunner.withPropertyValues("services.mock=true").run(context ->
                assertThat(context.getBean(HandoverTokenServicePort.class))
                        .isInstanceOf(HandoverTokenServiceMockAdapter.class));
    }

    @Test
    void shouldUseMockWhenSwitchIsMissing() {
        contextRunner.run(context -> assertThat(context.getBean(HandoverTokenServicePort.class))
                .isInstanceOf(HandoverTokenServiceMockAdapter.class));
    }
}
