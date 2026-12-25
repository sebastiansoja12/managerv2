package com.warehouse.routetracker.infrastructure.adapter.primary;

import static com.warehouse.routetracker.domain.model.RouteLogFixture.CHANGED_AT;
import static com.warehouse.routetracker.domain.model.RouteLogFixture.SHIPMENT_ID;
import static com.warehouse.routetracker.domain.model.RouteLogFixture.TENANT_ID;
import static com.warehouse.routetracker.domain.model.RouteLogFixture.change;
import static com.warehouse.routetracker.domain.model.RouteLogFixture.routeLog;
import static org.hamcrest.Matchers.contains;
import static org.hamcrest.Matchers.nullValue;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.util.Optional;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import com.warehouse.routetracker.application.port.primary.RouteLogPortImpl;
import com.warehouse.routetracker.application.port.secondary.CurrentUserServicePort;
import com.warehouse.routetracker.application.port.secondary.RouteLogRepository;
import com.warehouse.routetracker.domain.enumeration.ShipmentStatus;
import com.warehouse.routetracker.domain.model.RouteLog;
import com.warehouse.routetracker.domain.model.RouteLogFactory;
import com.warehouse.routetracker.infrastructure.adapter.primary.exception.RouteTrackerExceptionHandler;

@ExtendWith(MockitoExtension.class)
class RouteTrackerControllerTest {

    private static final String DETAILS = "$.routeLogRecordDetails.routeLogRecordDetailSet";

    @Mock
    private RouteLogRepository routeLogRepository;

    @Mock
    private CurrentUserServicePort currentUserServicePort;

    private MockMvc mockMvc;

    @BeforeEach
    void setUp() {
        when(currentUserServicePort.getCurrentTenantId()).thenReturn(TENANT_ID);
        mockMvc = MockMvcBuilders.standaloneSetup(new RouteTrackerController(
                        new RouteLogPortImpl(routeLogRepository, currentUserServicePort, new RouteLogFactory())))
                .setControllerAdvice(new RouteTrackerExceptionHandler())
                .build();
    }

    @Test
    void shouldReturnWholeHistoryOrderedByChangeTime() throws Exception {
        final RouteLog routeLog = routeLog();
        routeLog.record(change(ShipmentStatus.SENT, CHANGED_AT.plusHours(1)));
        routeLog.record(change(ShipmentStatus.UNDELIVERABLE, CHANGED_AT.plusHours(2)));
        routeLog.record(change(ShipmentStatus.CREATED, CHANGED_AT));
        when(routeLogRepository.findByShipmentId(SHIPMENT_ID, TENANT_ID)).thenReturn(Optional.of(routeLog));

        mockMvc.perform(get("/routes/345678"))
                .andExpect(status().isOk())
                .andExpect(jsonPath(DETAILS + "[*].shipmentStatus",
                        contains("CREATED", "SENT", "UNDELIVERABLE")));
    }

    @Test
    void shouldReturnNotFoundWhenRouteLogDoesNotExist() throws Exception {
        when(routeLogRepository.findByShipmentId(SHIPMENT_ID, TENANT_ID)).thenReturn(Optional.empty());

        mockMvc.perform(get("/routes/345678"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.status").value(404))
                .andExpect(jsonPath("$.error").value("Route log was not found"));
    }

    @Test
    void shouldKeepResponseContract() throws Exception {
        final RouteLog routeLog = routeLog();
        routeLog.record(change(ShipmentStatus.CREATED, CHANGED_AT));
        when(routeLogRepository.findByShipmentId(SHIPMENT_ID, TENANT_ID)).thenReturn(Optional.of(routeLog));

        mockMvc.perform(get("/routes/345678"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.processId.value").value(routeLog.snapshot().id().value().toString()))
                .andExpect(jsonPath("$.shipmentId.value").value(345678))
                .andExpect(jsonPath("$.returnCode.value").value(nullValue()))
                .andExpect(jsonPath("$.faultDescription.value").value(nullValue()))
                .andExpect(jsonPath(DETAILS + "[0].id")
                        .value(routeLog.snapshot().entries().getFirst().id().value()))
                .andExpect(jsonPath(DETAILS + "[0].terminalId.value").value(nullValue()))
                .andExpect(jsonPath(DETAILS + "[0].version").value(nullValue()))
                .andExpect(jsonPath(DETAILS + "[0].request").value(nullValue()))
                .andExpect(jsonPath(DETAILS + "[0].supplierId").value(nullValue()))
                .andExpect(jsonPath(DETAILS + "[0].userId.value").value(4))
                .andExpect(jsonPath(DETAILS + "[0].departmentId.value").value(30))
                .andExpect(jsonPath(DETAILS + "[0].description").value("shipment.status.changed"))
                .andExpect(jsonPath(DETAILS + "[0].processType").value("CREATED"))
                .andExpect(jsonPath(DETAILS + "[0].timestamp").value("2026-12-25T12:00:00"));
    }
}
