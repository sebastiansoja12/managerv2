package com.warehouse.routetracker.infrastructure.adapter;

import static com.warehouse.routetracker.domain.model.RouteLogFixture.CHANGED_AT;
import static com.warehouse.routetracker.domain.model.RouteLogFixture.change;
import static com.warehouse.routetracker.domain.model.RouteLogFixture.routeLog;
import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EnumSource;

import com.warehouse.routetracker.domain.enumeration.ShipmentStatus;
import com.warehouse.routetracker.domain.model.RouteLog;
import com.warehouse.routetracker.infrastructure.adapter.primary.mapper.RouteResponseMapper;
import com.warehouse.routetracker.infrastructure.adapter.secondary.mapper.RouteLogPersistenceMapper;

class ShipmentStatusMappingTest {

    @ParameterizedTest
    @EnumSource(ShipmentStatus.class)
    void shouldPersistEveryStatus(final ShipmentStatus shipmentStatus) {
        final RouteLogPersistenceMapper mapper = new RouteLogPersistenceMapper();
        final RouteLog routeLog = routeLogWith(shipmentStatus);

        assertThat(mapper.toDomain(mapper.toEntity(routeLog)).snapshot()).isEqualTo(routeLog.snapshot());
    }

    @ParameterizedTest
    @EnumSource(ShipmentStatus.class)
    void shouldReturnEveryStatus(final ShipmentStatus shipmentStatus) {
        assertThat(new RouteResponseMapper().map(routeLogWith(shipmentStatus).snapshot())
                .getRouteLogRecordDetails().routeLogRecordDetailSet().getFirst().getShipmentStatus().name())
                .isEqualTo(shipmentStatus.name());
    }

    private RouteLog routeLogWith(final ShipmentStatus shipmentStatus) {
        final RouteLog routeLog = routeLog();
        routeLog.record(change(shipmentStatus, CHANGED_AT));
        return routeLog;
    }
}
