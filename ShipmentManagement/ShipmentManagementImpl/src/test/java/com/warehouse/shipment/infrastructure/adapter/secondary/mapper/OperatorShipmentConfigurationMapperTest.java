package com.warehouse.shipment.infrastructure.adapter.secondary.mapper;

import java.math.BigDecimal;

import java.util.Set;
import static org.assertj.core.api.Assertions.assertThat;

import com.warehouse.commonassets.enumeration.ShipmentStatus;
import com.warehouse.commonassets.identificator.DepartmentCode;
import com.warehouse.organisationstructure.api.dto.DefaultShipmentStatusDto;
import com.warehouse.organisationstructure.api.dto.CashOnDeliveryPaymentMethodDto;
import com.warehouse.organisationstructure.api.dto.ProofOfDeliveryModeDto;
import com.warehouse.organisationstructure.api.dto.ShipmentConfigurationDto;
import com.warehouse.organisationstructure.api.dto.ShipmentDeliveryConfigurationDto;
import com.warehouse.organisationstructure.api.dto.ShipmentPaymentConfigurationDto;
import com.warehouse.organisationstructure.api.dto.ShipmentLabelConfigurationDto;
import com.warehouse.organisationstructure.api.dto.ShipmentLabelFormatDto;
import com.warehouse.organisationstructure.api.dto.ShipmentLimitsDto;
import com.warehouse.organisationstructure.api.dto.ShipmentNotificationChannelDto;
import com.warehouse.organisationstructure.api.dto.ShipmentNotificationConfigurationDto;
import com.warehouse.organisationstructure.api.dto.ShipmentServiceLevelDto;
import com.warehouse.organisationstructure.api.dto.ShipmentValidationConfigurationDto;
import com.warehouse.organisationstructure.api.dto.ShipmentWorkflowConfigurationDto;
import com.warehouse.organisationstructure.api.dto.TrackingNumberDateFormatDto;
import com.warehouse.organisationstructure.api.dto.TrackingNumberPrefixModeDto;
import com.warehouse.organisationstructure.api.dto.TrackingNumberRuleDto;
import com.warehouse.organisationstructure.api.dto.TrackingNumberSourceDto;
import com.warehouse.shipment.domain.vo.conf.OperatorShipmentConfiguration;
import com.warehouse.shipment.domain.vo.conf.ShipmentLabelFormat;
import com.warehouse.shipment.domain.vo.conf.ShipmentNotificationChannel;
import com.warehouse.shipment.domain.vo.conf.ShipmentServiceLevel;
import com.warehouse.shipment.domain.vo.conf.TrackingNumberDateFormat;
import com.warehouse.shipment.domain.vo.conf.TrackingNumberPrefixMode;
import com.warehouse.shipment.domain.vo.conf.TrackingNumberSource;
import org.junit.jupiter.api.Test;

class OperatorShipmentConfigurationMapperTest {

    private final OperatorShipmentConfigurationMapper mapper = new OperatorShipmentConfigurationMapper();

