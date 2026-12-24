package com.warehouse.organisationstructure;

import com.warehouse.commonassets.enumeration.Feature;
import java.util.EnumSet;
import java.math.BigDecimal;

import java.time.Instant;
import java.time.LocalDate;

import com.warehouse.commonassets.enumeration.GeocodingProvider;
import com.warehouse.commonassets.identificator.TenantId;
import com.warehouse.commonassets.identificator.TaxId;
import com.warehouse.commonassets.identificator.UserId;
import com.warehouse.organisationstructure.api.dto.CreateTenantApiRequest;
import com.warehouse.organisationstructure.api.dto.DefaultShipmentStatusDto;
import com.warehouse.organisationstructure.api.dto.DeliveryTimeConfigurationDto;
import com.warehouse.organisationstructure.api.dto.FirstDepartmentDto;
import com.warehouse.organisationstructure.api.dto.TenantConfigurationDto;
import com.warehouse.organisationstructure.api.dto.TenantGeocodingConfigurationDto;
import com.warehouse.organisationstructure.api.dto.TenantStatusDto;
import com.warehouse.organisationstructure.api.dto.CashOnDeliveryPaymentMethodDto;
import com.warehouse.organisationstructure.api.dto.ProofOfDeliveryModeDto;
import com.warehouse.organisationstructure.api.dto.ShipmentConfigurationDto;
import com.warehouse.organisationstructure.api.dto.ShipmentDataRetentionConfigurationDto;
import com.warehouse.organisationstructure.api.dto.ShipmentDeliveryConfigurationDto;
import com.warehouse.organisationstructure.api.dto.ShipmentPaymentConfigurationDto;
import com.warehouse.organisationstructure.api.dto.ShipmentReturnConfigurationDto;
import com.warehouse.organisationstructure.api.dto.ShipmentSlaConfigurationDto;
import com.warehouse.organisationstructure.api.dto.ShipmentLabelConfigurationDto;
import com.warehouse.organisationstructure.api.dto.ShipmentLabelFormatDto;
import com.warehouse.organisationstructure.api.dto.ShipmentLimitsDto;
import com.warehouse.organisationstructure.api.dto.ShipmentNotificationChannelDto;
import com.warehouse.organisationstructure.api.dto.ShipmentNotificationConfigurationDto;
import com.warehouse.organisationstructure.api.dto.ShipmentServiceLevelDto;
import com.warehouse.organisationstructure.api.dto.ShipmentValidationConfigurationDto;
import com.warehouse.organisationstructure.api.dto.ShipmentWorkflowConfigurationDto;
import com.warehouse.organisationstructure.api.dto.TrackingNumberDateFormatDto;
import com.warehouse.organisationstructure.api.dto.TrackingNumberRuleDto;
import com.warehouse.organisationstructure.api.dto.TrackingNumberSourceDto;
import com.warehouse.organisationstructure.api.dto.UpdateTenantApiRequest;
import com.warehouse.organisationstructure.tenant.application.port.primary.command.CreateTenantCommand;
import com.warehouse.organisationstructure.tenant.domain.model.Tenant;
import com.warehouse.organisationstructure.tenant.domain.enumeration.TenantStatus;
import com.warehouse.organisationstructure.tenant.domain.vo.TenantDetails;
import com.warehouse.organisationstructure.tenant.domain.vo.TenantState;
import com.warehouse.organisationstructure.tenant.application.port.primary.command.UpdateTenantCommand;
import com.warehouse.organisationstructure.tenant.domain.vo.TenantProvisioningDetails;
import com.warehouse.organisationstructure.tenant.domain.vo.TenantGeocodingConfiguration;
import com.warehouse.organisationstructure.tenantconfiguration.domain.enumeration.DefaultShipmentStatus;
import com.warehouse.organisationstructure.tenantconfiguration.domain.vo.DeliveryTimeConfiguration;
import com.warehouse.organisationstructure.tenantconfiguration.domain.enumeration.LabelFormat;
import com.warehouse.organisationstructure.tenantconfiguration.domain.enumeration.NotificationChannel;
import com.warehouse.organisationstructure.tenantconfiguration.domain.vo.TenantConfiguration;
import com.warehouse.organisationstructure.tenantconfiguration.domain.enumeration.ServiceLevel;
import com.warehouse.organisationstructure.tenantconfiguration.domain.vo.ShipmentConfiguration;
import com.warehouse.organisationstructure.tenantconfiguration.domain.vo.ShipmentLabelConfiguration;
import com.warehouse.organisationstructure.tenantconfiguration.domain.vo.ShipmentLimits;
import com.warehouse.organisationstructure.tenantconfiguration.domain.vo.ShipmentNotificationConfiguration;
import com.warehouse.organisationstructure.tenantconfiguration.domain.vo.ShipmentValidationConfiguration;
import com.warehouse.organisationstructure.tenantconfiguration.domain.vo.ShipmentWorkflowConfiguration;
import com.warehouse.organisationstructure.tenantconfiguration.domain.enumeration.TrackingNumberDateFormat;
import com.warehouse.organisationstructure.tenantconfiguration.domain.vo.TrackingNumberRule;
import com.warehouse.organisationstructure.tenantconfiguration.domain.enumeration.TrackingNumberSource;

