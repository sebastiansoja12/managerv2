package com.warehouse.deliveryreturn;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.content;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.header;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.method;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.requestTo;
import static org.springframework.test.web.client.response.MockRestResponseCreators.withSuccess;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.UUID;

import org.junit.jupiter.api.Test;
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

class ReturnTokenValidationContractTest {

    private static final ShipmentId SHIPMENT_ID = new ShipmentId(6805406359141427429L);

    @Test
    void shouldSendValidationRequestAndReadResponseInReturningTrackManagerContractShape() throws IOException {
        final RestClient.Builder restClientBuilder = RestClient.builder().baseUrl("http://returning");
        final MockRestServiceServer server = MockRestServiceServer.bindTo(restClientBuilder).build();
        final CurrentUserApiService currentUserApiService = mock(CurrentUserApiService.class);
        when(currentUserApiService.getCurrentUserAuthentication())
                .thenReturn(new CurrentUserAuthenticationDto("caller-token", null));
        final ReturnTokenServiceAdapter adapter = ReturnTokenServiceAdapter.builder()
                .restClient(RestClient.builder().baseUrl("http://return-token-service").build())
                .returningTrackManagerClient(restClientBuilder.build())
                .processHubEventPublisher(mock(ProcessHubEventPublisher.class))
                .currentUserApiService(currentUserApiService)
                .build();
        server.expect(requestTo("http://returning/v1/api/returns/token/validate"))
                .andExpect(method(HttpMethod.POST))
                .andExpect(header(HttpHeaders.AUTHORIZATION, "Bearer caller-token"))
                .andExpect(content().json(contract("contract/return-token-validation-request.json"), true))
                .andRespond(withSuccess(contract("contract/return-token-validation-response.json"),
                        MediaType.APPLICATION_JSON));

        final ReturnTokenValidationResult result = adapter.validate(new ReturnTokenValidationRequest(
                new ProcessId(UUID.randomUUID()), SHIPMENT_ID, new ReturnToken("123456")));

        assertThat(result).isEqualTo(ReturnTokenValidationResult.valid(SHIPMENT_ID));
        server.verify();
    }

    private String contract(final String path) throws IOException {
        return new ClassPathResource(path).getContentAsString(StandardCharsets.UTF_8);
    }
}
