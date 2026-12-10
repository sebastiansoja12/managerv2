package com.warehouse.returning.infrastructure.adapter.secondary;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.content;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.header;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.method;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.requestTo;
import static org.springframework.test.web.client.response.MockRestResponseCreators.withNoContent;
import static org.springframework.test.web.client.response.MockRestResponseCreators.withServerError;
import static org.springframework.test.web.client.response.MockRestResponseCreators.withStatus;
import static org.springframework.test.web.client.response.MockRestResponseCreators.withSuccess;

import java.time.Duration;
import java.time.Instant;
import java.util.List;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.test.web.client.MockRestServiceServer;
import org.springframework.web.client.RestClient;

import com.warehouse.returning.AuthenticatedCaller;
import com.warehouse.returning.application.service.ReturnProcessingFixture;
import com.warehouse.returning.domain.vo.DeviceId;
import com.warehouse.returning.domain.vo.OperatorId;
import com.warehouse.returning.infrastructure.adapter.secondary.security.CurrentUserService;
import com.warehouse.returning.domain.model.ReturnPackage;
import com.warehouse.returning.domain.model.ReturnStatus;
import com.warehouse.returning.domain.exception.ReturnTokenIssuanceException;
import com.warehouse.returning.domain.vo.IssuedReturnToken;
import com.warehouse.returning.domain.vo.ReturnToken;
import com.warehouse.returning.infrastructure.adapter.secondary.resilience.ResilientCallExecutor;
import com.warehouse.returning.infrastructure.adapter.secondary.resilience.TransientFailure;

import io.github.resilience4j.circuitbreaker.CircuitBreakerRegistry;
import io.github.resilience4j.retry.RetryConfig;
import io.github.resilience4j.retry.RetryRegistry;
import com.warehouse.returning.domain.enumeration.ReturnLookupOutcome;
import com.warehouse.returning.domain.vo.ReturnTokenLookup;
import com.warehouse.returning.domain.vo.ReturnTokenValidation;
import com.warehouse.returning.domain.vo.ShipmentId;

class ReturnTokenServiceAdapterTest {

    private static final ShipmentId SHIPMENT_ID = new ShipmentId(456L);
    private static final ReturnToken RETURN_TOKEN = new ReturnToken("123456");

    private final RestClient.Builder restClientBuilder = RestClient.builder().baseUrl("http://delivery-protection");
    private final MockRestServiceServer server = MockRestServiceServer.bindTo(restClientBuilder).build();
    private final ReturnTokenServiceAdapter adapter = new ReturnTokenServiceAdapter(restClientBuilder.build(),
            new ResilientCallExecutor(CircuitBreakerRegistry.ofDefaults(), RetryRegistry.of(RetryConfig.custom()
                    .maxAttempts(2)
                    .waitDuration(Duration.ofMillis(1))
                    .retryOnException(new TransientFailure())
                    .build())), new CurrentUserService());

    @BeforeEach
    void setUp() {
        AuthenticatedCaller.authenticate(new OperatorId(7L));
    }

    @AfterEach
    void tearDown() {
        AuthenticatedCaller.clear();
    }

    @Test
    void shouldIssueCodesForNewReturns() {
        final ReturnPackage returnPackage = ReturnProcessingFixture.returning(ReturnStatus.CREATED);
        server.expect(requestTo("http://delivery-protection/v1/api/return-tokens/issuances"))
                .andExpect(method(HttpMethod.POST))
                .andExpect(header(HttpHeaders.AUTHORIZATION, "Bearer caller-token"))
                .andExpect(content().json(
                        "{\"returns\":[{\"shipmentId\":{\"value\":789},\"departmentId\":{\"value\":3}}]}", true))
                .andRespond(withSuccess("""
                        {"tokens":[{"token":"654321","shipmentId":{"value":789},
                        "expiresAt":"2026-12-10T10:00:00Z"}]}""", MediaType.APPLICATION_JSON));

        final List<IssuedReturnToken> issuedTokens = adapter.issue(List.of(returnPackage));

        assertThat(issuedTokens).containsExactly(new IssuedReturnToken(ReturnProcessingFixture.RETURN_SHIPMENT_ID,
                new ReturnToken("654321"),
                Instant.parse("2026-12-10T10:00:00Z")));
    }

    @Test
    void shouldRetryIssuanceAfterTransientFailure() {
        final ReturnPackage returnPackage = ReturnProcessingFixture.returning(ReturnStatus.CREATED);
        server.expect(requestTo("http://delivery-protection/v1/api/return-tokens/issuances"))
                .andRespond(withServerError());
        server.expect(requestTo("http://delivery-protection/v1/api/return-tokens/issuances"))
                .andRespond(withSuccess("""
                        {"tokens":[{"token":"654321","shipmentId":{"value":456},
                        "expiresAt":"2026-12-10T10:00:00Z"}]}""", MediaType.APPLICATION_JSON));

        assertThat(adapter.issue(List.of(returnPackage))).hasSize(1);
        server.verify();
    }

