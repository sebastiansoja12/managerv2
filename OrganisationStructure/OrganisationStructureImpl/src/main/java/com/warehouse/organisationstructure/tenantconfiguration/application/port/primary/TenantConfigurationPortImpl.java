package com.warehouse.organisationstructure.tenantconfiguration.application.port.primary;

import com.warehouse.commonassets.identificator.DepartmentId;
import com.warehouse.organisationstructure.tenantconfiguration.domain.model.DepartmentConfigurationOverride;
import com.warehouse.organisationstructure.tenantconfiguration.domain.vo.DepartmentConfigurations;
import com.warehouse.organisationstructure.tenantconfiguration.application.port.secondary.DepartmentConfigurationOverrideRepository;
import java.util.stream.Collectors;
import org.springframework.transaction.annotation.Transactional;
import com.warehouse.auth.CurrentTenantService;
import com.warehouse.auth.CurrentUserApiService;
import com.warehouse.organisationstructure.tenantconfiguration.application.service.CurrentShipmentConfigurationUpdater;
import com.warehouse.organisationstructure.tenantconfiguration.domain.exception.DepartmentConfigurationAccessDeniedException;
import com.warehouse.commonassets.identificator.TenantId;
import com.warehouse.organisationstructure.tenantconfiguration.domain.vo.DepartmentConfiguration;
import com.warehouse.organisationstructure.tenantconfiguration.domain.vo.FleetConfiguration;
import com.warehouse.organisationstructure.tenantconfiguration.domain.vo.CommunicationConfiguration;
import com.warehouse.organisationstructure.tenantconfiguration.domain.vo.RegionalConfiguration;
import com.warehouse.organisationstructure.tenantconfiguration.domain.vo.SortingConfiguration;
import com.warehouse.organisationstructure.tenantconfiguration.domain.vo.TenantConfiguration;
import com.warehouse.organisationstructure.tenantconfiguration.domain.vo.PickupPointConfiguration;
import com.warehouse.organisationstructure.tenantconfiguration.domain.vo.ShipmentConfiguration;
import com.warehouse.organisationstructure.tenantconfiguration.domain.vo.ShipmentValidationConfiguration;
import com.warehouse.organisationstructure.tenantconfiguration.domain.vo.ShipmentLabelConfiguration;
import com.warehouse.organisationstructure.tenantconfiguration.domain.vo.ShipmentLimits;
import com.warehouse.organisationstructure.tenantconfiguration.domain.vo.ShipmentWorkflowConfiguration;
import com.warehouse.organisationstructure.tenantconfiguration.domain.vo.TrackingNumberRule;
import com.warehouse.organisationstructure.tenantconfiguration.domain.vo.ShipmentNotificationConfiguration;
import com.warehouse.organisationstructure.tenantconfiguration.domain.vo.ShipmentDeliveryConfiguration;
import com.warehouse.organisationstructure.tenantconfiguration.domain.vo.ShipmentReturnConfiguration;
import com.warehouse.organisationstructure.tenantconfiguration.domain.vo.ShipmentPaymentConfiguration;
import com.warehouse.organisationstructure.tenantconfiguration.domain.vo.ShipmentSlaConfiguration;
import com.warehouse.organisationstructure.tenantconfiguration.domain.vo.ShipmentDataRetentionConfiguration;
import com.warehouse.organisationstructure.tenantconfiguration.application.service.TenantConfigurationService;

import java.util.Optional;

public class TenantConfigurationPortImpl implements TenantConfigurationPort {

    private final TenantConfigurationService tenantConfigurationService;
    private final CurrentTenantService currentTenantService;
    private final DepartmentConfigurationOverrideRepository departmentConfigurationOverrideRepository;
    private final CurrentUserApiService currentUserApiService;
    private final CurrentShipmentConfigurationUpdater currentShipmentConfigurationUpdater;

