package com.warehouse.routetracker.infrastructure.adapter;

import static com.warehouse.routetracker.domain.model.RouteLogRecordFixture.CHANGED_AT;
import static com.warehouse.routetracker.domain.model.RouteLogRecordFixture.palletChange;
import static com.warehouse.routetracker.domain.model.RouteLogRecordFixture.palletRouteLogRecord;
import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EnumSource;

import com.warehouse.routetracker.domain.enumeration.PalletStatus;
import com.warehouse.routetracker.domain.model.RouteLogRecord;
import com.warehouse.routetracker.infrastructure.adapter.primary.mapper.PalletRouteResponseMapper;
import com.warehouse.routetracker.infrastructure.adapter.secondary.mapper.RouteLogPersistenceMapper;

class PalletStatusMappingTest {

    @ParameterizedTest
    @EnumSource(PalletStatus.class)
    void shouldPersistEveryStatus(final PalletStatus palletStatus) {
        final RouteLogPersistenceMapper mapper = new RouteLogPersistenceMapper();
        final RouteLogRecord routeLogRecord = routeLogRecordWith(palletStatus);

        assertThat(mapper.toDomain(mapper.toEntity(routeLogRecord)).snapshot()).isEqualTo(routeLogRecord.snapshot());
    }

    @ParameterizedTest
    @EnumSource(PalletStatus.class)
    void shouldReturnEveryStatus(final PalletStatus palletStatus) {
        assertThat(new PalletRouteResponseMapper().map(routeLogRecordWith(palletStatus).snapshot())
                .palletRouteLogRecordDetails().getFirst().palletStatus().name())
                .isEqualTo(palletStatus.name());
    }

    private RouteLogRecord routeLogRecordWith(final PalletStatus palletStatus) {
        final RouteLogRecord routeLogRecord = palletRouteLogRecord();
        routeLogRecord.createEvent(palletChange(palletStatus, CHANGED_AT));
        return routeLogRecord;
    }
}
