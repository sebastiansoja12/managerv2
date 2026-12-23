package com.warehouse.platformadministration.configuration;

import com.warehouse.infrastructure.GeocodingApiService;
import com.warehouse.shipment.infrastructure.ShipmentApiService;
import com.warehouse.terminal.DeviceApiService;
import com.warehouse.platformadministration.application.port.primary.TenantDataPort;
import com.warehouse.platformadministration.application.port.primary.TenantDataPortImpl;
import com.warehouse.platformadministration.application.port.primary.TenantDevicePort;
import com.warehouse.platformadministration.application.port.primary.TenantDevicePortImpl;
import com.warehouse.platformadministration.application.port.primary.TenantOnboardingPort;
import com.warehouse.platformadministration.application.port.primary.TenantOnboardingPortImpl;
import com.warehouse.platformadministration.application.port.secondary.TenantCourierServicePort;
import com.warehouse.platformadministration.application.port.secondary.TenantDataErasureRepository;
import com.warehouse.platformadministration.application.port.secondary.TenantDepartmentServicePort;
import com.warehouse.platformadministration.application.port.secondary.TenantDeviceServicePort;
import com.warehouse.platformadministration.application.port.secondary.TenantGeocodingServicePort;
import com.warehouse.platformadministration.application.port.secondary.TenantServicePort;
import com.warehouse.platformadministration.application.port.secondary.TenantSessionServicePort;
import com.warehouse.platformadministration.application.port.secondary.TenantShipmentServicePort;
import com.warehouse.platformadministration.application.port.secondary.TenantShipmentSettingsServicePort;
import com.warehouse.platformadministration.application.port.secondary.TenantUserServicePort;
import com.warehouse.platformadministration.application.port.secondary.PlatformActorServicePort;
import com.warehouse.platformadministration.application.port.secondary.PlatformAuditRepository;
import com.warehouse.platformadministration.infrastructure.adapter.secondary.TenantDataErasureReadRepository;
import com.warehouse.platformadministration.infrastructure.adapter.secondary.TenantDataErasureRepositoryImpl;
import com.warehouse.platformadministration.infrastructure.adapter.secondary.TenantDeviceServiceAdapter;
import com.warehouse.platformadministration.infrastructure.adapter.secondary.TenantGeocodingServiceAdapter;
import com.warehouse.platformadministration.infrastructure.adapter.secondary.TenantScopeExecutor;
import com.warehouse.platformadministration.infrastructure.adapter.secondary.TenantShipmentServiceAdapter;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.time.Clock;

@Configuration
public class PlatformOperationsConfiguration {

    @Bean("platformAdministration.tenantDeviceServicePort")
    public TenantDeviceServicePort tenantDeviceServicePort(final DeviceApiService deviceApiService,
                                                               final TenantScopeExecutor tenantScopeExecutor) {
        return new TenantDeviceServiceAdapter(deviceApiService, tenantScopeExecutor);
    }

    @Bean("platformAdministration.tenantGeocodingServicePort")
    public TenantGeocodingServicePort tenantGeocodingServicePort(final GeocodingApiService geocodingApiService,
                                                                     final TenantScopeExecutor tenantScopeExecutor) {
        return new TenantGeocodingServiceAdapter(geocodingApiService, tenantScopeExecutor);
    }

    @Bean("platformAdministration.tenantShipmentServicePort")
    public TenantShipmentServicePort tenantShipmentServicePort(final ShipmentApiService shipmentApiService,
                                                                   final TenantScopeExecutor tenantScopeExecutor) {
        return new TenantShipmentServiceAdapter(shipmentApiService, tenantScopeExecutor);
    }

    @Bean
    public TenantDataErasureRepository tenantDataErasureRepository(
            final TenantDataErasureReadRepository tenantDataErasureReadRepository) {
        return new TenantDataErasureRepositoryImpl(tenantDataErasureReadRepository);
    }

    @Bean
    public TenantOnboardingPort tenantOnboardingPort(
            @Qualifier("platformAdministration.tenantServicePort") final TenantServicePort tenantServicePort,
            final TenantUserServicePort tenantUserServicePort,
            final TenantDepartmentServicePort tenantDepartmentServicePort,
            final TenantCourierServicePort tenantCourierServicePort,
            final TenantGeocodingServicePort tenantGeocodingServicePort,
            final TenantShipmentServicePort tenantShipmentServicePort) {
        return new TenantOnboardingPortImpl(tenantServicePort, tenantUserServicePort,
                tenantDepartmentServicePort, tenantCourierServicePort, tenantGeocodingServicePort,
                tenantShipmentServicePort);
    }

    @Bean
    public TenantDevicePort tenantDevicePort(
            @Qualifier("platformAdministration.tenantServicePort") final TenantServicePort tenantServicePort,
            final TenantDeviceServicePort tenantDeviceServicePort,
            final TenantUserServicePort tenantUserServicePort) {
        return new TenantDevicePortImpl(tenantServicePort, tenantDeviceServicePort, tenantUserServicePort);
    }

    @Bean
    public TenantDataPort tenantDataPort(
            @Qualifier("platformAdministration.tenantServicePort") final TenantServicePort tenantServicePort,
            final TenantUserServicePort tenantUserServicePort,
            final TenantDepartmentServicePort tenantDepartmentServicePort,
            final TenantCourierServicePort tenantCourierServicePort,
            final TenantDeviceServicePort tenantDeviceServicePort,
            final TenantShipmentSettingsServicePort tenantShipmentSettingsServicePort,
            final TenantSessionServicePort tenantSessionServicePort,
            final PlatformAuditRepository platformAuditRepository,
            final TenantDataErasureRepository tenantDataErasureRepository,
            final PlatformActorServicePort platformActorServicePort) {
        return new TenantDataPortImpl(tenantServicePort, tenantUserServicePort, tenantDepartmentServicePort,
                tenantCourierServicePort, tenantDeviceServicePort, tenantShipmentSettingsServicePort,
                tenantSessionServicePort, platformAuditRepository, tenantDataErasureRepository,
                platformActorServicePort, Clock.systemUTC());
    }
}
