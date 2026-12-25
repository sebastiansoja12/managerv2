package com.warehouse.routetracker.application.port.primary;

import static com.warehouse.routetracker.domain.model.RouteLogRecordFixture.CHANGED_AT;
import static com.warehouse.routetracker.domain.model.RouteLogRecordFixture.SHIPMENT_ID;
import static com.warehouse.routetracker.domain.model.RouteLogRecordFixture.TARGET;
import static com.warehouse.routetracker.domain.model.RouteLogRecordFixture.TENANT_ID;
import static com.warehouse.routetracker.domain.model.RouteLogRecordFixture.change;
import static com.warehouse.routetracker.domain.model.RouteLogRecordFixture.routeLogRecord;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.util.Optional;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Captor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import com.warehouse.routetracker.application.port.primary.command.ShipmentStatusStateChangeCommand;
import com.warehouse.routetracker.application.port.secondary.CurrentUserServicePort;
import com.warehouse.routetracker.application.port.secondary.RouteLogRepository;
import com.warehouse.routetracker.domain.enumeration.ShipmentStatus;
import com.warehouse.routetracker.domain.exception.RouteLogRecordNotFoundException;
import com.warehouse.routetracker.domain.model.RouteLogRecord;
import com.warehouse.routetracker.domain.model.RouteLogRecordFactory;
import com.warehouse.routetracker.domain.vo.ShipmentChange;

@ExtendWith(MockitoExtension.class)
class RouteTrackerLogPortImplTest {

    @Mock
    private RouteLogRepository routeLogRepository;

    @Mock
    private CurrentUserServicePort currentUserServicePort;

    @Captor
    private ArgumentCaptor<RouteLogRecord> savedRouteLog;

    private RouteTrackerLogPort routeTrackerLogPort;

    @BeforeEach
    void setUp() {
        routeTrackerLogPort = new RouteTrackerLogPortImpl(routeLogRepository, currentUserServicePort, new RouteLogRecordFactory());
    }

    @Test
    void shouldOpenRouteLogForFirstShipmentChange() {
        final ShipmentChange created = change(ShipmentStatus.CREATED, CHANGED_AT);
        when(routeLogRepository.findByTarget(TARGET)).thenReturn(Optional.empty());

        routeTrackerLogPort.createOrChangeShipmentState(new ShipmentStatusStateChangeCommand(SHIPMENT_ID, created));

        verify(routeLogRepository).createOrUpdate(savedRouteLog.capture());
        assertThat(savedRouteLog.getValue().snapshot().target()).isEqualTo(TARGET);
        assertThat(savedRouteLog.getValue().snapshot().routeLogRecordDetails())
                .extracting(detail -> detail.change()).containsExactly(created);
    }

    @Test
    void shouldAppendChangeToExistingRouteLog() {
        final RouteLogRecord existing = routeLogRecord();
        final ShipmentChange created = change(ShipmentStatus.CREATED, CHANGED_AT);
        final ShipmentChange sent = change(ShipmentStatus.SENT, CHANGED_AT.plusHours(1));
        existing.createShipmentEvent(created);
        when(routeLogRepository.findByTarget(TARGET)).thenReturn(Optional.of(existing));

        routeTrackerLogPort.createOrChangeShipmentState(new ShipmentStatusStateChangeCommand(SHIPMENT_ID, sent));

        verify(routeLogRepository).createOrUpdate(savedRouteLog.capture());
        assertThat(savedRouteLog.getValue().snapshot().id()).isEqualTo(existing.snapshot().id());
        assertThat(savedRouteLog.getValue().snapshot().routeLogRecordDetails())
                .extracting(detail -> detail.change()).containsExactly(created, sent);
    }

    @Test
    void shouldFindRouteLogOfCurrentTenant() {
        final RouteLogRecord existing = routeLogRecord();
        when(currentUserServicePort.getCurrentTenantId()).thenReturn(TENANT_ID);
        when(routeLogRepository.findByTarget(TARGET, TENANT_ID)).thenReturn(Optional.of(existing));

        assertThat(routeTrackerLogPort.find(SHIPMENT_ID)).isEqualTo(existing.snapshot());
    }

    @Test
    void shouldRejectReadWhenRouteLogDoesNotExist() {
        when(currentUserServicePort.getCurrentTenantId()).thenReturn(TENANT_ID);
        when(routeLogRepository.findByTarget(TARGET, TENANT_ID)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> routeTrackerLogPort.find(SHIPMENT_ID))
                .isInstanceOf(RouteLogRecordNotFoundException.class)
                .hasMessage("Route log was not found");
    }
}