public final class TenantTestFixtures {

    public static final TenantId TENANT_ID = TenantId.of(10001L);
    public static final UserId REGISTERING_USER_ID = new UserId(2100L);
    public static final TaxId TAX_ID = TaxId.of("5250001122");
    public static final Instant CREATED_AT = Instant.parse("2026-07-18T10:15:30Z");
    public static final Instant UPDATED_AT = Instant.parse("2026-07-18T11:15:30Z");
    public static final LocalDate CONTRACT_START = LocalDate.of(2026, 1, 1);
    public static final LocalDate CONTRACT_END = LocalDate.of(2027, 1, 1);
    public static final LocalDate FOUNDED_DATE = LocalDate.of(2020, 5, 12);

    private TenantTestFixtures() {
    }

    public static Tenant tenant() {
        return tenant(TENANT_ID);
    }

    public static Tenant tenant(final TenantId tenantId) {
        return Tenant.rehydrate(new TenantState(
                tenantId,
                REGISTERING_USER_ID,
                details(),
                provisioningDetails(),
                TenantStatus.ACTIVE,
                CREATED_AT,
                UPDATED_AT
        ));
    }

    public static TenantDetails details() {
        return new TenantDetails(
                TAX_ID,
                true,
                true,
                false,
                "+48123123123",
                "ops@example.com",
                "Example Logistics",
                CONTRACT_START,
                CONTRACT_END,
                FOUNDED_DATE
        );
    }

    public static TenantConfiguration configuration() {
        return new TenantConfiguration(
                EnumSet.of(
                        Feature.DOMESTIC_SHIPPING,
                        Feature.INTERNATIONAL_SHIPPING,
                        Feature.EXPRESS_SHIPPING,
                        Feature.CASH_ON_DELIVERY,
                        Feature.PARCEL_LOCKERS,
                        Feature.HOME_DELIVERY,
                        Feature.SATURDAY_DELIVERY,
                        Feature.RETURN_SHIPMENTS,
                        Feature.TRACKING,
                        Feature.INSURANCE
                ),
                shipmentConfiguration(),
                new DeliveryTimeConfiguration(
                        1,
                        4,
                        1,
                        8,
                        7
                )
        );
    }

    public static TenantConfiguration updatedConfiguration() {
        return new TenantConfiguration(
                EnumSet.of(
                        Feature.DOMESTIC_SHIPPING,
                        Feature.PICKUP_POINTS,
                        Feature.HOME_DELIVERY,
                        Feature.RETURN_SHIPMENTS,
                        Feature.TRACKING
                ),
                updatedShipmentConfiguration(),
                new DeliveryTimeConfiguration(
                        2,
                        5,
                        2,
                        0,
                        10
                )
        );
    }

    public static ShipmentConfiguration shipmentConfiguration() {
        return new ShipmentConfiguration(
                new ShipmentValidationConfiguration(
                        true,
                        false,
                        true
                ),
                new ShipmentLabelConfiguration(
                        false,
                        false,
                        false,
                        LabelFormat.PDF_A6
                ),
                new ShipmentLimits(
                        31.5,
                        0.2,
                        120.0,
                        80.0,
                        60.0,
                        5000.0,
                        false
                ),
                new ShipmentWorkflowConfiguration(
                        DefaultShipmentStatus.CREATED,
                        ServiceLevel.STANDARD,
                        false,
                        true,
                        false,
                        30,
                        "16:00"
                ),
                new TrackingNumberRule(
                        "MGR",
                        "-",
                        TrackingNumberSource.SEQUENCE,
                        8,
                        true,
                        TrackingNumberDateFormat.YYYYMMDD,
                        true
                ),
                new ShipmentNotificationConfiguration(
                        true,
                        true,
                        true,
                        true,
                        NotificationChannel.SMS
                )
        );
    }

