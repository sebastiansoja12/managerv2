package com.warehouse.routetracker.infrastructure.adapter;

import static com.warehouse.routetracker.domain.model.RouteLogRecordFixture.CHANGED_AT;
import static com.warehouse.routetracker.domain.model.RouteLogRecordFixture.change;
import static com.warehouse.routetracker.domain.model.RouteLogRecordFixture.routeLogRecord;
import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EnumSource;

import com.warehouse.routetracker.domain.enumeration.ShipmentStatus;
import com.warehouse.routetracker.domain.model.RouteLogRecord;
import com.warehouse.routetracker.infrastructure.adapter.primary.mapper.RouteResponseMapper;
import com.warehouse.routetracker.infrastructure.adapter.secondary.mapper.RouteLogPersistenceMapper;

class ShipmentStatusMappingTest {

    @ParameterizedTest
    @EnumSource(ShipmentStatus.class)
    void shouldPersistEveryStatus(final ShipmentStatus shipmentStatus) {
        final RouteLogPersistenceMapper mapper = new RouteLogPersistenceMapper();
        final RouteLogRecord routeLogRecord = routeLogRecordWith(shipmentStatus);

        assertThat(mapper.toDomain(mapper.toEntity(routeLogRecord)).snapshot()).isEqualTo(routeLogRecord.snapshot());
    }

    @ParameterizedTest
    @EnumSource(ShipmentStatus.class)
    void shouldReturnEveryStatus(final ShipmentStatus shipmentStatus) {
        assertThat(new RouteResponseMapper().map(routeLogRecordWith(shipmentStatus).snapshot())
                .getRouteLogRecordDetails().routeLogRecordDetailSet().getFirst().getShipmentStatus().name())
                .isEqualTo(shipmentStatus.name());
    }

    private RouteLogRecord routeLogRecordWith(final ShipmentStatus shipmentStatus) {
        final RouteLogRecord routeLogRecord = routeLogRecord();
        routeLogRecord.createShipmentEvent(change(shipmentStatus, CHANGED_AT));
        return routeLogRecord;
    }
}
