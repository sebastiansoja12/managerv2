package com.warehouse.shipment.application.service;

import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import com.warehouse.commonassets.identificator.ShipmentId;
import com.warehouse.commonassets.identificator.TrackingNumber;
import com.warehouse.shipment.domain.vo.ShipmentListEntry;
import com.warehouse.shipment.application.port.primary.result.ShipmentRouteLog;
import com.warehouse.shipment.application.port.primary.result.ShipmentResult;
import com.warehouse.shipment.application.port.secondary.DepartmentServicePort;
import com.warehouse.shipment.application.port.secondary.ReturningServicePort;
import com.warehouse.shipment.application.port.secondary.ShipmentReadModelRepository;
import com.warehouse.shipment.domain.exception.ReturnDetailsUnavailableException;
import com.warehouse.shipment.domain.model.Shipment;
import com.warehouse.shipment.domain.vo.RouteLogRecord;
import com.warehouse.returning.api.dto.ReturnDetailsDto;

public class ShipmentResultFactory {

    private final DepartmentServicePort departmentServicePort;

    private final RouteLogService routeLogService;

    private final ReturningServicePort returningServicePort;

    private final ShipmentReadModelRepository shipmentReadModelRepository;

    public ShipmentResultFactory(final DepartmentServicePort departmentServicePort,
                                 final RouteLogService routeLogService,
                                 final ReturningServicePort returningServicePort,
                                 final ShipmentReadModelRepository shipmentReadModelRepository) {
        this.departmentServicePort = departmentServicePort;
        this.routeLogService = routeLogService;
        this.returningServicePort = returningServicePort;
        this.shipmentReadModelRepository = shipmentReadModelRepository;
    }

    public ShipmentResult create(final Shipment shipment) {
        return new ShipmentResult(shipment.snapshot(), null, false, null, relatedTrackingNumber(shipment));
    }

    public ShipmentResult createWithDeliveryDetails(final Shipment shipment) {
        return new ShipmentResult(shipment.snapshot(), this.shipmentReadModelRepository
                .findDeliveryDetails(shipment.getShipmentId())
                .orElse(null), this.shipmentReadModelRepository.isIncidentReported(shipment.getShipmentId()),
                this.shipmentReadModelRepository.findPalletTrackingNumber(shipment.getShipmentId()).orElse(null),
                relatedTrackingNumber(shipment));
    }

    private TrackingNumber relatedTrackingNumber(final Shipment shipment) {
        return Optional.ofNullable(shipment.getShipmentRelatedId())
                .map(relatedShipmentId -> this.shipmentReadModelRepository
                        .findTrackingNumbers(List.of(relatedShipmentId))
                        .get(relatedShipmentId))
                .orElse(null);
    }

    public List<ShipmentResult> createAll(final List<ShipmentListEntry> entries) {
        final Map<ShipmentId, TrackingNumber> relatedTrackingNumbers = this.shipmentReadModelRepository
                .findTrackingNumbers(entries.stream()
                        .map(entry -> entry.snapshot().shipmentRelatedId())
                        .filter(Objects::nonNull)
                        .distinct()
                        .toList());
        return entries.stream()
                .map(entry -> new ShipmentResult(entry.snapshot(), entry.deliveryDetails(),
                        entry.incidentReported(), entry.palletTrackingNumber(),
                        entry.snapshot().shipmentRelatedId() == null ? null
                                : relatedTrackingNumbers.get(entry.snapshot().shipmentRelatedId())))
                .toList();
    }

    public ShipmentRouteLog createControlCenter(final Shipment shipment) {
        final RouteLogRecord routeLog = this.routeLogService.findByShipmentId(shipment.getShipmentId()).orElse(null);
        try {
            final ReturnDetailsDto returnDetails = this.returningServicePort
                    .findReturnByShipmentId(shipment.getShipmentId()).orElse(null);
            return new ShipmentRouteLog(create(shipment), routeLog, returnDetails, false);
        } catch (final ReturnDetailsUnavailableException exception) {
            return new ShipmentRouteLog(create(shipment), routeLog, null, true);
        }
    }
}