    public TenantConfigurationPortImpl(final TenantConfigurationService tenantConfigurationService,
                                         final CurrentTenantService currentTenantService,
                                         final DepartmentConfigurationOverrideRepository departmentConfigurationOverrideRepository,
                                         final CurrentUserApiService currentUserApiService,
                                         final CurrentShipmentConfigurationUpdater currentShipmentConfigurationUpdater) {
        this.tenantConfigurationService = tenantConfigurationService;
        this.currentTenantService = currentTenantService;
        this.departmentConfigurationOverrideRepository = departmentConfigurationOverrideRepository;
        this.currentUserApiService = currentUserApiService;
        this.currentShipmentConfigurationUpdater = currentShipmentConfigurationUpdater;
    }

    @Override
    public Optional<TenantConfiguration> getCurrent() {
        final TenantId tenantId = currentTenantService.getCurrentTenantId();
        return tenantConfigurationService.getByTenantId(tenantId);
    }

    @Override
    public TenantConfiguration updateCurrentShipmentConfiguration(final ShipmentConfiguration shipmentConfiguration) {
        return currentShipmentConfigurationUpdater.update(currentShipmentConfiguration -> shipmentConfiguration
                .withPaymentsEnabled(currentShipmentConfiguration.isPaymentsEnabled()));
    }

    @Override
    public ShipmentConfiguration updateCurrentShipmentValidationConfiguration(final ShipmentValidationConfiguration validationConfiguration) {
        return currentShipmentConfigurationUpdater.update(
                shipmentConfiguration -> shipmentConfiguration.withValidationConfiguration(validationConfiguration))
                .getShipmentConfiguration();
    }

    @Override
    public ShipmentConfiguration updateCurrentShipmentLabelConfiguration(final ShipmentLabelConfiguration labelConfiguration) {
        return currentShipmentConfigurationUpdater.update(
                shipmentConfiguration -> shipmentConfiguration.withLabelConfiguration(labelConfiguration))
                .getShipmentConfiguration();
    }

    @Override
    public ShipmentConfiguration updateCurrentShipmentLimits(final ShipmentLimits shipmentLimits) {
        return currentShipmentConfigurationUpdater.update(
                shipmentConfiguration -> shipmentConfiguration.withShipmentLimits(shipmentLimits))
                .getShipmentConfiguration();
    }

    @Override
    public ShipmentConfiguration updateCurrentShipmentWorkflowConfiguration(final ShipmentWorkflowConfiguration workflowConfiguration) {
        return currentShipmentConfigurationUpdater.update(
                shipmentConfiguration -> shipmentConfiguration.withWorkflowConfiguration(workflowConfiguration))
                .getShipmentConfiguration();
    }

    @Override
    public ShipmentConfiguration updateCurrentTrackingNumberRule(final TrackingNumberRule trackingNumberRule) {
        return currentShipmentConfigurationUpdater.update(
                shipmentConfiguration -> shipmentConfiguration.withTrackingNumberRule(trackingNumberRule))
                .getShipmentConfiguration();
    }

    @Override
    public ShipmentConfiguration updateCurrentShipmentNotificationConfiguration(final ShipmentNotificationConfiguration notificationConfiguration) {
        return currentShipmentConfigurationUpdater.update(
                shipmentConfiguration -> shipmentConfiguration.withNotificationConfiguration(notificationConfiguration))
                .getShipmentConfiguration();
    }

    @Override
    public ShipmentConfiguration updateCurrentShipmentDeliveryConfiguration(final ShipmentDeliveryConfiguration deliveryConfiguration) {
        return currentShipmentConfigurationUpdater.update(
                shipmentConfiguration -> shipmentConfiguration.withDeliveryConfiguration(deliveryConfiguration))
                .getShipmentConfiguration();
    }

    @Override
    public ShipmentConfiguration updateCurrentShipmentReturnConfiguration(final ShipmentReturnConfiguration returnConfiguration) {
        return currentShipmentConfigurationUpdater.update(
                shipmentConfiguration -> shipmentConfiguration.withReturnConfiguration(returnConfiguration))
                .getShipmentConfiguration();
    }

    @Override
    public ShipmentConfiguration updateCurrentShipmentPaymentConfiguration(final ShipmentPaymentConfiguration paymentConfiguration) {
        return currentShipmentConfigurationUpdater.update(
                shipmentConfiguration -> shipmentConfiguration.withPaymentConfiguration(paymentConfiguration)
                        .withPaymentsEnabled(shipmentConfiguration.isPaymentsEnabled()))
                .getShipmentConfiguration();
    }

