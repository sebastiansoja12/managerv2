package com.warehouse.routetracker.application.port.primary;

import org.springframework.transaction.annotation.Transactional;

import com.warehouse.routetracker.application.port.primary.command.ShipmentStatusStateChangeCommand;
import com.warehouse.routetracker.application.port.secondary.CurrentUserServicePort;
import com.warehouse.routetracker.application.port.secondary.RouteLogRepository;
import com.warehouse.routetracker.domain.exception.RouteLogRecordNotFoundException;
import com.warehouse.routetracker.domain.model.RouteLogRecord;
import com.warehouse.routetracker.domain.model.RouteLogRecordFactory;
import com.warehouse.routetracker.domain.vo.RouteLogRecordSnapshot;
import com.warehouse.routetracker.domain.vo.RouteLogTarget;
import com.warehouse.routetracker.domain.vo.identifier.ShipmentId;

public class RouteTrackerLogPortImpl implements RouteTrackerLogPort {

    private final RouteLogRepository routeLogRepository;

    private final CurrentUserServicePort currentUserServicePort;

    private final RouteLogRecordFactory routeLogRecordFactory;

    public RouteTrackerLogPortImpl(final RouteLogRepository routeLogRepository,
                                   final CurrentUserServicePort currentUserServicePort,
                                   final RouteLogRecordFactory routeLogRecordFactory) {
        this.routeLogRepository = routeLogRepository;
        this.currentUserServicePort = currentUserServicePort;
        this.routeLogRecordFactory = routeLogRecordFactory;
    }

    @Override
    @Transactional
    public void createOrChangeShipmentState(final ShipmentStatusStateChangeCommand command) {
        final RouteLogTarget target = RouteLogTarget.shipment(command.shipmentId());
        final RouteLogRecord routeLogRecord = this.routeLogRepository.findByTarget(target)
                .orElseGet(() -> this.routeLogRecordFactory.open(target));
        routeLogRecord.createShipmentEvent(command.change());
        this.routeLogRepository.createOrUpdate(routeLogRecord);
    }

    @Override
    @Transactional(readOnly = true)
    public RouteLogRecordSnapshot find(final ShipmentId shipmentId) {
        return this.routeLogRepository
                .findByTarget(RouteLogTarget.shipment(shipmentId), this.currentUserServicePort.getCurrentTenantId())
                .map(RouteLogRecord::snapshot)
                .orElseThrow(RouteLogRecordNotFoundException::new);
    }
}
