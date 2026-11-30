package com.warehouse.organisationstructure.operatorconfiguration.domain.model;

import com.warehouse.commonassets.enumeration.Feature;
import java.util.Collection;
import java.util.Collections;
import java.util.EnumSet;
import java.util.Set;

public class OperatorConfiguration {

    private Set<Feature> features;

    private ShipmentConfiguration shipmentConfiguration;

    private DeliveryTimeConfiguration deliveryTimeConfiguration;

    private DepartmentConfiguration departmentConfiguration;

    private FleetConfiguration fleetConfiguration;

    private CommunicationConfiguration communicationConfiguration;

    private RegionalConfiguration regionalConfiguration;

    private SortingConfiguration sortingConfiguration;

    private PickupPointConfiguration pickupPointConfiguration;

    public OperatorConfiguration() {
    }

    public OperatorConfiguration(final Collection<Feature> features,
                                 final ShipmentConfiguration shipmentConfiguration,
                                 final DeliveryTimeConfiguration deliveryTimeConfiguration) {
        this(features, shipmentConfiguration, deliveryTimeConfiguration, null);
    }

    public OperatorConfiguration(final Collection<Feature> features,
                                 final ShipmentConfiguration shipmentConfiguration,
                                 final DeliveryTimeConfiguration deliveryTimeConfiguration,
                                 final DepartmentConfiguration departmentConfiguration) {
        this(features, shipmentConfiguration, deliveryTimeConfiguration, departmentConfiguration,
                null, null, null);
    }

    public OperatorConfiguration(final Collection<Feature> features,
                                 final ShipmentConfiguration shipmentConfiguration,
                                 final DeliveryTimeConfiguration deliveryTimeConfiguration,
                                 final DepartmentConfiguration departmentConfiguration,
                                 final FleetConfiguration fleetConfiguration,
                                 final CommunicationConfiguration communicationConfiguration,
                                 final RegionalConfiguration regionalConfiguration) {
        this(features, shipmentConfiguration, deliveryTimeConfiguration, departmentConfiguration,
                fleetConfiguration, communicationConfiguration, regionalConfiguration, null);
    }

    public OperatorConfiguration(final Collection<Feature> features,
                                 final ShipmentConfiguration shipmentConfiguration,
                                 final DeliveryTimeConfiguration deliveryTimeConfiguration,
                                 final DepartmentConfiguration departmentConfiguration,
                                 final FleetConfiguration fleetConfiguration,
                                 final CommunicationConfiguration communicationConfiguration,
                                 final RegionalConfiguration regionalConfiguration,
                                 final SortingConfiguration sortingConfiguration) {
        this(features, shipmentConfiguration, deliveryTimeConfiguration, departmentConfiguration,
                fleetConfiguration, communicationConfiguration, regionalConfiguration, sortingConfiguration, null);
    }

    public OperatorConfiguration(final Collection<Feature> features,
                                 final ShipmentConfiguration shipmentConfiguration,
                                 final DeliveryTimeConfiguration deliveryTimeConfiguration,
                                 final DepartmentConfiguration departmentConfiguration,
                                 final FleetConfiguration fleetConfiguration,
                                 final CommunicationConfiguration communicationConfiguration,
                                 final RegionalConfiguration regionalConfiguration,
                                 final SortingConfiguration sortingConfiguration,
                                 final PickupPointConfiguration pickupPointConfiguration) {
        this.features = copyOf(features);
        this.shipmentConfiguration = shipmentConfiguration;
        this.deliveryTimeConfiguration = deliveryTimeConfiguration;
        this.departmentConfiguration = departmentConfiguration;
        this.fleetConfiguration = fleetConfiguration;
        this.communicationConfiguration = communicationConfiguration;
        this.regionalConfiguration = regionalConfiguration;
        this.sortingConfiguration = sortingConfiguration;
        this.pickupPointConfiguration = pickupPointConfiguration;
    }

    public OperatorConfiguration(final Collection<Feature> features,
                                 final ShipmentLimits shipmentLimits,
                                 final DeliveryTimeConfiguration deliveryTimeConfiguration) {
        this(features, ShipmentConfiguration.defaultWith(shipmentLimits), deliveryTimeConfiguration);
    }