    @Override
    public ShipmentConfiguration updateCurrentPaymentsEnabled(final boolean paymentsEnabled) {
        return currentShipmentConfigurationUpdater.update(
                shipmentConfiguration -> shipmentConfiguration.withPaymentsEnabled(paymentsEnabled))
                .getShipmentConfiguration();
    }

    @Override
    public ShipmentConfiguration updateCurrentShipmentSlaConfiguration(final ShipmentSlaConfiguration slaConfiguration) {
        return currentShipmentConfigurationUpdater.update(
                shipmentConfiguration -> shipmentConfiguration.withSlaConfiguration(slaConfiguration))
                .getShipmentConfiguration();
    }

    @Override
    public ShipmentConfiguration updateCurrentShipmentDataRetentionConfiguration(final ShipmentDataRetentionConfiguration dataRetentionConfiguration) {
        return currentShipmentConfigurationUpdater.update(
                shipmentConfiguration -> shipmentConfiguration.withDataRetentionConfiguration(dataRetentionConfiguration))
                .getShipmentConfiguration();
    }

    @Override
    public DepartmentConfiguration getCurrentDepartmentConfiguration() {
        return getCurrent()
                .map(TenantConfiguration::getDepartmentConfiguration)
                .orElseGet(DepartmentConfiguration::defaultConfiguration);
    }

    @Override
    public DepartmentConfiguration updateCurrentDepartmentConfiguration(
            final DepartmentConfiguration departmentConfiguration) {
        final TenantId tenantId = currentTenantService.getCurrentTenantId();
        final TenantConfiguration currentConfiguration = tenantConfigurationService.getByTenantId(tenantId)
                .orElseGet(() -> TenantConfiguration.defaultFor(false, false, false));
        return tenantConfigurationService.create(tenantId,
                currentConfiguration.withDepartmentConfiguration(departmentConfiguration))
                .getDepartmentConfiguration();
    }

    @Override
    public DepartmentConfiguration getDepartmentConfiguration(final DepartmentId departmentId) {
        final DepartmentConfiguration defaults = getCurrentDepartmentConfiguration();
        if (departmentId == null) {
            return defaults;
        }
        return departmentConfigurationOverrideRepository.findByDepartmentId(departmentId)
                .map(override -> override.applyTo(defaults))
                .orElse(defaults);
    }

    @Override
    public DepartmentConfigurations getDepartmentConfigurations() {
        final DepartmentConfiguration defaults = getCurrentDepartmentConfiguration();
        return new DepartmentConfigurations(defaults, departmentConfigurationOverrideRepository.findAll().stream()
                .collect(Collectors.toMap(DepartmentConfigurationOverride::departmentId,
                        override -> override.applyTo(defaults))));
    }

    @Override
    public DepartmentConfigurationOverride getDepartmentConfigurationOverride(final DepartmentId departmentId) {
        return departmentConfigurationOverrideRepository.findByDepartmentId(departmentId)
                .orElseGet(() -> DepartmentConfigurationOverride.empty(departmentId));
    }

    @Override
    @Transactional
    public DepartmentConfigurationOverride updateDepartmentConfigurationOverride(
            final DepartmentConfigurationOverride override) {
        if (!currentUserApiService.canAccessDepartment(override.departmentId())) {
            throw new DepartmentConfigurationAccessDeniedException(override.departmentId());
        }
        if (override.isEmpty()) {
            departmentConfigurationOverrideRepository.delete(override.departmentId());
        } else {
            departmentConfigurationOverrideRepository.save(override);
        }
        return override;
    }

    @Override
    public FleetConfiguration getCurrentFleetConfiguration() {
        return getCurrent()
                .map(TenantConfiguration::getFleetConfiguration)
                .orElseGet(FleetConfiguration::defaultConfiguration);
    }

