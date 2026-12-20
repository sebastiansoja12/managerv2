package com.warehouse.organisationstructure.operatorconfiguration.application.port.primary;

import com.warehouse.auth.CurrentOperatorService;
import com.warehouse.auth.CurrentUserApiService;
import com.warehouse.organisationstructure.operatorconfiguration.application.service.CurrentShipmentConfigurationUpdater;
import com.warehouse.organisationstructure.OperatorTestFixtures;
import com.warehouse.organisationstructure.operatorconfiguration.domain.enumeration.CurrencyCode;
import com.warehouse.organisationstructure.operatorconfiguration.domain.enumeration.DuplicateScanPolicy;
import com.warehouse.organisationstructure.operatorconfiguration.domain.vo.FleetConfiguration;
import com.warehouse.organisationstructure.operatorconfiguration.domain.enumeration.LengthUnit;
import com.warehouse.organisationstructure.operatorconfiguration.domain.enumeration.DefaultPickupPointType;
import com.warehouse.organisationstructure.operatorconfiguration.domain.vo.OperatorConfiguration;
import com.warehouse.organisationstructure.operatorconfiguration.domain.vo.PickupPointConfiguration;
import com.warehouse.organisationstructure.operatorconfiguration.domain.vo.RegionalConfiguration;
import com.warehouse.organisationstructure.operatorconfiguration.domain.enumeration.RegionalDateFormat;
import com.warehouse.organisationstructure.operatorconfiguration.domain.enumeration.ScanErrorFeedback;
import com.warehouse.organisationstructure.operatorconfiguration.domain.vo.SortingConfiguration;
import com.warehouse.organisationstructure.operatorconfiguration.domain.enumeration.UnresolvedDestinationPolicy;
import com.warehouse.organisationstructure.operatorconfiguration.domain.enumeration.WeightUnit;
import com.warehouse.organisationstructure.operatorconfiguration.domain.vo.ShipmentConfiguration;
import com.warehouse.organisationstructure.operatorconfiguration.domain.vo.ShipmentLimits;
import com.warehouse.organisationstructure.operatorconfiguration.domain.vo.ShipmentPaymentConfiguration;
import com.warehouse.organisationstructure.operatorconfiguration.domain.enumeration.NotificationChannel;
import com.warehouse.organisationstructure.operatorconfiguration.domain.vo.ShipmentNotificationConfiguration;
import com.warehouse.organisationstructure.operatorconfiguration.application.service.OperatorConfigurationService;
import com.warehouse.organisationstructure.operatorconfiguration.application.port.secondary.DepartmentConfigurationOverrideRepository;
import com.warehouse.organisationstructure.operatorconfiguration.domain.model.DepartmentConfigurationOverride;
import com.warehouse.organisationstructure.operatorconfiguration.domain.vo.DepartmentConfigurations;
import com.warehouse.commonassets.identificator.DepartmentId;
import com.warehouse.organisationstructure.operatorconfiguration.domain.exception.DepartmentConfigurationAccessDeniedException;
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
class OperatorConfigurationPortImplTest {

    @Mock
    private OperatorConfigurationService operatorConfigurationService;

    @Mock
    private CurrentOperatorService currentOperatorService;

    @Mock
    private DepartmentConfigurationOverrideRepository departmentConfigurationOverrideRepository;

    @Mock
    private CurrentUserApiService currentUserApiService;

    @Test
    void shouldGetConfigurationForCurrentOperator() {
        final OperatorConfiguration expectedConfiguration = OperatorTestFixtures.configuration();
        when(currentOperatorService.getCurrentOperatorId()).thenReturn(OperatorTestFixtures.OPERATOR_ID);
        when(operatorConfigurationService.getByOperatorId(OperatorTestFixtures.OPERATOR_ID))
                .thenReturn(Optional.of(expectedConfiguration));
        final OperatorConfigurationPort operatorConfigurationPort =
                new OperatorConfigurationPortImpl(operatorConfigurationService, currentOperatorService,
                        departmentConfigurationOverrideRepository,
                currentUserApiService, new CurrentShipmentConfigurationUpdater(operatorConfigurationService, currentOperatorService));

        final Optional<OperatorConfiguration> configuration = operatorConfigurationPort.getCurrent();

        assertEquals(Optional.of(expectedConfiguration), configuration);
        verify(currentOperatorService).getCurrentOperatorId();
        verify(operatorConfigurationService).getByOperatorId(OperatorTestFixtures.OPERATOR_ID);
    }

