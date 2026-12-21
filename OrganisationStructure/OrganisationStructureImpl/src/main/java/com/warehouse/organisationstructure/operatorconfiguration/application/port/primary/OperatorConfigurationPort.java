package com.warehouse.organisationstructure.operatorconfiguration.application.port.primary;

import com.warehouse.commonassets.identificator.DepartmentId;
import com.warehouse.organisationstructure.operatorconfiguration.domain.model.DepartmentConfigurationOverride;
import com.warehouse.organisationstructure.operatorconfiguration.domain.vo.DepartmentConfigurations;
import com.warehouse.commonassets.identificator.OperatorId;
import com.warehouse.organisationstructure.operatorconfiguration.domain.vo.DepartmentConfiguration;
import com.warehouse.organisationstructure.operatorconfiguration.domain.vo.FleetConfiguration;
import com.warehouse.organisationstructure.operatorconfiguration.domain.vo.CommunicationConfiguration;
import com.warehouse.organisationstructure.operatorconfiguration.domain.vo.RegionalConfiguration;
import com.warehouse.organisationstructure.operatorconfiguration.domain.vo.SortingConfiguration;
import com.warehouse.organisationstructure.operatorconfiguration.domain.vo.OperatorConfiguration;
import com.warehouse.organisationstructure.operatorconfiguration.domain.vo.PickupPointConfiguration;
import com.warehouse.organisationstructure.operatorconfiguration.domain.vo.ShipmentConfiguration;
import com.warehouse.organisationstructure.operatorconfiguration.domain.vo.ShipmentValidationConfiguration;
import com.warehouse.organisationstructure.operatorconfiguration.domain.vo.ShipmentLabelConfiguration;
import com.warehouse.organisationstructure.operatorconfiguration.domain.vo.ShipmentLimits;
import com.warehouse.organisationstructure.operatorconfiguration.domain.vo.ShipmentWorkflowConfiguration;
import com.warehouse.organisationstructure.operatorconfiguration.domain.vo.TrackingNumberRule;
import com.warehouse.organisationstructure.operatorconfiguration.domain.vo.ShipmentNotificationConfiguration;
import com.warehouse.organisationstructure.operatorconfiguration.domain.vo.ShipmentDeliveryConfiguration;
import com.warehouse.organisationstructure.operatorconfiguration.domain.vo.ShipmentReturnConfiguration;
import com.warehouse.organisationstructure.operatorconfiguration.domain.vo.ShipmentPaymentConfiguration;
import com.warehouse.organisationstructure.operatorconfiguration.domain.vo.ShipmentSlaConfiguration;
import com.warehouse.organisationstructure.operatorconfiguration.domain.vo.ShipmentDataRetentionConfiguration;

import java.util.Optional;

public interface OperatorConfigurationPort {

    Optional<OperatorConfiguration> getCurrent();

    OperatorConfiguration updateCurrentShipmentConfiguration(final ShipmentConfiguration shipmentConfiguration);

    DepartmentConfiguration getCurrentDepartmentConfiguration();

    DepartmentConfiguration updateCurrentDepartmentConfiguration(final DepartmentConfiguration departmentConfiguration);

    DepartmentConfiguration getDepartmentConfiguration(final DepartmentId departmentId);

    DepartmentConfigurations getDepartmentConfigurations();

    DepartmentConfigurationOverride getDepartmentConfigurationOverride(final DepartmentId departmentId);

    DepartmentConfigurationOverride updateDepartmentConfigurationOverride(final DepartmentConfigurationOverride override);

    void create(final OperatorId operatorId, final OperatorConfiguration configuration);

    ShipmentNotificationConfiguration getShipmentNotificationConfiguration(final OperatorId operatorId);

    ShipmentConfiguration updateCurrentShipmentValidationConfiguration(final ShipmentValidationConfiguration validationConfiguration);

    ShipmentConfiguration updateCurrentShipmentLabelConfiguration(final ShipmentLabelConfiguration labelConfiguration);

    ShipmentConfiguration updateCurrentShipmentLimits(final ShipmentLimits shipmentLimits);

    ShipmentConfiguration updateCurrentShipmentWorkflowConfiguration(final ShipmentWorkflowConfiguration workflowConfiguration);

    ShipmentConfiguration updateCurrentTrackingNumberRule(final TrackingNumberRule trackingNumberRule);

    ShipmentConfiguration updateCurrentShipmentNotificationConfiguration(final ShipmentNotificationConfiguration notificationConfiguration);

    ShipmentConfiguration updateCurrentShipmentDeliveryConfiguration(final ShipmentDeliveryConfiguration deliveryConfiguration);

    ShipmentConfiguration updateCurrentShipmentReturnConfiguration(final ShipmentReturnConfiguration returnConfiguration);

    ShipmentConfiguration updateCurrentShipmentPaymentConfiguration(final ShipmentPaymentConfiguration paymentConfiguration);

    ShipmentConfiguration updateCurrentPaymentsEnabled(final boolean paymentsEnabled);

    ShipmentConfiguration updateCurrentShipmentSlaConfiguration(final ShipmentSlaConfiguration slaConfiguration);

    ShipmentConfiguration updateCurrentShipmentDataRetentionConfiguration(final ShipmentDataRetentionConfiguration dataRetentionConfiguration);

    FleetConfiguration getCurrentFleetConfiguration();

    FleetConfiguration updateCurrentFleetConfiguration(final FleetConfiguration fleetConfiguration);

    CommunicationConfiguration getCurrentCommunicationConfiguration();

    CommunicationConfiguration updateCurrentCommunicationConfiguration(final CommunicationConfiguration communicationConfiguration);

    RegionalConfiguration getCurrentRegionalConfiguration();

    RegionalConfiguration updateCurrentRegionalConfiguration(final RegionalConfiguration regionalConfiguration);

    SortingConfiguration getCurrentSortingConfiguration();

    SortingConfiguration updateCurrentSortingConfiguration(final SortingConfiguration sortingConfiguration);

    PickupPointConfiguration getCurrentPickupPointConfiguration();

    PickupPointConfiguration updateCurrentPickupPointConfiguration(final PickupPointConfiguration pickupPointConfiguration);
}