    public static ShipmentConfiguration updatedShipmentConfiguration() {
        return new ShipmentConfiguration(
                new ShipmentValidationConfiguration(
                        false,
                        true,
                        false
                ),
                new ShipmentLabelConfiguration(
                        true,
                        true,
                        true,
                        LabelFormat.ZPL
                ),
                new ShipmentLimits(
                        20.0,
                        1.0,
                        90.0,
                        60.0,
                        40.0,
                        2500.0,
                        true
                ),
                new ShipmentWorkflowConfiguration(
                        DefaultShipmentStatus.PREPARED,
                        ServiceLevel.EXPRESS,
                        true,
                        false,
                        true,
                        45,
                        "15:00"
                ),
                new TrackingNumberRule(
                        "CLIENT",
                        "/",
                        TrackingNumberSource.SHIPMENT_ID,
                        10,
                        false,
                        TrackingNumberDateFormat.YYMMDD,
                        false
                ),
                new ShipmentNotificationConfiguration(
                        true,
                        false,
                        true,
                        false,
                        NotificationChannel.BOTH
                )
        );
    }

    public static TenantProvisioningDetails provisioningDetails() {
        return new TenantProvisioningDetails(
                "Jan",
                "Kowalski",
                "j.kowalski",
                "secret",
                "pl",
                "jan.kowalski@example.com",
                geocodingConfiguration(),
                new TenantProvisioningDetails.FirstDepartment(
                        "WRO-1",
                        "Wroclaw",
                        "Robotnicza 1",
                        "50-001",
                        "PL",
                        "8-16",
                        "WAREHOUSE"
                )
        );
    }

    public static TenantGeocodingConfiguration geocodingConfiguration() {
        return new TenantGeocodingConfiguration(
                null,
                null,
                "position-stack-api-key",
                null,
                null,
                null,
                true,
                GeocodingProvider.POSITION_STACK
        );
    }

    public static CreateTenantCommand createCommand() {
        final TenantProvisioningDetails details = provisioningDetails();
        final TenantProvisioningDetails.FirstDepartment department = details.firstDepartment();
        return new CreateTenantCommand(
                details.userFirstName(),
                details.userLastName(),
                details.username(),
                details.password(),
                details.language(),
                details.email(),
                TAX_ID,
                true,
                true,
                false,
                "+48123123123",
                "ops@example.com",
                "Example Logistics",
                CONTRACT_START,
                CONTRACT_END,
                FOUNDED_DATE,
                configuration(),
                details.geocodingConfiguration(),
                new CreateTenantCommand.FirstDepartment(
                        department.departmentCode(),
                        department.city(),
                        department.street(),
                        department.postalCode(),
                        department.countryCode(),
                        department.openingHours(),
                        department.departmentType()
                )
        );
    }

    public static CreateTenantCommand createCommand(final TenantGeocodingConfiguration geocodingConfiguration,
                                                      final CreateTenantCommand.FirstDepartment firstDepartment) {
        final CreateTenantCommand source = createCommand();
        return new CreateTenantCommand(source.userFirstName(), source.userLastName(), source.username(),
                source.password(), source.language(), source.email(), source.taxId(), source.supportsLockers(),
                source.supportsInternationalShipping(), source.supportsCashOnDelivery(), source.contactPhone(),
                source.contactEmail(), source.companyName(), source.contractStartDate(), source.contractEndDate(),
                source.foundedDate(), source.configuration(), geocodingConfiguration, firstDepartment);
    }

    public static UpdateTenantCommand updateCommand() {
        return new UpdateTenantCommand(
                TaxId.of("5259998877"),
                false,
                false,
                false,
                "+48999111222",
                "support@example.com",
                "Updated Logistics",
                LocalDate.of(2026, 2, 1),
                LocalDate.of(2028, 2, 1),
                LocalDate.of(2019, 2, 2),
                updatedConfiguration(),
                TenantStatus.SUSPENDED
        );
    }