    @Test
    void shouldReturnEmptyWhenCurrentOperatorHasNoConfiguration() {
        when(currentOperatorService.getCurrentOperatorId()).thenReturn(OperatorTestFixtures.OPERATOR_ID);
        when(operatorConfigurationService.getByOperatorId(OperatorTestFixtures.OPERATOR_ID))
                .thenReturn(Optional.empty());
        final OperatorConfigurationPort operatorConfigurationPort =
                new OperatorConfigurationPortImpl(operatorConfigurationService, currentOperatorService,
                        departmentConfigurationOverrideRepository,
                currentUserApiService, new CurrentShipmentConfigurationUpdater(operatorConfigurationService, currentOperatorService));

        final Optional<OperatorConfiguration> configuration = operatorConfigurationPort.getCurrent();

        assertTrue(configuration.isEmpty());
        verify(operatorConfigurationService).getByOperatorId(OperatorTestFixtures.OPERATOR_ID);
    }

    @Test
    void shouldReturnEmptyWhenCurrentUserHasNoOperator() {
        final OperatorConfigurationPort operatorConfigurationPort =
                new OperatorConfigurationPortImpl(operatorConfigurationService, currentOperatorService,
                        departmentConfigurationOverrideRepository,
                currentUserApiService, new CurrentShipmentConfigurationUpdater(operatorConfigurationService, currentOperatorService));

        final Optional<OperatorConfiguration> configuration = operatorConfigurationPort.getCurrent();

        assertTrue(configuration.isEmpty());
    }

    @Test
    void shouldGetNotificationConfigurationForGivenOperatorWithoutSecurityContext() {
        final OperatorConfiguration configuration = OperatorTestFixtures.configuration();
        when(operatorConfigurationService.getByOperatorId(OperatorTestFixtures.OPERATOR_ID))
                .thenReturn(Optional.of(configuration));
        final OperatorConfigurationPort operatorConfigurationPort =
                new OperatorConfigurationPortImpl(operatorConfigurationService, currentOperatorService,
                        departmentConfigurationOverrideRepository,
                currentUserApiService, new CurrentShipmentConfigurationUpdater(operatorConfigurationService, currentOperatorService));

        final ShipmentNotificationConfiguration notificationConfiguration =
                operatorConfigurationPort.getShipmentNotificationConfiguration(OperatorTestFixtures.OPERATOR_ID);

        assertEquals(configuration.getShipmentConfiguration().getNotificationConfiguration(), notificationConfiguration);
        verifyNoInteractions(currentOperatorService);
    }

    @Test
    void shouldFallBackToDefaultNotificationConfigurationWhenOperatorHasNoConfiguration() {
        when(operatorConfigurationService.getByOperatorId(OperatorTestFixtures.OPERATOR_ID))
                .thenReturn(Optional.empty());
        final OperatorConfigurationPort operatorConfigurationPort =
                new OperatorConfigurationPortImpl(operatorConfigurationService, currentOperatorService,
                        departmentConfigurationOverrideRepository,
                currentUserApiService, new CurrentShipmentConfigurationUpdater(operatorConfigurationService, currentOperatorService));

        final ShipmentNotificationConfiguration notificationConfiguration =
                operatorConfigurationPort.getShipmentNotificationConfiguration(OperatorTestFixtures.OPERATOR_ID);

        assertEquals(NotificationChannel.SMS, notificationConfiguration.getNotificationChannel());
        assertTrue(notificationConfiguration.isNotifyRecipientOnCreated());
    }

