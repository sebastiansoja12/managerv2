package com.warehouse.deliveryreturn;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.content;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.header;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.method;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.requestTo;
import static org.springframework.test.web.client.response.MockRestResponseCreators.withStatus;
import static org.springframework.test.web.client.response.MockRestResponseCreators.withSuccess;

import org.junit.jupiter.api.Test;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.test.web.client.MockRestServiceServer;
import org.springframework.web.client.RestClient;

import com.warehouse.auth.CurrentUserApiService;
import com.warehouse.auth.infrastructure.dto.CurrentUserAuthenticationDto;
import com.warehouse.commonassets.identificator.DeviceId;
import com.warehouse.commonassets.identificator.ShipmentId;
import com.warehouse.deliveryreturn.domain.enumeration.ReturnPickupLookupFailure;
import com.warehouse.deliveryreturn.domain.exception.ReturnPickupLookupException;
import com.warehouse.deliveryreturn.domain.vo.ReturnLookupResult;
import com.warehouse.deliveryreturn.domain.vo.ReturnToken;
import com.warehouse.deliveryreturn.infrastructure.adapter.secondary.ReturnLookupServiceAdapter;

class ReturnLookupContractTest {

    private static final String URL = "http://returning/v1/api/returns/lookup";

    private final RestClient.Builder restClientBuilder = RestClient.builder().baseUrl("http://returning");
    private final MockRestServiceServer server = MockRestServiceServer.bindTo(restClientBuilder).build();
    private final CurrentUserApiService currentUserApiService = mock(CurrentUserApiService.class);
    private final ReturnLookupServiceAdapter adapter =
            new ReturnLookupServiceAdapter(restClientBuilder.build(), currentUserApiService);

    ReturnLookupContractTest() {
        when(currentUserApiService.getCurrentUserAuthentication())
                .thenReturn(new CurrentUserAuthenticationDto("caller-token", null));
    }

    @Test
    void shouldSendLookupRequestAndReadResponseInReturningTrackManagerContractShape() {
        server.expect(requestTo(URL))
                .andExpect(method(HttpMethod.POST))
                .andExpect(header(HttpHeaders.AUTHORIZATION, "Bearer caller-token"))
                .andExpect(content().json("{\"shipmentId\":7,\"returnToken\":\"012345\",\"deviceId\":\"TL:1\"}", true))
                .andRespond(withSuccess("{\"shipmentId\":7,\"returnShipmentId\":42,\"returnPackageId\":3}",
                        MediaType.APPLICATION_JSON));

        final ReturnLookupResult result = adapter.lookup(new ShipmentId(7L), new ReturnToken("012345"), new DeviceId("TL:1"));

        assertThat(result).isEqualTo(new ReturnLookupResult(new ShipmentId(7L), new ShipmentId(42L)));
        server.verify();
    }

    @Test
    void shouldSendNullShipmentIdWhenNothingScanned() {
        server.expect(requestTo(URL))
                .andExpect(content().json("{\"returnToken\":\"012345\",\"deviceId\":\"TL:1\"}"))
                .andRespond(withSuccess("{\"shipmentId\":7,\"returnShipmentId\":42,\"returnPackageId\":3}",
                        MediaType.APPLICATION_JSON));

        final ReturnLookupResult result = adapter.lookup(null, new ReturnToken("012345"), new DeviceId("TL:1"));

        assertThat(result.returnShipmentId()).isEqualTo(new ShipmentId(42L));
        server.verify();
    }

    @Test
    void shouldSendNullDeviceIdWhenNoneGiven() {
        server.expect(requestTo(URL))
                .andExpect(content().json("{\"shipmentId\":7,\"returnToken\":\"012345\",\"deviceId\":null}", true))
                .andRespond(withSuccess("{\"shipmentId\":7,\"returnShipmentId\":42,\"returnPackageId\":3}",
                        MediaType.APPLICATION_JSON));

        adapter.lookup(new ShipmentId(7L), new ReturnToken("012345"), null);

        server.verify();
    }

    @Test
    void shouldMapNotFound() {
        expectFailure(HttpStatus.NOT_FOUND, ReturnPickupLookupFailure.NOT_FOUND);
    }

    @Test
    void shouldMapConflictToAlreadyCollected() {
        expectFailure(HttpStatus.CONFLICT, ReturnPickupLookupFailure.ALREADY_COLLECTED);
    }

    @Test
    void shouldMapTooManyRequests() {
        expectFailure(HttpStatus.TOO_MANY_REQUESTS, ReturnPickupLookupFailure.TOO_MANY_ATTEMPTS);
    }

    @Test
    void shouldMapServerErrorToUnavailable() {
        expectFailure(HttpStatus.INTERNAL_SERVER_ERROR, ReturnPickupLookupFailure.UNAVAILABLE);
    }

    private void expectFailure(final HttpStatus status, final ReturnPickupLookupFailure failure) {
        server.expect(requestTo(URL)).andRespond(withStatus(status));

        assertThatThrownBy(() -> adapter.lookup(new ShipmentId(7L), new ReturnToken("012345"), new DeviceId("TL:1")))
                .isInstanceOf(ReturnPickupLookupException.class)
                .hasFieldOrPropertyWithValue("failure", failure);
    }
}
