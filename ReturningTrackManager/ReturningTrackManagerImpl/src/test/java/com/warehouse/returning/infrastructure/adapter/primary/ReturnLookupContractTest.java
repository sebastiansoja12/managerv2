package com.warehouse.returning.infrastructure.adapter.primary;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.util.Set;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.mockito.ArgumentCaptor;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import com.warehouse.returning.application.port.primary.ReturnPort;
import com.warehouse.returning.application.service.ReturnProcessingFixture;
import com.warehouse.returning.domain.enumeration.ReturnLookupOutcome;
import com.warehouse.returning.domain.model.ReturnStatus;
import com.warehouse.returning.domain.vo.DecodedApiOperator;
import com.warehouse.returning.domain.vo.DepartmentId;
import com.warehouse.returning.domain.vo.DeviceId;
import com.warehouse.returning.domain.vo.OperatorId;
import com.warehouse.returning.domain.vo.ReturnLookupQuery;
import com.warehouse.returning.domain.vo.ReturnLookupResult;
import com.warehouse.returning.domain.vo.ReturnToken;
import com.warehouse.returning.domain.vo.ShipmentId;
import com.warehouse.returning.domain.vo.UserId;
import com.warehouse.returning.infrastructure.adapter.secondary.security.CurrentUserService;

class ReturnLookupContractTest {

    private static final String REQUEST = "{\"shipmentId\":456,\"returnToken\":\"123456\",\"deviceId\":\"TL:1\"}";

    private final ReturnPort returnPort = mock(ReturnPort.class);
    private final CurrentUserService currentUserService = mock(CurrentUserService.class);
    private final MockMvc mockMvc = MockMvcBuilders
            .standaloneSetup(new ReturnController(returnPort, Set.of(), currentUserService))
            .build();

    @Test
    void shouldAnswerFoundReturnWithItsShipmentsAndPackageId() throws Exception {
        givenCaller();
        when(returnPort.lookup(any(ReturnLookupQuery.class))).thenReturn(new ReturnLookupResult(
                ReturnLookupOutcome.FOUND, ReturnProcessingFixture.returning(ReturnStatus.CREATED)));

        mockMvc.perform(post("/returns/lookup").contentType(MediaType.APPLICATION_JSON).content(REQUEST))
                .andExpect(status().isOk())
                .andExpect(content().json("{\"shipmentId\":456,\"returnShipmentId\":789,\"returnPackageId\":123}", true));

        final ArgumentCaptor<ReturnLookupQuery> query = ArgumentCaptor.forClass(ReturnLookupQuery.class);
        verify(returnPort).lookup(query.capture());
        assertThat(query.getValue()).isEqualTo(new ReturnLookupQuery(
                new ShipmentId(456L), new ReturnToken("123456"), new DeviceId("TL:1"), new DepartmentId(3L), new OperatorId(7L)));
    }

    @Test
    void shouldLookUpByTokenOnlyWhenShipmentIsNull() throws Exception {
        givenCaller();
        when(returnPort.lookup(any(ReturnLookupQuery.class))).thenReturn(new ReturnLookupResult(
                ReturnLookupOutcome.NOT_FOUND, null));

        mockMvc.perform(post("/returns/lookup").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"shipmentId\":null,\"returnToken\":\"123456\",\"deviceId\":\"TL:1\"}"))
                .andExpect(status().isNotFound());

        final ArgumentCaptor<ReturnLookupQuery> query = ArgumentCaptor.forClass(ReturnLookupQuery.class);
        verify(returnPort).lookup(query.capture());
        assertThat(query.getValue().scannedShipmentId()).isNull();
    }

    @Test
    void shouldKeepMissingDeviceIdNull() throws Exception {
        givenCaller();
        when(returnPort.lookup(any(ReturnLookupQuery.class))).thenReturn(new ReturnLookupResult(
                ReturnLookupOutcome.NOT_FOUND, null));

        mockMvc.perform(post("/returns/lookup").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"shipmentId\":456,\"returnToken\":\"123456\"}"))
                .andExpect(status().isNotFound());

        final ArgumentCaptor<ReturnLookupQuery> query = ArgumentCaptor.forClass(ReturnLookupQuery.class);
        verify(returnPort).lookup(query.capture());
        assertThat(query.getValue().deviceId()).isNull();
    }

    @ParameterizedTest
    @CsvSource({"NOT_FOUND,404", "ALREADY_COLLECTED,409", "TOO_MANY_ATTEMPTS,429", "UNAVAILABLE,503"})
    void shouldMapFailureOutcomeToStatusWithEmptyBody(final ReturnLookupOutcome outcome, final int expectedStatus)
            throws Exception {
        givenCaller();
        when(returnPort.lookup(any(ReturnLookupQuery.class))).thenReturn(new ReturnLookupResult(outcome, null));

        mockMvc.perform(post("/returns/lookup").contentType(MediaType.APPLICATION_JSON).content(REQUEST))
                .andExpect(status().is(expectedStatus))
                .andExpect(content().string(""));
    }

    private void givenCaller() {
        when(currentUserService.currentOperator()).thenReturn(new DecodedApiOperator(new UserId(1L),
                new DepartmentId(3L), new OperatorId(7L), "operator"));
    }
}