    public static OperatorConfiguration defaultFor(final boolean supportsInternationalShipping,
                                                   final boolean supportsCashOnDelivery,
                                                   final boolean supportsLockers) {
        final Set<Feature> features = EnumSet.of(Feature.DOMESTIC_SHIPPING, Feature.HOME_DELIVERY, Feature.TRACKING);
        if (supportsInternationalShipping) {
            features.add(Feature.INTERNATIONAL_SHIPPING);
        }
        if (supportsCashOnDelivery) {
            features.add(Feature.CASH_ON_DELIVERY);
        }
        if (supportsLockers) {
            features.add(Feature.PARCEL_LOCKERS);
        }
        return new OperatorConfiguration(
                features,
                ShipmentConfiguration.defaultConfiguration(),
                new DeliveryTimeConfiguration(),
                DepartmentConfiguration.defaultConfiguration(),
                FleetConfiguration.defaultConfiguration(),
                CommunicationConfiguration.defaultConfiguration(),
                RegionalConfiguration.defaultConfiguration(),
                SortingConfiguration.defaultConfiguration(),
                PickupPointConfiguration.defaultConfiguration()
        );
    }

    public Set<Feature> getFeatures() {
        return features == null ? Set.of() : Collections.unmodifiableSet(features);
    }

    public boolean isEnabled(final Feature feature) {
        return features != null && features.contains(feature);
    }

    public ShipmentConfiguration getShipmentConfiguration() {
        return shipmentConfiguration;
    }

    public ShipmentLimits getShipmentLimits() {
        return shipmentConfiguration != null ? shipmentConfiguration.getShipmentLimits() : null;
    }

    public DeliveryTimeConfiguration getDeliveryTimeConfiguration() {
        return deliveryTimeConfiguration;
    }

    public DepartmentConfiguration getDepartmentConfiguration() {
        return departmentConfiguration;
    }

    public FleetConfiguration getFleetConfiguration() {
        return fleetConfiguration;
    }

    public CommunicationConfiguration getCommunicationConfiguration() {
        return communicationConfiguration;
    }

    public RegionalConfiguration getRegionalConfiguration() {
        return regionalConfiguration;
    }

    public SortingConfiguration getSortingConfiguration() {
        return sortingConfiguration;
    }

    public PickupPointConfiguration getPickupPointConfiguration() {
        return pickupPointConfiguration;
    }

    public OperatorConfiguration withShipmentConfiguration(final ShipmentConfiguration shipmentConfiguration) {
        return new OperatorConfiguration(features, shipmentConfiguration, deliveryTimeConfiguration,
                departmentConfiguration, fleetConfiguration, communicationConfiguration, regionalConfiguration,
                sortingConfiguration, pickupPointConfiguration);
    }

    public OperatorConfiguration withDepartmentConfiguration(final DepartmentConfiguration departmentConfiguration) {
        return new OperatorConfiguration(features, shipmentConfiguration, deliveryTimeConfiguration,
                departmentConfiguration, fleetConfiguration, communicationConfiguration, regionalConfiguration,
                sortingConfiguration, pickupPointConfiguration);
    }

    public OperatorConfiguration withFleetConfiguration(final FleetConfiguration fleetConfiguration) {
        return new OperatorConfiguration(features, shipmentConfiguration, deliveryTimeConfiguration,
                departmentConfiguration, fleetConfiguration, communicationConfiguration, regionalConfiguration,
                sortingConfiguration, pickupPointConfiguration);
    }

    public OperatorConfiguration withCommunicationConfiguration(final CommunicationConfiguration communicationConfiguration) {
        return new OperatorConfiguration(features, shipmentConfiguration, deliveryTimeConfiguration,
                departmentConfiguration, fleetConfiguration, communicationConfiguration, regionalConfiguration,
                sortingConfiguration, pickupPointConfiguration);
    }

    public OperatorConfiguration withRegionalConfiguration(final RegionalConfiguration regionalConfiguration) {
        return new OperatorConfiguration(features, shipmentConfiguration, deliveryTimeConfiguration,
                departmentConfiguration, fleetConfiguration, communicationConfiguration, regionalConfiguration,
                sortingConfiguration, pickupPointConfiguration);
    }

    public OperatorConfiguration withSortingConfiguration(final SortingConfiguration sortingConfiguration) {
        return new OperatorConfiguration(features, shipmentConfiguration, deliveryTimeConfiguration,
                departmentConfiguration, fleetConfiguration, communicationConfiguration, regionalConfiguration,
                sortingConfiguration, pickupPointConfiguration);
    }

    public OperatorConfiguration withPickupPointConfiguration(final PickupPointConfiguration pickupPointConfiguration) {
        return new OperatorConfiguration(features, shipmentConfiguration, deliveryTimeConfiguration,
                departmentConfiguration, fleetConfiguration, communicationConfiguration, regionalConfiguration,
                sortingConfiguration, pickupPointConfiguration);
    }

    private static Set<Feature> copyOf(final Collection<Feature> features) {
        return features == null || features.isEmpty() ? EnumSet.noneOf(Feature.class) : EnumSet.copyOf(features);
    }
}