    @Override
    public FleetConfiguration updateCurrentFleetConfiguration(final FleetConfiguration fleetConfiguration) {
        final TenantId tenantId = currentTenantService.getCurrentTenantId();
        final TenantConfiguration currentConfiguration = tenantConfigurationService.getByTenantId(tenantId)
                .orElseGet(() -> TenantConfiguration.defaultFor(false, false, false));
        return tenantConfigurationService.create(tenantId,
                currentConfiguration.withFleetConfiguration(fleetConfiguration))
                .getFleetConfiguration();
    }

    @Override
    public CommunicationConfiguration getCurrentCommunicationConfiguration() {
        return getCurrent()
                .map(TenantConfiguration::getCommunicationConfiguration)
                .orElseGet(CommunicationConfiguration::defaultConfiguration);
    }

    @Override
    public CommunicationConfiguration updateCurrentCommunicationConfiguration(final CommunicationConfiguration communicationConfiguration) {
        final TenantId tenantId = currentTenantService.getCurrentTenantId();
        final TenantConfiguration currentConfiguration = tenantConfigurationService.getByTenantId(tenantId)
                .orElseGet(() -> TenantConfiguration.defaultFor(false, false, false));
        return tenantConfigurationService.create(tenantId,
                currentConfiguration.withCommunicationConfiguration(communicationConfiguration))
                .getCommunicationConfiguration();
    }

    @Override
    public RegionalConfiguration getCurrentRegionalConfiguration() {
        return getCurrent()
                .map(TenantConfiguration::getRegionalConfiguration)
                .orElseGet(RegionalConfiguration::defaultConfiguration);
    }

    @Override
    public RegionalConfiguration updateCurrentRegionalConfiguration(final RegionalConfiguration regionalConfiguration) {
        final TenantId tenantId = currentTenantService.getCurrentTenantId();
        final TenantConfiguration currentConfiguration = tenantConfigurationService.getByTenantId(tenantId)
                .orElseGet(() -> TenantConfiguration.defaultFor(false, false, false));
        return tenantConfigurationService.create(tenantId,
                currentConfiguration.withRegionalConfiguration(regionalConfiguration))
                .getRegionalConfiguration();
    }

    @Override
    public SortingConfiguration getCurrentSortingConfiguration() {
        return getCurrent()
                .map(TenantConfiguration::getSortingConfiguration)
                .orElseGet(SortingConfiguration::defaultConfiguration);
    }

    @Override
    public SortingConfiguration updateCurrentSortingConfiguration(final SortingConfiguration sortingConfiguration) {
        final TenantId tenantId = currentTenantService.getCurrentTenantId();
        final TenantConfiguration currentConfiguration = tenantConfigurationService.getByTenantId(tenantId)
                .orElseGet(() -> TenantConfiguration.defaultFor(false, false, false));
        return tenantConfigurationService.create(tenantId,
                currentConfiguration.withSortingConfiguration(sortingConfiguration))
                .getSortingConfiguration();
    }

    @Override
    public PickupPointConfiguration getCurrentPickupPointConfiguration() {
        return getCurrent()
                .map(TenantConfiguration::getPickupPointConfiguration)
                .orElseGet(PickupPointConfiguration::defaultConfiguration);
    }

    @Override
    public PickupPointConfiguration updateCurrentPickupPointConfiguration(final PickupPointConfiguration pickupPointConfiguration) {
        final TenantId tenantId = currentTenantService.getCurrentTenantId();
        final TenantConfiguration currentConfiguration = tenantConfigurationService.getByTenantId(tenantId)
                .orElseGet(() -> TenantConfiguration.defaultFor(false, false, false));
        return tenantConfigurationService.create(tenantId,
                currentConfiguration.withPickupPointConfiguration(pickupPointConfiguration))
                .getPickupPointConfiguration();
    }

    @Override
    public void create(final TenantId tenantId, final TenantConfiguration configuration) {
        tenantConfigurationService.create(tenantId, configuration);
    }

    @Override
    public ShipmentNotificationConfiguration getShipmentNotificationConfiguration(final TenantId tenantId) {
        return tenantConfigurationService.getByTenantId(tenantId)
                .map(TenantConfiguration::getShipmentConfiguration)
                .map(ShipmentConfiguration::getNotificationConfiguration)
                .orElseGet(ShipmentNotificationConfiguration::defaultConfiguration);
    }
}
