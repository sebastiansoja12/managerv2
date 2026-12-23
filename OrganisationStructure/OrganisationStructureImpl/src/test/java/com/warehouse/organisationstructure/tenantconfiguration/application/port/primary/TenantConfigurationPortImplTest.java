package com.warehouse.organisationstructure.tenantconfiguration.application.port.primary;

import com.warehouse.auth.CurrentTenantService;
import com.warehouse.auth.CurrentUserApiService;
import com.warehouse.organisationstructure.tenantconfiguration.application.service.CurrentShipmentConfigurationUpdater;
import com.warehouse.organisationstructure.TenantTestFixtures;
import com.warehouse.organisationstructure.tenantconfiguration.domain.enumeration.CurrencyCode;
import com.warehouse.organisationstructure.tenantconfiguration.domain.enumeration.DuplicateScanPolicy;
import com.warehouse.organisationstructure.tenantconfiguration.domain.vo.FleetConfiguration;
import com.warehouse.organisationstructure.tenantconfiguration.domain.enumeration.LengthUnit;
import com.warehouse.organisationstructure.tenantconfiguration.domain.enumeration.DefaultPickupPointType;
import com.warehouse.organisationstructure.tenantconfiguration.domain.vo.TenantConfiguration;
import com.warehouse.organisationstructure.tenantconfiguration.domain.vo.PickupPointConfiguration;
import com.warehouse.organisationstructure.tenantconfiguration.domain.vo.RegionalConfiguration;
import com.warehouse.organisationstructure.tenantconfiguration.domain.enumeration.RegionalDateFormat;
import com.warehouse.organisationstructure.tenantconfiguration.domain.enumeration.ScanErrorFeedback;
import com.warehouse.organisationstructure.tenantconfiguration.domain.vo.SortingConfiguration;
import com.warehouse.organisationstructure.tenantconfiguration.domain.enumeration.UnresolvedDestinationPolicy;
import com.warehouse.organisationstructure.tenantconfiguration.domain.enumeration.WeightUnit;
import com.warehouse.organisationstructure.tenantconfiguration.domain.vo.ShipmentConfiguration;
import com.warehouse.organisationstructure.tenantconfiguration.domain.vo.ShipmentLimits;
import com.warehouse.organisationstructure.tenantconfiguration.domain.vo.ShipmentPaymentConfiguration;
import com.warehouse.organisationstructure.tenantconfiguration.domain.enumeration.NotificationChannel;
import com.warehouse.organisationstructure.tenantconfiguration.domain.vo.ShipmentNotificationConfiguration;
import com.warehouse.organisationstructure.tenantconfiguration.application.service.TenantConfigurationService;
import com.warehouse.organisationstructure.tenantconfiguration.application.port.secondary.DepartmentConfigurationOverrideRepository;
import com.warehouse.organisationstructure.tenantconfiguration.domain.model.DepartmentConfigurationOverride;
import com.warehouse.organisationstructure.tenantconfiguration.domain.vo.DepartmentConfigurations;
import com.warehouse.commonassets.identificator.DepartmentId;
import com.warehouse.organisationstructure.tenantconfiguration.domain.exception.DepartmentConfigurationAccessDeniedException;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class TenantConfigurationPortImplTest {

    @Mock
    private TenantConfigurationService tenantConfigurationService;

    @Mock
    private CurrentTenantService currentTenantService;

    @Mock
    private DepartmentConfigurationOverrideRepository departmentConfigurationOverrideRepository;

    @Mock
    private CurrentUserApiService currentUserApiService;

    @Test
    void shouldGetConfigurationForCurrentTenant() {
        final TenantConfiguration expectedConfiguration = TenantTestFixtures.configuration();
        when(currentTenantService.getCurrentTenantId()).thenReturn(TenantTestFixtures.TENANT_ID);
        when(tenantConfigurationService.getByTenantId(TenantTestFixtures.TENANT_ID))
                .thenReturn(Optional.of(expectedConfiguration));
        final TenantConfigurationPort tenantConfigurationPort =
                new TenantConfigurationPortImpl(tenantConfigurationService, currentTenantService,
                        departmentConfigurationOverrideRepository,
                currentUserApiService, new CurrentShipmentConfigurationUpdater(tenantConfigurationService, currentTenantService));

        final Optional<TenantConfiguration> configuration = tenantConfigurationPort.getCurrent();

        assertEquals(Optional.of(expectedConfiguration), configuration);
        verify(currentTenantService).getCurrentTenantId();
        verify(tenantConfigurationService).getByTenantId(TenantTestFixtures.TENANT_ID);
    }

    @Test
    void shouldReturnEmptyWhenCurrentTenantHasNoConfiguration() {
        when(currentTenantService.getCurrentTenantId()).thenReturn(TenantTestFixtures.TENANT_ID);
        when(tenantConfigurationService.getByTenantId(TenantTestFixtures.TENANT_ID))
                .thenReturn(Optional.empty());
        final TenantConfigurationPort tenantConfigurationPort =
                new TenantConfigurationPortImpl(tenantConfigurationService, currentTenantService,
                        departmentConfigurationOverrideRepository,
                currentUserApiService, new CurrentShipmentConfigurationUpdater(tenantConfigurationService, currentTenantService));

        final Optional<TenantConfiguration> configuration = tenantConfigurationPort.getCurrent();

        assertTrue(configuration.isEmpty());
        verify(tenantConfigurationService).getByTenantId(TenantTestFixtures.TENANT_ID);
    }

    @Test
    void shouldReturnEmptyWhenCurrentUserHasNoTenant() {
        final TenantConfigurationPort tenantConfigurationPort =
                new TenantConfigurationPortImpl(tenantConfigurationService, currentTenantService,
                        departmentConfigurationOverrideRepository,
                currentUserApiService, new CurrentShipmentConfigurationUpdater(tenantConfigurationService, currentTenantService));

        final Optional<TenantConfiguration> configuration = tenantConfigurationPort.getCurrent();

        assertTrue(configuration.isEmpty());
    }

    @Test
    void shouldGetNotificationConfigurationForGivenTenantWithoutSecurityContext() {
        final TenantConfiguration configuration = TenantTestFixtures.configuration();
        when(tenantConfigurationService.getByTenantId(TenantTestFixtures.TENANT_ID))
                .thenReturn(Optional.of(configuration));
        final TenantConfigurationPort tenantConfigurationPort =
                new TenantConfigurationPortImpl(tenantConfigurationService, currentTenantService,
                        departmentConfigurationOverrideRepository,
                currentUserApiService, new CurrentShipmentConfigurationUpdater(tenantConfigurationService, currentTenantService));

        final ShipmentNotificationConfiguration notificationConfiguration =
                tenantConfigurationPort.getShipmentNotificationConfiguration(TenantTestFixtures.TENANT_ID);

        assertEquals(configuration.getShipmentConfiguration().getNotificationConfiguration(), notificationConfiguration);
        verifyNoInteractions(currentTenantService);
    }

    @Test
    void shouldFallBackToDefaultNotificationConfigurationWhenTenantHasNoConfiguration() {
        when(tenantConfigurationService.getByTenantId(TenantTestFixtures.TENANT_ID))
                .thenReturn(Optional.empty());
        final TenantConfigurationPort tenantConfigurationPort =
                new TenantConfigurationPortImpl(tenantConfigurationService, currentTenantService,
                        departmentConfigurationOverrideRepository,
                currentUserApiService, new CurrentShipmentConfigurationUpdater(tenantConfigurationService, currentTenantService));

        final ShipmentNotificationConfiguration notificationConfiguration =
                tenantConfigurationPort.getShipmentNotificationConfiguration(TenantTestFixtures.TENANT_ID);

        assertEquals(NotificationChannel.SMS, notificationConfiguration.getNotificationChannel());
        assertTrue(notificationConfiguration.isNotifyRecipientOnCreated());
    }

    @Test
    void shouldUpdateOnlyShipmentLimitsOfCurrentTenant() {
        final TenantConfiguration configuration = TenantTestFixtures.configuration();
        final ShipmentConfiguration currentShipmentConfiguration = configuration.getShipmentConfiguration();
        final ShipmentLimits shipmentLimits = new ShipmentLimits(10.0, 0.0, 50.0, 40.0, 30.0, 0.0, true);
        when(currentTenantService.getCurrentTenantId()).thenReturn(TenantTestFixtures.TENANT_ID);
        when(tenantConfigurationService.getByTenantId(TenantTestFixtures.TENANT_ID))
                .thenReturn(Optional.of(configuration));
        when(tenantConfigurationService.create(any(), any()))
                .thenAnswer(invocation -> invocation.getArgument(1));
        final TenantConfigurationPort tenantConfigurationPort =
                new TenantConfigurationPortImpl(tenantConfigurationService, currentTenantService,
                        departmentConfigurationOverrideRepository,
                currentUserApiService, new CurrentShipmentConfigurationUpdater(tenantConfigurationService, currentTenantService));

        final ShipmentConfiguration shipmentConfiguration =
                tenantConfigurationPort.updateCurrentShipmentLimits(shipmentLimits);

        assertSame(shipmentLimits, shipmentConfiguration.getShipmentLimits());
        assertSame(currentShipmentConfiguration.getValidationConfiguration(),
                shipmentConfiguration.getValidationConfiguration());
        assertSame(currentShipmentConfiguration.getLabelConfiguration(), shipmentConfiguration.getLabelConfiguration());
        assertSame(currentShipmentConfiguration.getTrackingNumberRule(), shipmentConfiguration.getTrackingNumberRule());
        assertSame(currentShipmentConfiguration.getNotificationConfiguration(),
                shipmentConfiguration.getNotificationConfiguration());
    }

    @Test
    void shouldCreateTenantConfiguration() {
        final TenantConfiguration configuration = TenantTestFixtures.configuration();
        final TenantConfigurationPort tenantConfigurationPort =
                new TenantConfigurationPortImpl(tenantConfigurationService, currentTenantService,
                        departmentConfigurationOverrideRepository,
                currentUserApiService, new CurrentShipmentConfigurationUpdater(tenantConfigurationService, currentTenantService));

        tenantConfigurationPort.create(TenantTestFixtures.TENANT_ID, configuration);

        verify(tenantConfigurationService).create(TenantTestFixtures.TENANT_ID, configuration);
    }

    @Test
    void shouldUpdateShipmentConfigurationForCurrentTenant() {
        final TenantConfiguration currentConfiguration = TenantTestFixtures.configuration();
        final TenantConfiguration updatedConfiguration = new TenantConfiguration(
                currentConfiguration.getFeatures(),
                TenantTestFixtures.updatedShipmentConfiguration(),
                currentConfiguration.getDeliveryTimeConfiguration()
        );
        when(currentTenantService.getCurrentTenantId()).thenReturn(TenantTestFixtures.TENANT_ID);
        when(tenantConfigurationService.getByTenantId(TenantTestFixtures.TENANT_ID))
                .thenReturn(Optional.of(currentConfiguration));
        when(tenantConfigurationService.create(
                org.mockito.ArgumentMatchers.eq(TenantTestFixtures.TENANT_ID),
                any(TenantConfiguration.class)
        )).thenAnswer(invocation -> invocation.getArgument(1));
        final TenantConfigurationPort tenantConfigurationPort =
                new TenantConfigurationPortImpl(tenantConfigurationService, currentTenantService,
                        departmentConfigurationOverrideRepository,
                currentUserApiService, new CurrentShipmentConfigurationUpdater(tenantConfigurationService, currentTenantService));

        final TenantConfiguration result =
                tenantConfigurationPort.updateCurrentShipmentConfiguration(
                        TenantTestFixtures.updatedShipmentConfiguration());

        final ArgumentCaptor<TenantConfiguration> configurationCaptor =
                ArgumentCaptor.forClass(TenantConfiguration.class);
        verify(tenantConfigurationService).create(
                org.mockito.ArgumentMatchers.eq(TenantTestFixtures.TENANT_ID),
                configurationCaptor.capture()
        );
        assertEquals(result, configurationCaptor.getValue());
        assertEquals(
                updatedConfiguration.getFeatures(),
                configurationCaptor.getValue().getFeatures()
        );
        assertEquals(
                updatedConfiguration.getShipmentLimits().getMaxWeight(),
                configurationCaptor.getValue().getShipmentLimits().getMaxWeight()
        );
        assertEquals(
                updatedConfiguration.getDeliveryTimeConfiguration(),
                configurationCaptor.getValue().getDeliveryTimeConfiguration()
        );
    }

    @Test
    void shouldKeepPaymentsEnabledWhenTenantReplacesShipmentConfiguration() {
        final TenantConfiguration currentConfiguration = TenantTestFixtures.configuration().withShipmentConfiguration(
                TenantTestFixtures.configuration().getShipmentConfiguration().withPaymentsEnabled(true));
        when(currentTenantService.getCurrentTenantId()).thenReturn(TenantTestFixtures.TENANT_ID);
        when(tenantConfigurationService.getByTenantId(TenantTestFixtures.TENANT_ID))
                .thenReturn(Optional.of(currentConfiguration));
        when(tenantConfigurationService.create(any(), any())).thenAnswer(invocation -> invocation.getArgument(1));
        final TenantConfigurationPort tenantConfigurationPort =
                new TenantConfigurationPortImpl(tenantConfigurationService, currentTenantService,
                        departmentConfigurationOverrideRepository, currentUserApiService, new CurrentShipmentConfigurationUpdater(tenantConfigurationService, currentTenantService));

        final TenantConfiguration result = tenantConfigurationPort.updateCurrentShipmentConfiguration(
                TenantTestFixtures.updatedShipmentConfiguration().withPaymentsEnabled(false));

        assertTrue(result.getShipmentConfiguration().isPaymentsEnabled());
    }

    @Test
    void shouldKeepPaymentsEnabledWhenTenantUpdatesPaymentSection() {
        final TenantConfiguration currentConfiguration = TenantTestFixtures.configuration().withShipmentConfiguration(
                TenantTestFixtures.configuration().getShipmentConfiguration().withPaymentsEnabled(true));
        when(currentTenantService.getCurrentTenantId()).thenReturn(TenantTestFixtures.TENANT_ID);
        when(tenantConfigurationService.getByTenantId(TenantTestFixtures.TENANT_ID))
                .thenReturn(Optional.of(currentConfiguration));
        when(tenantConfigurationService.create(any(), any())).thenAnswer(invocation -> invocation.getArgument(1));
        final TenantConfigurationPort tenantConfigurationPort =
                new TenantConfigurationPortImpl(tenantConfigurationService, currentTenantService,
                        departmentConfigurationOverrideRepository, currentUserApiService, new CurrentShipmentConfigurationUpdater(tenantConfigurationService, currentTenantService));

        final ShipmentConfiguration result = tenantConfigurationPort.updateCurrentShipmentPaymentConfiguration(
                ShipmentPaymentConfiguration.defaultConfiguration());

        assertTrue(result.isPaymentsEnabled());
    }

    @Test
    void shouldSwitchPaymentsOfCurrentTenant() {
        when(currentTenantService.getCurrentTenantId()).thenReturn(TenantTestFixtures.TENANT_ID);
        when(tenantConfigurationService.getByTenantId(TenantTestFixtures.TENANT_ID))
                .thenReturn(Optional.of(TenantTestFixtures.configuration()));
        when(tenantConfigurationService.create(any(), any())).thenAnswer(invocation -> invocation.getArgument(1));
        final TenantConfigurationPort tenantConfigurationPort =
                new TenantConfigurationPortImpl(tenantConfigurationService, currentTenantService,
                        departmentConfigurationOverrideRepository, currentUserApiService, new CurrentShipmentConfigurationUpdater(tenantConfigurationService, currentTenantService));

        final ShipmentConfiguration result = tenantConfigurationPort.updateCurrentPaymentsEnabled(true);

        assertTrue(result.isPaymentsEnabled());
    }

    @Test
    void shouldUpdateRegionalConfigurationAndKeepOtherSections() {
        final TenantConfiguration currentConfiguration = TenantTestFixtures.configuration();
        final RegionalConfiguration regionalConfiguration = new RegionalConfiguration("Europe/Berlin",
                RegionalDateFormat.YYYY_MM_DD, CurrencyCode.EUR, WeightUnit.KG, LengthUnit.CM, "07:00", "15:00",
                true, false);
        when(currentTenantService.getCurrentTenantId()).thenReturn(TenantTestFixtures.TENANT_ID);
        when(tenantConfigurationService.getByTenantId(TenantTestFixtures.TENANT_ID))
                .thenReturn(Optional.of(currentConfiguration));
        when(tenantConfigurationService.create(any(), any()))
                .thenAnswer(invocation -> invocation.getArgument(1));
        final TenantConfigurationPort tenantConfigurationPort =
                new TenantConfigurationPortImpl(tenantConfigurationService, currentTenantService,
                        departmentConfigurationOverrideRepository,
                currentUserApiService, new CurrentShipmentConfigurationUpdater(tenantConfigurationService, currentTenantService));

        final RegionalConfiguration updated =
                tenantConfigurationPort.updateCurrentRegionalConfiguration(regionalConfiguration);

        final ArgumentCaptor<TenantConfiguration> saved = ArgumentCaptor.forClass(TenantConfiguration.class);
        verify(tenantConfigurationService).create(any(), saved.capture());
        assertSame(regionalConfiguration, updated);
        assertSame(currentConfiguration.getShipmentConfiguration(), saved.getValue().getShipmentConfiguration());
    }

    @Test
    void shouldReturnDefaultFleetConfigurationWhenTenantHasNoConfiguration() {
        when(currentTenantService.getCurrentTenantId()).thenReturn(TenantTestFixtures.TENANT_ID);
        when(tenantConfigurationService.getByTenantId(TenantTestFixtures.TENANT_ID))
                .thenReturn(Optional.empty());
        final TenantConfigurationPort tenantConfigurationPort =
                new TenantConfigurationPortImpl(tenantConfigurationService, currentTenantService,
                        departmentConfigurationOverrideRepository,
                currentUserApiService, new CurrentShipmentConfigurationUpdater(tenantConfigurationService, currentTenantService));

        final FleetConfiguration configuration = tenantConfigurationPort.getCurrentFleetConfiguration();

        assertEquals(FleetConfiguration.defaultConfiguration().getMaxDriverShiftHours(),
                configuration.getMaxDriverShiftHours());
    }

    @Test
    void shouldUpdateSortingConfigurationAndKeepOtherSections() {
        final TenantConfiguration currentConfiguration = TenantTestFixtures.configuration();
        final SortingConfiguration sortingConfiguration = new SortingConfiguration(true, true, false,
                DuplicateScanPolicy.BLOCK, UnresolvedDestinationPolicy.ROUTE_TO_EXCEPTION_RAMP, "R-01", true,
                ScanErrorFeedback.SOUND, 6);
        when(currentTenantService.getCurrentTenantId()).thenReturn(TenantTestFixtures.TENANT_ID);
        when(tenantConfigurationService.getByTenantId(TenantTestFixtures.TENANT_ID))
                .thenReturn(Optional.of(currentConfiguration));
        when(tenantConfigurationService.create(any(), any()))
                .thenAnswer(invocation -> invocation.getArgument(1));
        final TenantConfigurationPort tenantConfigurationPort =
                new TenantConfigurationPortImpl(tenantConfigurationService, currentTenantService,
                        departmentConfigurationOverrideRepository,
                currentUserApiService, new CurrentShipmentConfigurationUpdater(tenantConfigurationService, currentTenantService));

        final SortingConfiguration updated =
                tenantConfigurationPort.updateCurrentSortingConfiguration(sortingConfiguration);

        final ArgumentCaptor<TenantConfiguration> saved = ArgumentCaptor.forClass(TenantConfiguration.class);
        verify(tenantConfigurationService).create(any(), saved.capture());
        assertSame(sortingConfiguration, updated);
        assertSame(currentConfiguration.getShipmentConfiguration(), saved.getValue().getShipmentConfiguration());
    }

    @Test
    void shouldReturnDefaultPickupPointConfigurationWhenTenantHasNoConfiguration() {
        when(currentTenantService.getCurrentTenantId()).thenReturn(TenantTestFixtures.TENANT_ID);
        when(tenantConfigurationService.getByTenantId(TenantTestFixtures.TENANT_ID))
                .thenReturn(Optional.empty());
        final TenantConfigurationPort tenantConfigurationPort =
                new TenantConfigurationPortImpl(tenantConfigurationService, currentTenantService,
                        departmentConfigurationOverrideRepository,
                currentUserApiService, new CurrentShipmentConfigurationUpdater(tenantConfigurationService, currentTenantService));

        final PickupPointConfiguration configuration = tenantConfigurationPort.getCurrentPickupPointConfiguration();

        assertEquals(6, configuration.getCollectionPolicy().getPickupCodeLength());
        assertEquals(DefaultPickupPointType.SERVICE_POINT, configuration.getDefaultsPolicy().getDefaultType());
    }

    @Test
    void shouldResolveEffectiveConfigurationPerDepartment() {
        when(currentTenantService.getCurrentTenantId()).thenReturn(TenantTestFixtures.TENANT_ID);
        when(tenantConfigurationService.getByTenantId(TenantTestFixtures.TENANT_ID))
                .thenReturn(Optional.empty());
        final DepartmentId overriddenDepartment = new DepartmentId(1L);
        final DepartmentConfigurationOverride override = new DepartmentConfigurationOverride(overriddenDepartment,
                null, null, true, null, null, null, null, null, null, null, null, null, null, null, null, null, null,
                300, null, null, null, null);
        when(departmentConfigurationOverrideRepository.findAll()).thenReturn(List.of(override));
        final TenantConfigurationPort tenantConfigurationPort = new TenantConfigurationPortImpl(
                tenantConfigurationService, currentTenantService, departmentConfigurationOverrideRepository,
                currentUserApiService, new CurrentShipmentConfigurationUpdater(tenantConfigurationService, currentTenantService));

        final DepartmentConfigurations configurations = tenantConfigurationPort.getDepartmentConfigurations();

        assertTrue(configurations.forDepartment(overriddenDepartment).isPreventDepartmentDeletion());
        assertEquals(300, configurations.forDepartment(overriddenDepartment).getCapacityPolicy()
                .getDefaultDailyCapacity());
        assertFalse(configurations.forDepartment(new DepartmentId(2L)).isPreventDepartmentDeletion());
        assertEquals(1000, configurations.forDepartment(new DepartmentId(2L)).getCapacityPolicy()
                .getDefaultDailyCapacity());
    }

    @Test
    void shouldDeleteOverrideWhenEveryValueIsInherited() {
        final DepartmentId departmentId = new DepartmentId(1L);
        when(currentUserApiService.canAccessDepartment(departmentId)).thenReturn(true);
        final TenantConfigurationPort tenantConfigurationPort = new TenantConfigurationPortImpl(
                tenantConfigurationService, currentTenantService, departmentConfigurationOverrideRepository,
                currentUserApiService, new CurrentShipmentConfigurationUpdater(tenantConfigurationService, currentTenantService));

        tenantConfigurationPort.updateDepartmentConfigurationOverride(DepartmentConfigurationOverride.empty(departmentId));

        verify(departmentConfigurationOverrideRepository).delete(departmentId);
        verify(departmentConfigurationOverrideRepository, never()).save(any());
    }

    @Test
    void shouldRejectOverrideOfDepartmentOutsideCurrentUserScope() {
        final DepartmentId departmentId = new DepartmentId(2L);
        when(currentUserApiService.canAccessDepartment(departmentId)).thenReturn(false);
        final TenantConfigurationPort tenantConfigurationPort = new TenantConfigurationPortImpl(
                tenantConfigurationService, currentTenantService, departmentConfigurationOverrideRepository,
                currentUserApiService, new CurrentShipmentConfigurationUpdater(tenantConfigurationService, currentTenantService));

        assertThrows(DepartmentConfigurationAccessDeniedException.class, () -> tenantConfigurationPort
                .updateDepartmentConfigurationOverride(DepartmentConfigurationOverride.empty(departmentId)));

        verifyNoInteractions(departmentConfigurationOverrideRepository);
    }
}
