package com.warehouse.routetracker.application.port.primary.command;

import com.warehouse.routetracker.domain.vo.RouteLogChange;
import com.warehouse.routetracker.domain.vo.RouteLogTarget;

public record RouteLogStateChangeCommand(RouteLogTarget target, RouteLogChange change) {
}
