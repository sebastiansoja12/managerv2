package com.warehouse.deliveryreturn;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.content;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.header;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.method;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.requestTo;
import static org.springframework.test.web.client.response.MockRestResponseCreators.withServerError;
import static org.springframework.test.web.client.response.MockRestResponseCreators.withSuccess;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.UUID;

import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.springframework.core.io.ClassPathResource;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.http.MediaType;
import org.springframework.test.web.client.MockRestServiceServer;
import org.springframework.web.client.RestClient;

import com.warehouse.auth.CurrentUserApiService;
import com.warehouse.auth.infrastructure.dto.CurrentUserAuthenticationDto;
import com.warehouse.commonassets.identificator.ProcessId;
import com.warehouse.commonassets.identificator.ShipmentId;
import com.warehouse.deliveryreturn.domain.vo.ReturnToken;
import com.warehouse.deliveryreturn.domain.vo.ReturnTokenValidationRequest;
import com.warehouse.deliveryreturn.domain.vo.ReturnTokenValidationResult;
import com.warehouse.deliveryreturn.infrastructure.adapter.secondary.ReturnTokenServiceAdapter;
import com.warehouse.process.ProcessHubEventPublisher;
import com.warehouse.process.infrastructure.event.ReturnTokenValidationCommunicationEvent;
import com.warehouse.process.infrastructure.event.ProcessLogEvent;

class ReturnTokenValidationContractTest {

    private static final ShipmentId SHIPMENT_ID = new ShipmentId(6805406359141427429L);
    private static final ProcessId PROCESS_ID = new ProcessId(UUID.fromString("6f1c2b8e-3d4a-4f5b-9c6d-7e8f9a0b1c2d"));

    @Test
    void shouldSendValidationRequestAndReadResponseInReturningTrackManagerContractShape() throws IOException {
        final RestClient.Builder restClientBuilder = RestClient.builder().baseUrl("http://returning");
        final MockRestServiceServer server = MockRestServiceServer.bindTo(restClientBuilder).build();
        final CurrentUserApiService currentUserApiService = mock(CurrentUserApiService.class);
        final ProcessHubEventPublisher processHubEventPublisher = mock(ProcessHubEventPublisher.class);
        when(currentUserApiService.getCurrentUserAuthentication())
                .thenReturn(new CurrentUserAuthenticationDto("caller-token", null));
        final ReturnTokenServiceAdapter adapter = new ReturnTokenServiceAdapter(restClientBuilder.build(),
                processHubEventPublisher, currentUserApiService);
        server.expect(requestTo("http://returning/v1/api/returns/token/validate"))
                .andExpect(method(HttpMethod.POST))
                .andExpect(header(HttpHeaders.AUTHORIZATION, "Bearer caller-token"))
                .andExpect(content().json(contract("contract/return-token-validation-request.json"), true))
                .andRespond(withSuccess(contract("contract/return-token-validation-response.json"),
                        MediaType.APPLICATION_JSON));

        final ReturnTokenValidationResult result = adapter.validate(new ReturnTokenValidationRequest(
                PROCESS_ID, SHIPMENT_ID, new ReturnToken("123456")));

        assertThat(result).isEqualTo(ReturnTokenValidationResult.valid(SHIPMENT_ID));
        server.verify();
        final ArgumentCaptor<ProcessLogEvent> event = ArgumentCaptor.forClass(ProcessLogEvent.class);
        verify(processHubEventPublisher).publish(event.capture());
        assertThat(((ReturnTokenValidationCommunicationEvent) event.getValue()).getRequest())
                .contains("processId=" + PROCESS_ID.value())
                .doesNotContain("123456");
    }

    @Test
    void shouldRecordFaultWithoutResponseWhenReturningTrackManagerFails() {
        final RestClient.Builder restClientBuilder = RestClient.builder().baseUrl("http://returning");
        final MockRestServiceServer server = MockRestServiceServer.bindTo(restClientBuilder).build();
        final CurrentUserApiService currentUserApiService = mock(CurrentUserApiService.class);
        when(currentUserApiService.getCurrentUserAuthentication())
                .thenReturn(new CurrentUserAuthenticationDto("caller-token", null));
        final ProcessHubEventPublisher processHubEventPublisher = mock(ProcessHubEventPublisher.class);
        final ReturnTokenServiceAdapter adapter = new ReturnTokenServiceAdapter(restClientBuilder.build(),
                processHubEventPublisher, currentUserApiService);
        server.expect(requestTo("http://returning/v1/api/returns/token/validate")).andRespond(withServerError());

        final ReturnTokenValidationResult result = adapter.validate(new ReturnTokenValidationRequest(
                PROCESS_ID, SHIPMENT_ID, new ReturnToken("123456")));

        assertThat(result.valid()).isFalse();
        final ArgumentCaptor<ProcessLogEvent> event = ArgumentCaptor.forClass(ProcessLogEvent.class);
        verify(processHubEventPublisher).publish(event.capture());
        final ReturnTokenValidationCommunicationEvent communication = (ReturnTokenValidationCommunicationEvent) event.getValue();
        assertThat(communication.getResponse()).isNull();
        assertThat(communication.getFaultDescription()).isNotBlank();
    }

    private String contract(final String path) throws IOException {
        return new ClassPathResource(path).getContentAsString(StandardCharsets.UTF_8);
    }
}
