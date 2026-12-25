package com.warehouse.routetracker.infrastructure.adapter.primary;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.warehouse.routetracker.application.port.primary.RouteTrackerLogPort;
import com.warehouse.routetracker.domain.vo.identifier.ShipmentId;
import com.warehouse.routetracker.infrastructure.adapter.primary.dto.RouteLogRecordDto;
import com.warehouse.routetracker.infrastructure.adapter.primary.mapper.RouteResponseMapper;

@RestController
@RequestMapping("/routes")
public class RouteTrackerController {

    private final RouteTrackerLogPort routeTrackerLogPort;

    private final RouteResponseMapper responseMapper = new RouteResponseMapper();

    public RouteTrackerController(final RouteTrackerLogPort routeTrackerLogPort) {
        this.routeTrackerLogPort = routeTrackerLogPort;
    }

    @GetMapping("/{shipmentId}")
    public ResponseEntity<RouteLogRecordDto> getByShipmentId(@PathVariable final Long shipmentId) {
        return ResponseEntity.ok(this.responseMapper.map(this.routeTrackerLogPort.find(new ShipmentId(shipmentId))));
    }
}
