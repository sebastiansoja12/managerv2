package com.warehouse.returning.infrastructure.adapter.primary;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.util.List;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import com.warehouse.commonassets.identificator.OperatorId;
import com.warehouse.commonassets.identificator.TrackingNumber;
import com.warehouse.exceptionhandler.ExceptionHandler;
import com.warehouse.returning.application.port.primary.ClientReturnRequestPort;
import com.warehouse.returning.application.port.primary.command.ConfirmReturnRequestCommand;
import com.warehouse.returning.application.port.primary.command.RequestReturnCodeCommand;
import com.warehouse.returning.application.port.primary.result.ClientReturnCreated;
import com.warehouse.returning.domain.enumeration.ReasonCode;
import com.warehouse.returning.domain.exception.ReturnRequestCodeExpiredException;
import com.warehouse.returning.domain.vo.ReturnRequestCodeValue;
import com.warehouse.returning.domain.vo.ReturnRequestOperator;
import com.warehouse.returning.domain.vo.ReturnToken;

class ClientReturnRequestControllerTest {

    private final ClientReturnRequestPort port = mock(ClientReturnRequestPort.class);
    private MockMvc http;

    @BeforeEach
    void setUp() {
        http = MockMvcBuilders.standaloneSetup(new ClientReturnRequestController(port))
                .setControllerAdvice(new ExceptionHandler())
                .build();
    }

    @Test
    void shouldListOperatorsAcceptingReturns() throws Exception {
        when(port.findOperators()).thenReturn(List.of(new ReturnRequestOperator(new OperatorId(7L), "Fast Parcel")));

        http.perform(get("/public/return-requests/operators"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].operatorId.value").value(7))
                .andExpect(jsonPath("$[0].name").value("Fast Parcel"));
    }

    @Test
    void shouldAcceptCodeRequestWith202() throws Exception {
        http.perform(post("/public/return-requests/codes").contentType(MediaType.APPLICATION_JSON).content("""
                        {"operatorId":{"value":7},"trackingNumber":{"value":"MGR-RET-1"},"email":"jan@x.pl"}
                        """))
                .andExpect(status().isAccepted())
                .andExpect(jsonPath("$.status").value("ACCEPTED"));

        verify(port).requestCode(new RequestReturnCodeCommand(new OperatorId(7L), new TrackingNumber("MGR-RET-1"),
                "jan@x.pl"));
    }

    @Test
    void shouldRejectBlankTrackingNumberWith400() throws Exception {
        http.perform(post("/public/return-requests/codes").contentType(MediaType.APPLICATION_JSON).content("""
                        {"operatorId":{"value":7},"trackingNumber":{"value":" "},"email":"jan@x.pl"}
                        """))
                .andExpect(status().isBadRequest());

        verifyNoInteractions(port);
    }

    @Test
    void shouldReturnCreatedReturn() throws Exception {
        when(port.confirm(any())).thenReturn(new ClientReturnCreated(new TrackingNumber("MGR-RET-1"),
                new TrackingNumber("MGR-RET-2"), new ReturnToken("ABC123")));

        http.perform(post("/public/return-requests/codes/verifications").contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"operatorId":{"value":7},"trackingNumber":{"value":"MGR-RET-1"},"code":"123456","reasonCode":"DAMAGED"}
                                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.originalTrackingNumber.value").value("MGR-RET-1"))
                .andExpect(jsonPath("$.returnTrackingNumber.value").value("MGR-RET-2"))
                .andExpect(jsonPath("$.returnToken").value("ABC123"));

        verify(port).confirm(new ConfirmReturnRequestCommand(new OperatorId(7L), new TrackingNumber("MGR-RET-1"),
                new ReturnRequestCodeValue("123456"), ReasonCode.DAMAGED));
    }

    @Test
    void shouldDefaultReasonCode() throws Exception {
        when(port.confirm(any())).thenReturn(new ClientReturnCreated(new TrackingNumber("MGR-RET-1"),
                new TrackingNumber("MGR-RET-2"), new ReturnToken("ABC123")));

        http.perform(post("/public/return-requests/codes/verifications").contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"operatorId":{"value":7},"trackingNumber":{"value":"MGR-RET-1"},"code":"123456"}
                                """))
                .andExpect(status().isOk());

        final ArgumentCaptor<ConfirmReturnRequestCommand> command =
                ArgumentCaptor.forClass(ConfirmReturnRequestCommand.class);
        verify(port).confirm(command.capture());
        assertThat(command.getValue().reasonCode()).isEqualTo(ReasonCode.NO_LONGER_NEEDED);
    }

    @Test
    void shouldRejectMalformedCodeWith400() throws Exception {
        http.perform(post("/public/return-requests/codes/verifications").contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"operatorId":{"value":7},"trackingNumber":{"value":"MGR-RET-1"},"code":"12ab"}
                                """))
                .andExpect(status().isBadRequest());

        verifyNoInteractions(port);
    }

    @Test
    void shouldAnswerGoneForExpiredCode() throws Exception {
        doThrow(new ReturnRequestCodeExpiredException()).when(port).confirm(any());

        http.perform(post("/public/return-requests/codes/verifications").contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"operatorId":{"value":7},"trackingNumber":{"value":"MGR-RET-1"},"code":"123456"}
                                """))
                .andExpect(status().isGone());
    }
}
