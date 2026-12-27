package com.warehouse.routetracker.infrastructure.adapter.primary;

import static com.warehouse.routetracker.domain.model.RouteLogRecordFixture.CHANGED_AT;
import static com.warehouse.routetracker.domain.model.RouteLogRecordFixture.PALLET_TARGET;
import static com.warehouse.routetracker.domain.model.RouteLogRecordFixture.TARGET;
import static com.warehouse.routetracker.domain.model.RouteLogRecordFixture.TENANT_ID;
import static com.warehouse.routetracker.domain.model.RouteLogRecordFixture.change;
import static com.warehouse.routetracker.domain.model.RouteLogRecordFixture.palletChange;
import static com.warehouse.routetracker.domain.model.RouteLogRecordFixture.palletRouteLogRecord;
import static com.warehouse.routetracker.domain.model.RouteLogRecordFixture.routeLogRecord;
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

import com.warehouse.routetracker.application.port.primary.RouteTrackerLogPortImpl;
import com.warehouse.routetracker.application.port.secondary.CurrentUserServicePort;
import com.warehouse.routetracker.application.port.secondary.RouteLogRepository;
import com.warehouse.routetracker.domain.enumeration.PalletStatus;
import com.warehouse.routetracker.domain.enumeration.ShipmentStatus;
import com.warehouse.routetracker.domain.model.RouteLogRecord;
import com.warehouse.routetracker.domain.model.RouteLogRecordFactory;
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
                        new RouteTrackerLogPortImpl(routeLogRepository, currentUserServicePort, new RouteLogRecordFactory())))
                .setControllerAdvice(new RouteTrackerExceptionHandler())
                .build();
    }

    @Test
    void shouldReturnWholeHistoryOrderedByChangeTime() throws Exception {
        final RouteLogRecord routeLogRecord = routeLogRecord();
        routeLogRecord.createEvent(change(ShipmentStatus.SENT, CHANGED_AT.plusHours(1)));
        routeLogRecord.createEvent(change(ShipmentStatus.UNDELIVERABLE, CHANGED_AT.plusHours(2)));
        routeLogRecord.createEvent(change(ShipmentStatus.CREATED, CHANGED_AT));
        when(routeLogRepository.findByTarget(TARGET, TENANT_ID)).thenReturn(Optional.of(routeLogRecord));

        mockMvc.perform(get("/routes/345678"))
                .andExpect(status().isOk())
                .andExpect(jsonPath(DETAILS + "[*].shipmentStatus",
                        contains("CREATED", "SENT", "UNDELIVERABLE")));
    }

    @Test
    void shouldReturnPalletHistoryOrderedByChangeTime() throws Exception {
        final RouteLogRecord palletRecord = palletRouteLogRecord();
        palletRecord.createEvent(palletChange(PalletStatus.IN_TRANSIT, CHANGED_AT.plusHours(1)));
        palletRecord.createEvent(palletChange(PalletStatus.LOADED, CHANGED_AT));
        when(routeLogRepository.findByTarget(PALLET_TARGET, TENANT_ID)).thenReturn(Optional.of(palletRecord));

        mockMvc.perform(get("/routes/pallets/" + PALLET_TARGET.id()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.palletId.value").value(PALLET_TARGET.id()))
                .andExpect(jsonPath("$.palletRouteLogRecordDetails[*].palletStatus", contains("LOADED", "IN_TRANSIT")))
                .andExpect(jsonPath("$.palletRouteLogRecordDetails[0].description").value("pallet.status-changed"))
                .andExpect(jsonPath("$.palletRouteLogRecordDetails[0].details").value("details"))
                .andExpect(jsonPath("$.palletRouteLogRecordDetails[0].userId.value").value(4))
                .andExpect(jsonPath("$.palletRouteLogRecordDetails[0].timestamp").value("2026-12-25T12:00:00"));
    }

    @Test
    void shouldReturnNotFoundWhenRouteLogDoesNotExist() throws Exception {
        when(routeLogRepository.findByTarget(TARGET, TENANT_ID)).thenReturn(Optional.empty());

        mockMvc.perform(get("/routes/345678"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.status").value(404))
                .andExpect(jsonPath("$.error").value("Route log was not found"));
    }

    @Test
    void shouldKeepResponseContract() throws Exception {
        final RouteLogRecord routeLogRecord = routeLogRecord();
        routeLogRecord.createEvent(change(ShipmentStatus.CREATED, CHANGED_AT));
        when(routeLogRepository.findByTarget(TARGET, TENANT_ID)).thenReturn(Optional.of(routeLogRecord));

        mockMvc.perform(get("/routes/345678"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.processId.value").value(routeLogRecord.snapshot().id().value().toString()))
                .andExpect(jsonPath("$.shipmentId.value").value(345678))
                .andExpect(jsonPath("$.returnCode.value").value(nullValue()))
                .andExpect(jsonPath("$.faultDescription.value").value(nullValue()))
                .andExpect(jsonPath(DETAILS + "[0].id")
                        .value(routeLogRecord.snapshot().routeLogRecordDetails().getFirst().id().value()))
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
