package com.warehouse.shipment.application.service;

import com.warehouse.commonassets.identificator.DepartmentId;
import com.warehouse.commonassets.identificator.ShipmentId;
import com.warehouse.commonassets.identificator.TrackingNumber;
import com.warehouse.shipment.application.port.secondary.DepartmentServicePort;
import com.warehouse.shipment.domain.service.TrackingNumberService;
import com.warehouse.shipment.domain.vo.conf.ShipmentWorkflowSettings;
import com.warehouse.shipment.domain.vo.conf.TrackingNumberRule;

import java.util.UUID;

public class TrackingNumberGenerationService {

    private final TrackingNumberService trackingNumberService;
    private final TrackingNumberSequenceService trackingNumberSequenceService;
    private final DepartmentServicePort departmentServicePort;

    public TrackingNumberGenerationService(final TrackingNumberService trackingNumberService,
                                           final TrackingNumberSequenceService trackingNumberSequenceService,
                                           final DepartmentServicePort departmentServicePort) {
        this.trackingNumberService = trackingNumberService;
        this.trackingNumberSequenceService = trackingNumberSequenceService;
        this.departmentServicePort = departmentServicePort;
    }

    public TrackingNumber generate(final TrackingNumberRule rule, final ShipmentId shipmentId) {
        return switch (rule.source()) {
            case SEQUENCE -> this.trackingNumberService.nextTrackingNumber(
                    rule, shipmentId, this.trackingNumberSequenceService.nextValue(rule));
            case SHIPMENT_ID, RANDOM -> this.trackingNumberService.nextTrackingNumber(rule, shipmentId);
        };
    }

    public TrackingNumber generate(final ShipmentWorkflowSettings shipmentWorkflowSettings,
                                   final TrackingNumberRule rule, final ShipmentId shipmentId) {

        if (!shipmentWorkflowSettings.generateTrackingNumber()) {
            return temporary();
        } else {
            return generate(rule, shipmentId);
        }
    }

    public TrackingNumber generate(final TrackingNumberRule rule, final ShipmentId shipmentId,
                                   final DepartmentId destinationDepartmentId) {
        if (!rule.requiresDestinationDepartmentCode()) {
            return generate(rule, shipmentId);
        }
        if (destinationDepartmentId == null) {
            return temporary();
        }
        return generate(rule.withDestinationDepartmentCode(
                this.departmentServicePort.getDepartmentCode(destinationDepartmentId)), shipmentId);
    }

    public TrackingNumber generate(final ShipmentWorkflowSettings shipmentWorkflowSettings,
                                   final TrackingNumberRule rule, final ShipmentId shipmentId,
                                   final DepartmentId destinationDepartmentId) {
        if (!rule.requiresDestinationDepartmentCode()) {
            return generate(shipmentWorkflowSettings, rule, shipmentId);
        }
        if (destinationDepartmentId == null) {
            return temporary();
        }
        return generate(shipmentWorkflowSettings, rule.withDestinationDepartmentCode(
                this.departmentServicePort.getDepartmentCode(destinationDepartmentId)), shipmentId);
    }

    public TrackingNumber temporary() {
        return new TrackingNumber(UUID.randomUUID().toString());
    }
}
