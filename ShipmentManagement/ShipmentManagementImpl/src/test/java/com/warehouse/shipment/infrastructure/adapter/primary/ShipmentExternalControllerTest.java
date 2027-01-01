package com.warehouse.shipment.infrastructure.adapter.primary;

import com.warehouse.commonassets.identificator.BillingCustomerId;
import com.warehouse.commonassets.identificator.ExternalId;
import com.warehouse.exceptionhandler.ExceptionHandler;
import com.warehouse.shipment.application.port.primary.ShipmentCustomerPort;
import com.warehouse.shipment.application.port.primary.ShipmentPort;
import com.warehouse.shipment.application.port.primary.command.ShipmentCreateCommand;
import com.warehouse.shipment.application.port.primary.result.ShipmentCreateResponse;
import com.warehouse.shipment.domain.exception.BillingCustomerNotActiveException;
import com.warehouse.shipment.domain.exception.enumeration.ErrorCode;
import com.warehouse.shipment.domain.helper.Result;
import com.warehouse.shipment.infrastructure.adapter.primary.mapper.ShipmentRequestMapper;
import com.warehouse.shipment.infrastructure.adapter.primary.validator.ShipmentRequestValidatorImpl;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.mockito.ArgumentCaptor;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import java.time.Duration;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

class ShipmentExternalControllerTest {

    private static final String PATH = "/external/v1/shipments";

    private static final BillingCustomerId CUSTOMER_ID = new BillingCustomerId(55L);

    private static final UUID EXTERNAL_ID = UUID.fromString("5f0c2b3e-4a51-4c6e-9b7d-2f1e8a9c0d11");

    private static final String BODY = """
            {"shipment":{
              "sender":{"firstName":"Jan","lastName":"Nowak","email":"jan@test.pl","telephoneNumber":"123456789",
                "city":"Katowice","postalCode":"40-001","street":"Mariacka 1"},
              "recipient":{"firstName":"Anna","lastName":"Kowalska","email":"anna@test.pl",
                "telephoneNumber":"987654321","city":"Gliwice","postalCode":"44-100","street":"Zwycięstwa 2"},
              "dimensions":{"length":10,"width":10,"height":10,"unit":"CM"},
              "weight":{"value":1,"unit":"KG"}}}""";

    private ShipmentPort shipmentPort;

    private ShipmentCustomerPort shipmentCustomerPort;

    private MockMvc mockMvc;

    @BeforeEach
    void setUp() {
        this.shipmentPort = mock(ShipmentPort.class);
        this.shipmentCustomerPort = mock(ShipmentCustomerPort.class);
        final ShipmentRequestMapper requestMapper = mock(ShipmentRequestMapper.class);
        when(this.shipmentCustomerPort.currentActiveCustomer()).thenReturn(CUSTOMER_ID);
        when(requestMapper.mapExternalCreateRequest(any())).thenAnswer(invocation -> new ShipmentCreateCommand());
        this.mockMvc = MockMvcBuilders.standaloneSetup(new ShipmentExternalController(this.shipmentPort,
                        this.shipmentCustomerPort, new ShipmentRequestValidatorImpl(), requestMapper,
                        2, Duration.ofMinutes(10)))
                .setControllerAdvice(new ExceptionHandler())
                .build();
    }

    @Test
    void shouldCreateShipmentForCustomerOfApiKey() throws Exception {
        givenShipped(true);

        create(BODY)
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.externalId").value(EXTERNAL_ID.toString()))
                .andExpect(jsonPath("$.trackingNumber").value("TRK-1"))
                .andExpect(jsonPath("$.paymentPath").value("/external/v1/payments/TRK-1"));

        final ArgumentCaptor<ShipmentCreateCommand> command = ArgumentCaptor.forClass(ShipmentCreateCommand.class);
        verify(this.shipmentPort).ship(command.capture());
        assertThat(command.getValue().getBillingCustomerId()).isEqualTo(CUSTOMER_ID);
    }

    @Test
    void shouldOmitPaymentPathWhenPaymentIsNotRequired() throws Exception {
        givenShipped(false);

        create(BODY)
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.paymentPath").doesNotExist());
    }

    @Test
    void shouldListValidationErrorsInProblem() throws Exception {
        create("{\"shipment\":{}}")
                .andExpect(status().isBadRequest())
                .andExpect(content().contentType(MediaType.APPLICATION_PROBLEM_JSON))
                .andExpect(jsonPath("$.code").value("SHIPMENT_VALIDATION"))
                .andExpect(jsonPath("$.errors.length()").value(3));

        verify(this.shipmentPort, never()).ship(any());
    }

    @Test
    void shouldReturnProblemWhenShipmentIsMissing() throws Exception {
        create("{}")
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.code").value("EMPTY_REQUEST"));
    }

    @ParameterizedTest
    @CsvSource({
            "RECIPIENT_ADDRESS_NOT_FOUND,400",
            "SHIPMENT_202,400",
            "SERVICE_UNAVAILABLE,503",
            "ROUTE_TRACKER_SERVICE_NOT_AVAILABLE,503"
    })
    void shouldReturnRefusalAsProblemWithItsCode(final ErrorCode errorCode, final int expectedStatus)
            throws Exception {
        when(this.shipmentPort.ship(any())).thenReturn(Result.failure(errorCode));

        create(BODY)
                .andExpect(status().is(expectedStatus))
                .andExpect(jsonPath("$.code").value(errorCode.name()))
                .andExpect(jsonPath("$.detail").value(errorCode.getMessage()));
    }

    @Test
    void shouldReturnProblemForBlockedCustomer() throws Exception {
        when(this.shipmentCustomerPort.currentActiveCustomer()).thenThrow(new BillingCustomerNotActiveException());

        create(BODY)
                .andExpect(status().isForbidden())
                .andExpect(jsonPath("$.code").value("BILLING_CUSTOMER_NOT_ACTIVE"));
    }

    @Test
    void shouldLimitRequestsPerCustomer() throws Exception {
        givenShipped(false);

        create(BODY).andExpect(status().isOk());
        create(BODY).andExpect(status().isOk());
        create(BODY)
                .andExpect(status().isTooManyRequests())
                .andExpect(jsonPath("$.code").value("RATE_LIMIT"));

        when(this.shipmentCustomerPort.currentActiveCustomer()).thenReturn(new BillingCustomerId(56L));
        create(BODY).andExpect(status().isOk());
    }

    private ResultActions create(final String body) throws Exception {
        return this.mockMvc.perform(post(PATH).contentType(MediaType.APPLICATION_JSON).content(body));
    }

    private void givenShipped(final boolean paymentRequired) {
        when(this.shipmentPort.ship(any())).thenReturn(Result.success(
                new ShipmentCreateResponse(new ExternalId<>(EXTERNAL_ID), "TRK-1", paymentRequired)));
    }
}
