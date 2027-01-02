package com.warehouse.shipment.infrastructure.adapter.primary;

import com.warehouse.commonassets.identificator.ShipmentId;
import com.warehouse.commonassets.identificator.TrackingNumber;
import com.warehouse.shipment.application.port.primary.ShipmentPort;
import com.warehouse.shipment.application.port.secondary.DepartmentServicePort;
import com.warehouse.shipment.infrastructure.adapter.primary.mapper.ShipmentRequestMapper;
import com.warehouse.shipment.infrastructure.adapter.primary.mapper.ShipmentResponseMapper;
import com.warehouse.shipment.infrastructure.adapter.primary.validator.ShipmentRequestValidator;
import org.junit.jupiter.api.Test;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import java.util.List;
import java.util.Map;

import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

class ShipmentInternalControllerTrackingNumbersTest {

    private final ShipmentPort shipmentPort = mock(ShipmentPort.class);

    private final MockMvc mockMvc = MockMvcBuilders.standaloneSetup(new ShipmentInternalController(this.shipmentPort,
                    mock(ShipmentRequestValidator.class), mock(ShipmentRequestMapper.class),
                    mock(ShipmentResponseMapper.class), mock(DepartmentServicePort.class)))
            .build();

    @Test
    void shouldReturnTrackingNumbersOfKnownShipments() throws Exception {
        when(this.shipmentPort.loadTrackingNumbers(List.of(new ShipmentId(8848895274846433832L), new ShipmentId(11L))))
                .thenReturn(Map.of(new ShipmentId(8848895274846433832L), new TrackingNumber("KT1-2027-0001")));

        this.mockMvc.perform(get("/shipments/tracking-numbers?shipmentIds=8848895274846433832,11"))
                .andExpect(status().isOk())
                .andExpect(content().json("{\"8848895274846433832\": \"KT1-2027-0001\"}", true));
    }
}