    @Test
    void shouldFailIssuanceWhenDeliveryProtectionStaysUnavailable() {
        final List<ReturnPackage> returnPackages = List.of(ReturnProcessingFixture.returning(ReturnStatus.CREATED));
        server.expect(requestTo("http://delivery-protection/v1/api/return-tokens/issuances"))
                .andRespond(withServerError());
        server.expect(requestTo("http://delivery-protection/v1/api/return-tokens/issuances"))
                .andRespond(withServerError());

        assertThatThrownBy(() -> adapter.issue(returnPackages)).isInstanceOf(ReturnTokenIssuanceException.class);
        server.verify();
    }

    @Test
    void shouldRevokeCodesAsCompensation() {
        server.expect(requestTo("http://delivery-protection/v1/api/return-tokens/revocations"))
                .andExpect(method(HttpMethod.POST))
                .andExpect(header(HttpHeaders.AUTHORIZATION, "Bearer caller-token"))
                .andExpect(content().json("{\"shipmentIds\":[{\"value\":456}]}", true))
                .andRespond(withNoContent());

        adapter.revoke(List.of(SHIPMENT_ID));

        server.verify();
    }

    @Test
    void shouldRedeemCodeInDeliveryProtectionOnCallerBehalf() {
        server.expect(requestTo("http://delivery-protection/v1/api/return-tokens/redeem"))
                .andExpect(method(HttpMethod.POST))
                .andExpect(header(HttpHeaders.AUTHORIZATION, "Bearer caller-token"))
                .andExpect(content().json("{\"shipmentId\":{\"value\":456},\"token\":\"123456\"}", true))
                .andRespond(withNoContent());

        final ReturnTokenValidation validation = adapter.redeem(SHIPMENT_ID, RETURN_TOKEN);

        assertThat(validation).isEqualTo(ReturnTokenValidation.valid(SHIPMENT_ID));
        server.verify();
    }

    @Test
    void shouldCarryFaultDescriptionWhenRedemptionRejected() {
        server.expect(requestTo("http://delivery-protection/v1/api/return-tokens/redeem"))
                .andRespond(withStatus(HttpStatus.CONFLICT).contentType(MediaType.APPLICATION_JSON)
                        .body("{\"verified\":false,\"status\":\"CONSUMED\"}"));

        assertThat(adapter.redeem(SHIPMENT_ID, RETURN_TOKEN)).isEqualTo(
                ReturnTokenValidation.invalid(SHIPMENT_ID, "Return token rejected by delivery protection"));
    }

    @Test
    void shouldCarryFaultDescriptionWhenDeliveryProtectionUnavailable() {
        server.expect(requestTo("http://delivery-protection/v1/api/return-tokens/redeem"))
                .andRespond(withServerError());

        final ReturnTokenValidation validation = adapter.redeem(SHIPMENT_ID, RETURN_TOKEN);

        assertThat(validation.valid()).isFalse();
        assertThat(validation.faultDescription()).isNotEmpty();
    }

    @Test
    void shouldLookUpReturnShipmentByTokenOnCallerBehalf() {
        server.expect(requestTo("http://delivery-protection/v1/api/return-tokens/lookup"))
                .andExpect(method(HttpMethod.POST))
                .andExpect(header(HttpHeaders.AUTHORIZATION, "Bearer caller-token"))
                .andExpect(content().json("{\"token\":\"123456\",\"deviceId\":\"TL:1\"}", true))
                .andRespond(withSuccess("{\"shipmentId\":{\"value\":42}}", MediaType.APPLICATION_JSON));

        assertThat(adapter.lookup(RETURN_TOKEN, new DeviceId("TL:1"))).isEqualTo(
                new ReturnTokenLookup(ReturnLookupOutcome.FOUND, new ShipmentId(42L)));
        server.verify();
    }

    @ParameterizedTest
    @CsvSource({"404,NOT_FOUND", "409,ALREADY_COLLECTED", "429,TOO_MANY_ATTEMPTS", "500,UNAVAILABLE"})
    void shouldMapLookupFailureToOutcomeWithoutRetrying(final int status, final ReturnLookupOutcome outcome) {
        server.expect(requestTo("http://delivery-protection/v1/api/return-tokens/lookup"))
                .andRespond(withStatus(HttpStatus.valueOf(status)));

        assertThat(adapter.lookup(RETURN_TOKEN, new DeviceId("TL:1"))).isEqualTo(new ReturnTokenLookup(outcome, null));
        server.verify();
    }

    @Test
    void shouldReportUnavailableWhenLookupAnswerHasNoShipment() {
        server.expect(requestTo("http://delivery-protection/v1/api/return-tokens/lookup"))
                .andRespond(withNoContent());

        assertThat(adapter.lookup(RETURN_TOKEN, new DeviceId("TL:1")).outcome()).isEqualTo(ReturnLookupOutcome.UNAVAILABLE);
    }
}