    public static TenantConfigurationDto configurationDto() {
        return new TenantConfigurationDto(
                EnumSet.of(
                        Feature.DOMESTIC_SHIPPING,
                        Feature.INTERNATIONAL_SHIPPING,
                        Feature.EXPRESS_SHIPPING,
                        Feature.CASH_ON_DELIVERY,
                        Feature.PARCEL_LOCKERS,
                        Feature.HOME_DELIVERY,
                        Feature.SATURDAY_DELIVERY,
                        Feature.RETURN_SHIPMENTS,
                        Feature.TRACKING,
                        Feature.INSURANCE
                ),
                shipmentConfigurationDto(),
                new DeliveryTimeConfigurationDto(
                        1,
                        4,
                        1,
                        8,
                        7
                )
        );
    }

    public static ShipmentConfigurationDto shipmentConfigurationDto() {
        return new ShipmentConfigurationDto(
                new ShipmentValidationConfigurationDto(
                        true,
                        false,
                        true
                ),
                new ShipmentLabelConfigurationDto(
                        false,
                        false,
                        false,
                        ShipmentLabelFormatDto.PDF_A6
                ),
                new ShipmentLimitsDto(
                        31.5,
                        0.2,
                        120.0,
                        80.0,
                        60.0,
                        5000.0,
                        false
                ),
                new ShipmentWorkflowConfigurationDto(
                        DefaultShipmentStatusDto.CREATED,
                        ShipmentServiceLevelDto.STANDARD,
                        false,
                        true,
                        false,
                        30,
                        "16:00"
                ),
                new TrackingNumberRuleDto(
                        "MGR",
                        "-",
                        TrackingNumberSourceDto.SEQUENCE,
                        8,
                        true,
                        TrackingNumberDateFormatDto.YYYYMMDD,
                        true
                ),
                new ShipmentNotificationConfigurationDto(
                        true,
                        true,
                        true,
                        true,
                        ShipmentNotificationChannelDto.SMS
                ),
                new ShipmentDeliveryConfigurationDto(false, ProofOfDeliveryModeDto.SIGNATURE, 2, false, false, true),
                new ShipmentReturnConfigurationDto(true, 14, true, 7, false),
                new ShipmentPaymentConfigurationDto(true, new BigDecimal("5000.00"), CashOnDeliveryPaymentMethodDto.BOTH, new BigDecimal("0.00"), 72, false),
                new ShipmentSlaConfigurationDto(96, 48, 24, 24, true, false),
                new ShipmentDataRetentionConfigurationDto(365, 90, 180)
        );
    }

    public static CreateTenantApiRequest createApiRequest() {
        final TenantProvisioningDetails details = provisioningDetails();
        final TenantProvisioningDetails.FirstDepartment department = details.firstDepartment();
        return new CreateTenantApiRequest(
                details.userFirstName(),
                details.userLastName(),
                details.username(),
                details.password(),
                details.language(),
                details.email(),
                TAX_ID.value(),
                true,
                true,
                false,
                "+48123123123",
                "ops@example.com",
                "Example Logistics",
                CONTRACT_START,
                CONTRACT_END,
                FOUNDED_DATE,
                configurationDto(),
                new TenantGeocodingConfigurationDto(
                        details.geocodingConfiguration().apiUserName(),
                        details.geocodingConfiguration().apiPassword(),
                        details.geocodingConfiguration().apiKey(),
                        details.geocodingConfiguration().clientNumber(),
                        details.geocodingConfiguration().accessToken(),
                        details.geocodingConfiguration().refreshToken(),
                        details.geocodingConfiguration().enabled(),
                        details.geocodingConfiguration().provider()
                ),
                new FirstDepartmentDto(
                        department.departmentCode(),
                        department.city(),
                        department.street(),
                        department.postalCode(),
                        department.countryCode(),
                        department.openingHours(),
                        department.departmentType()
                )
        );
    }

    public static UpdateTenantApiRequest updateApiRequest() {
        return new UpdateTenantApiRequest(
                "5259998877",
                false,
                false,
                false,
                "+48999111222",
                "support@example.com",
                "Updated Logistics",
                LocalDate.of(2026, 2, 1),
                LocalDate.of(2028, 2, 1),
                LocalDate.of(2019, 2, 2),
                configurationDto(),
                TenantStatusDto.SUSPENDED
        );
    }
}
