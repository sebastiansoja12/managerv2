package com.warehouse.shipment.infrastructure.adapter.primary;

import com.warehouse.exceptionhandler.ExceptionHandler;
import com.warehouse.shipment.application.port.primary.ShipmentPort;
import com.warehouse.shipment.application.port.secondary.DepartmentServicePort;
import com.warehouse.shipment.domain.exception.enumeration.ErrorCode;
import com.warehouse.shipment.domain.helper.Result;
import com.warehouse.shipment.infrastructure.adapter.primary.mapper.ShipmentRequestMapper;
import com.warehouse.shipment.infrastructure.adapter.primary.mapper.ShipmentResponseMapper;
import com.warehouse.shipment.infrastructure.adapter.primary.validator.ShipmentRequestValidator;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EnumSource;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

class ShipmentInternalControllerCreateTest {

    private final ShipmentPort shipmentPort = mock(ShipmentPort.class);

    private final MockMvc mockMvc = MockMvcBuilders.standaloneSetup(new ShipmentInternalController(this.shipmentPort,
                    mock(ShipmentRequestValidator.class), mock(ShipmentRequestMapper.class),
                    mock(ShipmentResponseMapper.class), mock(DepartmentServicePort.class)))
            .setControllerAdvice(new ExceptionHandler())
            .build();

    @ParameterizedTest
    @EnumSource(ErrorCode.class)
    void shouldReturnProblemCodeWhenShipmentIsRejected(final ErrorCode errorCode) throws Exception {
        when(this.shipmentPort.ship(any())).thenReturn(Result.failure(errorCode));

        this.mockMvc.perform(post("/shipments").contentType(MediaType.APPLICATION_JSON).content("{}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.properties.code").value(errorCode.name()))
                .andExpect(jsonPath("$.detail").value(errorCode.getMessage()));
    }
}
