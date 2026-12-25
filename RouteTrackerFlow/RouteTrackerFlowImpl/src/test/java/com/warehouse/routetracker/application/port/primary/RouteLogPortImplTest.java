package com.warehouse.routetracker.application.port.primary;

import static com.warehouse.routetracker.domain.model.RouteLogFixture.CHANGED_AT;
import static com.warehouse.routetracker.domain.model.RouteLogFixture.SHIPMENT_ID;
import static com.warehouse.routetracker.domain.model.RouteLogFixture.TENANT_ID;
import static com.warehouse.routetracker.domain.model.RouteLogFixture.change;
import static com.warehouse.routetracker.domain.model.RouteLogFixture.routeLog;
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

import com.warehouse.routetracker.application.port.primary.command.RecordShipmentChangeCommand;
import com.warehouse.routetracker.application.port.secondary.CurrentUserServicePort;
import com.warehouse.routetracker.application.port.secondary.RouteLogRepository;
import com.warehouse.routetracker.domain.enumeration.ShipmentStatus;
import com.warehouse.routetracker.domain.exception.RouteLogNotFoundException;
import com.warehouse.routetracker.domain.model.RouteLog;
import com.warehouse.routetracker.domain.model.RouteLogFactory;
import com.warehouse.routetracker.domain.vo.ShipmentChange;

@ExtendWith(MockitoExtension.class)
class RouteLogPortImplTest {

    @Mock
    private RouteLogRepository routeLogRepository;

    @Mock
    private CurrentUserServicePort currentUserServicePort;

    @Captor
    private ArgumentCaptor<RouteLog> savedRouteLog;

    private RouteLogPort routeLogPort;

    @BeforeEach
    void setUp() {
        routeLogPort = new RouteLogPortImpl(routeLogRepository, currentUserServicePort, new RouteLogFactory());
    }

    @Test
    void shouldOpenRouteLogForFirstShipmentChange() {
        final ShipmentChange created = change(ShipmentStatus.CREATED, CHANGED_AT);
        when(routeLogRepository.findByShipmentId(SHIPMENT_ID)).thenReturn(Optional.empty());

        routeLogPort.record(new RecordShipmentChangeCommand(SHIPMENT_ID, created));

        verify(routeLogRepository).createOrUpdate(savedRouteLog.capture());
        assertThat(savedRouteLog.getValue().snapshot().shipmentId()).isEqualTo(SHIPMENT_ID);
        assertThat(savedRouteLog.getValue().snapshot().entries())
                .extracting(entry -> entry.change()).containsExactly(created);
    }

    @Test
    void shouldAppendChangeToExistingRouteLog() {
        final RouteLog existing = routeLog();
        final ShipmentChange created = change(ShipmentStatus.CREATED, CHANGED_AT);
        final ShipmentChange sent = change(ShipmentStatus.SENT, CHANGED_AT.plusHours(1));
        existing.record(created);
        when(routeLogRepository.findByShipmentId(SHIPMENT_ID)).thenReturn(Optional.of(existing));

        routeLogPort.record(new RecordShipmentChangeCommand(SHIPMENT_ID, sent));

        verify(routeLogRepository).createOrUpdate(savedRouteLog.capture());
        assertThat(savedRouteLog.getValue().snapshot().id()).isEqualTo(existing.snapshot().id());
        assertThat(savedRouteLog.getValue().snapshot().entries())
                .extracting(entry -> entry.change()).containsExactly(created, sent);
    }

    @Test
    void shouldFindRouteLogOfCurrentTenant() {
        final RouteLog existing = routeLog();
        when(currentUserServicePort.getCurrentTenantId()).thenReturn(TENANT_ID);
        when(routeLogRepository.findByShipmentId(SHIPMENT_ID, TENANT_ID)).thenReturn(Optional.of(existing));

        assertThat(routeLogPort.find(SHIPMENT_ID)).isEqualTo(existing.snapshot());
    }

    @Test
    void shouldRejectReadWhenRouteLogDoesNotExist() {
        when(currentUserServicePort.getCurrentTenantId()).thenReturn(TENANT_ID);
        when(routeLogRepository.findByShipmentId(SHIPMENT_ID, TENANT_ID)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> routeLogPort.find(SHIPMENT_ID))
                .isInstanceOf(RouteLogNotFoundException.class)
                .hasMessage("Route log was not found");
    }
}