    @Test
    void shouldMapShipmentConfigurationDtoToDomainVo() {
        final ShipmentConfigurationDto dto = new ShipmentConfigurationDto(
                new ShipmentValidationConfigurationDto(false, true, true, false, true, false),
                new ShipmentLabelConfigurationDto(true, true, true, ShipmentLabelFormatDto.ZPL),
                new ShipmentLimitsDto(50.0, 1.0, 200.0, 100.0, 90.0, 5000.0, true),
                new ShipmentWorkflowConfigurationDto(
                        DefaultShipmentStatusDto.PREPARED,
                        ShipmentServiceLevelDto.EXPRESS,
                        true,
                        false,
                        true,
                        90,
                        "18:30"
                ),
                new TrackingNumberRuleDto(
                        TrackingNumberPrefixModeDto.DEPARTMENT_CODE,
                        "FTM",
                        "/",
                        TrackingNumberSourceDto.RANDOM,
                        12,
                        false,
                        TrackingNumberDateFormatDto.YYMMDD,
                        false
                ),
                new ShipmentNotificationConfigurationDto(false, true, false, true, ShipmentNotificationChannelDto.BOTH)
        );

        final OperatorShipmentConfiguration configuration = mapper.map(dto, new DepartmentCode("PO1"), Set.of());

        assertThat(configuration.validationRules().validateAddressData()).isFalse();
        assertThat(configuration.validationRules().requireRecipientPhone()).isTrue();
        assertThat(configuration.labelSettings().labelFormat()).isEqualTo(ShipmentLabelFormat.ZPL);
        assertThat(configuration.labelSettings().autoGenerateLabels()).isTrue();
        assertThat(configuration.limits().maxWeight()).isEqualTo(50.0);
        assertThat(configuration.limits().allowOversized()).isTrue();
        assertThat(configuration.workflowSettings().defaultStatus()).isEqualTo(ShipmentStatus.PREPARED);
        assertThat(configuration.workflowSettings().defaultServiceLevel()).isEqualTo(ShipmentServiceLevel.EXPRESS);
        assertThat(configuration.workflowSettings().pickupCutoffTime()).isEqualTo("18:30");
        assertThat(configuration.trackingNumberRule().prefixMode())
                .isEqualTo(TrackingNumberPrefixMode.DEPARTMENT_CODE);
        assertThat(configuration.trackingNumberRule().key()).isEqualTo("PO1");
        assertThat(configuration.trackingNumberRule().source()).isEqualTo(TrackingNumberSource.RANDOM);
        assertThat(configuration.trackingNumberRule().dateFormat()).isEqualTo(TrackingNumberDateFormat.YYMMDD);
        assertThat(configuration.notificationSettings().notificationChannel()).isEqualTo(ShipmentNotificationChannel.BOTH);
    }

    @Test
    void shouldReturnDefaultsWhenDtoIsNull() {
        final OperatorShipmentConfiguration configuration = mapper.map(null, null, Set.of());

        assertThat(configuration).isEqualTo(OperatorShipmentConfiguration.defaults());
    }

    @Test
    void shouldExposePaymentsEnabledFromPaymentConfiguration() {
        assertThat(mapper.map(configurationWithPayments(true), null, Set.of()).paymentsEnabled()).isTrue();
        assertThat(mapper.map(configurationWithPayments(false), null, Set.of()).paymentsEnabled()).isFalse();
        assertThat(mapper.map(configurationWithPayments(null), null, Set.of()).paymentsEnabled()).isFalse();
        assertThat(mapper.map(new ShipmentConfigurationDto(null, null, null, null, null, null), null, Set.of())
                .paymentsEnabled()).isFalse();
    }

    @Test
    void shouldExposeHandoverTokenRequirementFromDeliveryConfiguration() {
        assertThat(mapper.map(configurationWithHandoverToken(true), null, Set.of()).handoverTokenRequired()).isTrue();
        assertThat(mapper.map(configurationWithHandoverToken(false), null, Set.of()).handoverTokenRequired())
                .isFalse();
        assertThat(mapper.map(new ShipmentConfigurationDto(null, null, null, null, null, null), null, Set.of())
                .handoverTokenRequired()).isFalse();
    }

    private ShipmentConfigurationDto configurationWithHandoverToken(final boolean requireHandoverToken) {
        return new ShipmentConfigurationDto(null, null, null, null, null, null,
                new ShipmentDeliveryConfigurationDto(requireHandoverToken, ProofOfDeliveryModeDto.SIGNATURE, 3,
                        false, false, false),
                null, null, null, null);
    }

    private ShipmentConfigurationDto configurationWithPayments(final Boolean paymentsEnabled) {
        return new ShipmentConfigurationDto(null, null, null, null, null, null, null, null,
                new ShipmentPaymentConfigurationDto(true, new BigDecimal("5000.00"), CashOnDeliveryPaymentMethodDto.BOTH, new BigDecimal("0.00"), 72,
                        paymentsEnabled),
                null, null);
    }
}