    @Test
    void shouldUpdateOnlyShipmentLimitsOfCurrentOperator() {
        final OperatorConfiguration configuration = OperatorTestFixtures.configuration();
        final ShipmentConfiguration currentShipmentConfiguration = configuration.getShipmentConfiguration();
        final ShipmentLimits shipmentLimits = new ShipmentLimits(10.0, 0.0, 50.0, 40.0, 30.0, 0.0, true);
        when(currentOperatorService.getCurrentOperatorId()).thenReturn(OperatorTestFixtures.OPERATOR_ID);
        when(operatorConfigurationService.getByOperatorId(OperatorTestFixtures.OPERATOR_ID))
                .thenReturn(Optional.of(configuration));
        when(operatorConfigurationService.create(any(), any()))
                .thenAnswer(invocation -> invocation.getArgument(1));
        final OperatorConfigurationPort operatorConfigurationPort =
                new OperatorConfigurationPortImpl(operatorConfigurationService, currentOperatorService,
                        departmentConfigurationOverrideRepository,
                currentUserApiService, new CurrentShipmentConfigurationUpdater(operatorConfigurationService, currentOperatorService));

        final ShipmentConfiguration shipmentConfiguration =
                operatorConfigurationPort.updateCurrentShipmentLimits(shipmentLimits);

        assertSame(shipmentLimits, shipmentConfiguration.getShipmentLimits());
        assertSame(currentShipmentConfiguration.getValidationConfiguration(),
                shipmentConfiguration.getValidationConfiguration());
        assertSame(currentShipmentConfiguration.getLabelConfiguration(), shipmentConfiguration.getLabelConfiguration());
        assertSame(currentShipmentConfiguration.getTrackingNumberRule(), shipmentConfiguration.getTrackingNumberRule());
        assertSame(currentShipmentConfiguration.getNotificationConfiguration(),
                shipmentConfiguration.getNotificationConfiguration());
    }

    @Test
    void shouldCreateOperatorConfiguration() {
        final OperatorConfiguration configuration = OperatorTestFixtures.configuration();
        final OperatorConfigurationPort operatorConfigurationPort =
                new OperatorConfigurationPortImpl(operatorConfigurationService, currentOperatorService,
                        departmentConfigurationOverrideRepository,
                currentUserApiService, new CurrentShipmentConfigurationUpdater(operatorConfigurationService, currentOperatorService));

        operatorConfigurationPort.create(OperatorTestFixtures.OPERATOR_ID, configuration);

        verify(operatorConfigurationService).create(OperatorTestFixtures.OPERATOR_ID, configuration);
    }

