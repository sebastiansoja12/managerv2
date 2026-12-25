package com.warehouse.routetracker.application.port.primary;

import org.springframework.transaction.annotation.Transactional;

import com.warehouse.routetracker.application.port.primary.command.RecordShipmentChangeCommand;
import com.warehouse.routetracker.application.port.secondary.CurrentUserServicePort;
import com.warehouse.routetracker.application.port.secondary.RouteLogRepository;
import com.warehouse.routetracker.domain.exception.RouteLogNotFoundException;
import com.warehouse.routetracker.domain.model.RouteLog;
import com.warehouse.routetracker.domain.model.RouteLogFactory;
import com.warehouse.routetracker.domain.vo.RouteLogSnapshot;
import com.warehouse.routetracker.domain.vo.identifier.ShipmentId;

public class RouteLogPortImpl implements RouteLogPort {

    private final RouteLogRepository routeLogRepository;

    private final CurrentUserServicePort currentUserServicePort;

    private final RouteLogFactory routeLogFactory;

    public RouteLogPortImpl(final RouteLogRepository routeLogRepository,
                            final CurrentUserServicePort currentUserServicePort,
                            final RouteLogFactory routeLogFactory) {
        this.routeLogRepository = routeLogRepository;
        this.currentUserServicePort = currentUserServicePort;
        this.routeLogFactory = routeLogFactory;
    }

    @Override
    @Transactional
    public void record(final RecordShipmentChangeCommand command) {
        final RouteLog routeLog = this.routeLogRepository.findByShipmentId(command.shipmentId())
                .orElseGet(() -> this.routeLogFactory.open(command.shipmentId()));
        routeLog.record(command.change());
        this.routeLogRepository.createOrUpdate(routeLog);
    }

    @Override
    @Transactional(readOnly = true)
    public RouteLogSnapshot find(final ShipmentId shipmentId) {
        return this.routeLogRepository.findByShipmentId(shipmentId, this.currentUserServicePort.getCurrentTenantId())
                .map(RouteLog::snapshot)
                .orElseThrow(RouteLogNotFoundException::new);
    }
}