    @Test
    void shouldUpdateShipmentConfigurationForCurrentOperator() {
        final OperatorConfiguration currentConfiguration = OperatorTestFixtures.configuration();
        final OperatorConfiguration updatedConfiguration = new OperatorConfiguration(
                currentConfiguration.getFeatures(),
                OperatorTestFixtures.updatedShipmentConfiguration(),
                currentConfiguration.getDeliveryTimeConfiguration()
        );
        when(currentOperatorService.getCurrentOperatorId()).thenReturn(OperatorTestFixtures.OPERATOR_ID);
        when(operatorConfigurationService.getByOperatorId(OperatorTestFixtures.OPERATOR_ID))
                .thenReturn(Optional.of(currentConfiguration));
        when(operatorConfigurationService.create(
                org.mockito.ArgumentMatchers.eq(OperatorTestFixtures.OPERATOR_ID),
                any(OperatorConfiguration.class)
        )).thenAnswer(invocation -> invocation.getArgument(1));
        final OperatorConfigurationPort operatorConfigurationPort =
                new OperatorConfigurationPortImpl(operatorConfigurationService, currentOperatorService,
                        departmentConfigurationOverrideRepository,
                currentUserApiService, new CurrentShipmentConfigurationUpdater(operatorConfigurationService, currentOperatorService));

        final OperatorConfiguration result =
                operatorConfigurationPort.updateCurrentShipmentConfiguration(
                        OperatorTestFixtures.updatedShipmentConfiguration());

        final ArgumentCaptor<OperatorConfiguration> configurationCaptor =
                ArgumentCaptor.forClass(OperatorConfiguration.class);
        verify(operatorConfigurationService).create(
                org.mockito.ArgumentMatchers.eq(OperatorTestFixtures.OPERATOR_ID),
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
    void shouldKeepPaymentsEnabledWhenOperatorReplacesShipmentConfiguration() {
        final OperatorConfiguration currentConfiguration = OperatorTestFixtures.configuration().withShipmentConfiguration(
                OperatorTestFixtures.configuration().getShipmentConfiguration().withPaymentsEnabled(true));
        when(currentOperatorService.getCurrentOperatorId()).thenReturn(OperatorTestFixtures.OPERATOR_ID);
        when(operatorConfigurationService.getByOperatorId(OperatorTestFixtures.OPERATOR_ID))
                .thenReturn(Optional.of(currentConfiguration));
        when(operatorConfigurationService.create(any(), any())).thenAnswer(invocation -> invocation.getArgument(1));
        final OperatorConfigurationPort operatorConfigurationPort =
                new OperatorConfigurationPortImpl(operatorConfigurationService, currentOperatorService,
                        departmentConfigurationOverrideRepository, currentUserApiService, new CurrentShipmentConfigurationUpdater(operatorConfigurationService, currentOperatorService));

        final OperatorConfiguration result = operatorConfigurationPort.updateCurrentShipmentConfiguration(
                OperatorTestFixtures.updatedShipmentConfiguration().withPaymentsEnabled(false));

        assertTrue(result.getShipmentConfiguration().isPaymentsEnabled());
    }

    @Test
    void shouldKeepPaymentsEnabledWhenOperatorUpdatesPaymentSection() {
        final OperatorConfiguration currentConfiguration = OperatorTestFixtures.configuration().withShipmentConfiguration(
                OperatorTestFixtures.configuration().getShipmentConfiguration().withPaymentsEnabled(true));
        when(currentOperatorService.getCurrentOperatorId()).thenReturn(OperatorTestFixtures.OPERATOR_ID);
        when(operatorConfigurationService.getByOperatorId(OperatorTestFixtures.OPERATOR_ID))
                .thenReturn(Optional.of(currentConfiguration));
        when(operatorConfigurationService.create(any(), any())).thenAnswer(invocation -> invocation.getArgument(1));
        final OperatorConfigurationPort operatorConfigurationPort =
                new OperatorConfigurationPortImpl(operatorConfigurationService, currentOperatorService,
                        departmentConfigurationOverrideRepository, currentUserApiService, new CurrentShipmentConfigurationUpdater(operatorConfigurationService, currentOperatorService));

        final ShipmentConfiguration result = operatorConfigurationPort.updateCurrentShipmentPaymentConfiguration(
                ShipmentPaymentConfiguration.defaultConfiguration());

        assertTrue(result.isPaymentsEnabled());
    }

    @Test
    void shouldSwitchPaymentsOfCurrentOperator() {
        when(currentOperatorService.getCurrentOperatorId()).thenReturn(OperatorTestFixtures.OPERATOR_ID);
        when(operatorConfigurationService.getByOperatorId(OperatorTestFixtures.OPERATOR_ID))
                .thenReturn(Optional.of(OperatorTestFixtures.configuration()));
        when(operatorConfigurationService.create(any(), any())).thenAnswer(invocation -> invocation.getArgument(1));
        final OperatorConfigurationPort operatorConfigurationPort =
                new OperatorConfigurationPortImpl(operatorConfigurationService, currentOperatorService,
                        departmentConfigurationOverrideRepository, currentUserApiService, new CurrentShipmentConfigurationUpdater(operatorConfigurationService, currentOperatorService));

        final ShipmentConfiguration result = operatorConfigurationPort.updateCurrentPaymentsEnabled(true);

        assertTrue(result.isPaymentsEnabled());
    }

    @Test
    void shouldUpdateRegionalConfigurationAndKeepOtherSections() {
        final OperatorConfiguration currentConfiguration = OperatorTestFixtures.configuration();
        final RegionalConfiguration regionalConfiguration = new RegionalConfiguration("Europe/Berlin",
                RegionalDateFormat.YYYY_MM_DD, CurrencyCode.EUR, WeightUnit.KG, LengthUnit.CM, "07:00", "15:00",
                true, false);
        when(currentOperatorService.getCurrentOperatorId()).thenReturn(OperatorTestFixtures.OPERATOR_ID);
        when(operatorConfigurationService.getByOperatorId(OperatorTestFixtures.OPERATOR_ID))
                .thenReturn(Optional.of(currentConfiguration));
        when(operatorConfigurationService.create(any(), any()))
                .thenAnswer(invocation -> invocation.getArgument(1));
        final OperatorConfigurationPort operatorConfigurationPort =
                new OperatorConfigurationPortImpl(operatorConfigurationService, currentOperatorService,
                        departmentConfigurationOverrideRepository,
                currentUserApiService, new CurrentShipmentConfigurationUpdater(operatorConfigurationService, currentOperatorService));

        final RegionalConfiguration updated =
                operatorConfigurationPort.updateCurrentRegionalConfiguration(regionalConfiguration);

        final ArgumentCaptor<OperatorConfiguration> saved = ArgumentCaptor.forClass(OperatorConfiguration.class);
        verify(operatorConfigurationService).create(any(), saved.capture());
        assertSame(regionalConfiguration, updated);
        assertSame(currentConfiguration.getShipmentConfiguration(), saved.getValue().getShipmentConfiguration());
    }

    @Test
    void shouldReturnDefaultFleetConfigurationWhenOperatorHasNoConfiguration() {
        when(currentOperatorService.getCurrentOperatorId()).thenReturn(OperatorTestFixtures.OPERATOR_ID);
        when(operatorConfigurationService.getByOperatorId(OperatorTestFixtures.OPERATOR_ID))
                .thenReturn(Optional.empty());
        final OperatorConfigurationPort operatorConfigurationPort =
                new OperatorConfigurationPortImpl(operatorConfigurationService, currentOperatorService,
                        departmentConfigurationOverrideRepository,
                currentUserApiService, new CurrentShipmentConfigurationUpdater(operatorConfigurationService, currentOperatorService));

        final FleetConfiguration configuration = operatorConfigurationPort.getCurrentFleetConfiguration();

        assertEquals(FleetConfiguration.defaultConfiguration().getMaxDriverShiftHours(),
                configuration.getMaxDriverShiftHours());
    }

    @Test
    void shouldUpdateSortingConfigurationAndKeepOtherSections() {
        final OperatorConfiguration currentConfiguration = OperatorTestFixtures.configuration();
        final SortingConfiguration sortingConfiguration = new SortingConfiguration(true, true, false,
                DuplicateScanPolicy.BLOCK, UnresolvedDestinationPolicy.ROUTE_TO_EXCEPTION_RAMP, "R-01", true,
                ScanErrorFeedback.SOUND, 6);
        when(currentOperatorService.getCurrentOperatorId()).thenReturn(OperatorTestFixtures.OPERATOR_ID);
        when(operatorConfigurationService.getByOperatorId(OperatorTestFixtures.OPERATOR_ID))
                .thenReturn(Optional.of(currentConfiguration));
        when(operatorConfigurationService.create(any(), any()))
                .thenAnswer(invocation -> invocation.getArgument(1));
        final OperatorConfigurationPort operatorConfigurationPort =
                new OperatorConfigurationPortImpl(operatorConfigurationService, currentOperatorService,
                        departmentConfigurationOverrideRepository,
                currentUserApiService, new CurrentShipmentConfigurationUpdater(operatorConfigurationService, currentOperatorService));

        final SortingConfiguration updated =
                operatorConfigurationPort.updateCurrentSortingConfiguration(sortingConfiguration);

        final ArgumentCaptor<OperatorConfiguration> saved = ArgumentCaptor.forClass(OperatorConfiguration.class);
        verify(operatorConfigurationService).create(any(), saved.capture());
        assertSame(sortingConfiguration, updated);
        assertSame(currentConfiguration.getShipmentConfiguration(), saved.getValue().getShipmentConfiguration());
    }

    @Test
    void shouldReturnDefaultPickupPointConfigurationWhenOperatorHasNoConfiguration() {
        when(currentOperatorService.getCurrentOperatorId()).thenReturn(OperatorTestFixtures.OPERATOR_ID);
        when(operatorConfigurationService.getByOperatorId(OperatorTestFixtures.OPERATOR_ID))
                .thenReturn(Optional.empty());
        final OperatorConfigurationPort operatorConfigurationPort =
                new OperatorConfigurationPortImpl(operatorConfigurationService, currentOperatorService,
                        departmentConfigurationOverrideRepository,
                currentUserApiService, new CurrentShipmentConfigurationUpdater(operatorConfigurationService, currentOperatorService));

        final PickupPointConfiguration configuration = operatorConfigurationPort.getCurrentPickupPointConfiguration();

        assertEquals(6, configuration.getCollectionPolicy().getPickupCodeLength());
        assertEquals(DefaultPickupPointType.SERVICE_POINT, configuration.getDefaultsPolicy().getDefaultType());
    }

    @Test
    void shouldResolveEffectiveConfigurationPerDepartment() {
        when(currentOperatorService.getCurrentOperatorId()).thenReturn(OperatorTestFixtures.OPERATOR_ID);
        when(operatorConfigurationService.getByOperatorId(OperatorTestFixtures.OPERATOR_ID))
                .thenReturn(Optional.empty());
        final DepartmentId overriddenDepartment = new DepartmentId(1L);
        final DepartmentConfigurationOverride override = new DepartmentConfigurationOverride(overriddenDepartment,
                null, null, true, null, null, null, null, null, null, null, null, null, null, null, null, null, null,
                300, null, null, null, null);
        when(departmentConfigurationOverrideRepository.findAll()).thenReturn(List.of(override));
        final OperatorConfigurationPort operatorConfigurationPort = new OperatorConfigurationPortImpl(
                operatorConfigurationService, currentOperatorService, departmentConfigurationOverrideRepository,
                currentUserApiService, new CurrentShipmentConfigurationUpdater(operatorConfigurationService, currentOperatorService));

        final DepartmentConfigurations configurations = operatorConfigurationPort.getDepartmentConfigurations();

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
        final OperatorConfigurationPort operatorConfigurationPort = new OperatorConfigurationPortImpl(
                operatorConfigurationService, currentOperatorService, departmentConfigurationOverrideRepository,
                currentUserApiService, new CurrentShipmentConfigurationUpdater(operatorConfigurationService, currentOperatorService));

        operatorConfigurationPort.updateDepartmentConfigurationOverride(DepartmentConfigurationOverride.empty(departmentId));

        verify(departmentConfigurationOverrideRepository).delete(departmentId);
        verify(departmentConfigurationOverrideRepository, never()).save(any());
    }

    @Test
    void shouldRejectOverrideOfDepartmentOutsideCurrentUserScope() {
        final DepartmentId departmentId = new DepartmentId(2L);
        when(currentUserApiService.canAccessDepartment(departmentId)).thenReturn(false);
        final OperatorConfigurationPort operatorConfigurationPort = new OperatorConfigurationPortImpl(
                operatorConfigurationService, currentOperatorService, departmentConfigurationOverrideRepository,
                currentUserApiService, new CurrentShipmentConfigurationUpdater(operatorConfigurationService, currentOperatorService));

        assertThrows(DepartmentConfigurationAccessDeniedException.class, () -> operatorConfigurationPort
                .updateDepartmentConfigurationOverride(DepartmentConfigurationOverride.empty(departmentId)));

        verifyNoInteractions(departmentConfigurationOverrideRepository);
    }
}
