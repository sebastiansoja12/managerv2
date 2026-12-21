package com.warehouse.deliveryhandover.infrastructure.adapter.secondary;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.atLeastOnce;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.content;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.header;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.method;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.requestTo;
import static org.springframework.test.web.client.response.MockRestResponseCreators.withStatus;
import static org.springframework.test.web.client.response.MockRestResponseCreators.withSuccess;

import java.io.IOException;
import java.net.InetSocketAddress;
import java.time.Duration;
import java.util.List;
import java.util.UUID;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.TimeUnit;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EnumSource;
import org.junit.jupiter.params.provider.ValueSource;
import org.mockito.ArgumentCaptor;
import org.springframework.http.HttpMethod;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.test.web.client.ExpectedCount;
import org.springframework.test.web.client.MockRestServiceServer;
import org.springframework.web.client.RestClient;

import com.sun.net.httpserver.HttpServer;
import com.warehouse.auth.CurrentUserApiService;
import com.warehouse.auth.infrastructure.dto.CurrentUserAuthenticationDto;
import com.warehouse.commonassets.enumeration.ProcessType;
import com.warehouse.commonassets.enumeration.ServiceType;
import com.warehouse.commonassets.identificator.ProcessId;
import com.warehouse.commonassets.identificator.ShipmentId;
import com.warehouse.commonassets.resilience.ResiliencePolicy;
import com.warehouse.commonassets.resilience.ResilientCallExecutor;
import com.warehouse.deliveryhandover.configuration.DeliveryHandoverConfiguration;
import com.warehouse.deliveryhandover.domain.enumeration.HandoverTokenCheck;
import com.warehouse.deliveryhandover.domain.vo.HandoverCode;
import com.warehouse.process.ProcessHubEventPublisher;
import com.warehouse.process.infrastructure.event.HandoverTokenVerificationCommunicationEvent;
import com.warehouse.process.infrastructure.event.ProcessLogEvent;
import com.warehouse.xmlconverter.ObjectConvertToStringService;

class HandoverTokenServiceAdapterTest {

    private static final String REDEEM_URL = "http://delivery-protection/v1/api/handover-tokens/redeem";
    private static final ProcessId PROCESS_ID = new ProcessId(UUID.fromString("0b9a1f2e-6c4d-4a7e-8f11-3d2c1b0a9e87"));
    private static final ShipmentId SHIPMENT_ID = new ShipmentId(7L);
    private static final HandoverCode CODE = new HandoverCode("493817");
    private static final String BEARER_TOKEN = "jwt-of-current-user";

    private final ProcessHubEventPublisher processHubEventPublisher = mock(ProcessHubEventPublisher.class);
    private final CurrentUserApiService currentUserApiService = mock(CurrentUserApiService.class);
    private MockRestServiceServer server;
    private HandoverTokenServiceAdapter adapter;
    private HttpServer stubServer;
    private CountDownLatch stubRelease;

    @BeforeEach
    void setUp() {
        when(currentUserApiService.getCurrentUserAuthentication())
                .thenReturn(new CurrentUserAuthenticationDto(BEARER_TOKEN, null));
        final RestClient.Builder builder = RestClient.builder().baseUrl("http://delivery-protection");
        server = MockRestServiceServer.bindTo(builder).build();
        adapter = new HandoverTokenServiceAdapter(builder.build(), executor(), processHubEventPublisher,
                currentUserApiService, new ObjectConvertToStringService());
    }

    @AfterEach
    void tearDown() {
        if (stubRelease != null) {
            stubRelease.countDown();
        }
        if (stubServer != null) {
            stubServer.stop(0);
        }
    }

    @ParameterizedTest
    @EnumSource(value = HandoverTokenCheck.class,
            names = {"CONFIRMED", "NOT_ISSUED", "CODE_REQUIRED", "INVALID", "EXPIRED", "LOCKED"})
    void shouldMapEveryVerificationFromDeliveryProtection(final HandoverTokenCheck expected) {
        server.expect(requestTo(REDEEM_URL))
                .andRespond(withSuccess("{\"result\":\"" + expected.name() + "\"}", MediaType.APPLICATION_JSON));

        final HandoverTokenCheck check = adapter.redeem(PROCESS_ID, SHIPMENT_ID, CODE, false);

        assertThat(check).isEqualTo(expected);
        server.verify();
    }

    @Test
    void shouldPostShipmentAndCodeWithBearerTokenOfCurrentUser() {
        server.expect(requestTo(REDEEM_URL))
                .andExpect(method(HttpMethod.POST))
                .andExpect(header("Authorization", "Bearer " + BEARER_TOKEN))
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_JSON))
                .andExpect(content().json("{\"shipmentId\":{\"value\":7},\"code\":\"493817\"}", true))
                .andRespond(withSuccess("{\"result\":\"CONFIRMED\"}", MediaType.APPLICATION_JSON));

        adapter.redeem(PROCESS_ID, SHIPMENT_ID, CODE, false);

        server.verify();
    }

    @Test
    void shouldPostWithoutCodeWhenCourierEnteredNone() {
        server.expect(requestTo(REDEEM_URL))
                .andExpect(content().json("{\"shipmentId\":{\"value\":7},\"code\":null}", true))
                .andRespond(withSuccess("{\"result\":\"CODE_REQUIRED\"}", MediaType.APPLICATION_JSON));

        final HandoverTokenCheck check = adapter.redeem(PROCESS_ID, SHIPMENT_ID, null, false);

        assertThat(check).isEqualTo(HandoverTokenCheck.CODE_REQUIRED);
        server.verify();
    }

    @ParameterizedTest
    @ValueSource(ints = {400, 401, 403, 404, 409, 429})
    void shouldRefuseWhenDeliveryProtectionAnswersClientError(final int status) {
        server.expect(requestTo(REDEEM_URL)).andRespond(withStatus(HttpStatus.valueOf(status)));

        final HandoverTokenCheck check = adapter.redeem(PROCESS_ID, SHIPMENT_ID, CODE, false);

        assertThat(check).isEqualTo(HandoverTokenCheck.REFUSED);
        assertThat(publishedEvent().getFaultDescription()).isEqualTo("HTTP " + status);
    }

    @ParameterizedTest
    @ValueSource(ints = {500, 502, 503, 504})
    void shouldReportUnavailableWhenDeliveryProtectionAnswersServerError(final int status) {
        server.expect(requestTo(REDEEM_URL)).andRespond(withStatus(HttpStatus.valueOf(status)));

        final HandoverTokenCheck check = adapter.redeem(PROCESS_ID, SHIPMENT_ID, CODE, false);

        assertThat(check).isEqualTo(HandoverTokenCheck.UNAVAILABLE);
        assertThat(publishedEvent().getFaultDescription()).isEqualTo("HTTP " + status);
    }

    @Test
    void shouldReportUnavailableOnConnectionError() {
        server.expect(requestTo(REDEEM_URL)).andRespond(request -> {
            throw new IOException("Connection refused");
        });

        final HandoverTokenCheck check = adapter.redeem(PROCESS_ID, SHIPMENT_ID, CODE, false);

        assertThat(check).isEqualTo(HandoverTokenCheck.UNAVAILABLE);
        assertThat(publishedEvent().getFaultDescription()).isEqualTo("ResourceAccessException");
    }

    @Test
    void shouldReportUnavailableWhenCircuitBreakerIsOpen() {
        server.expect(ExpectedCount.times(2), requestTo(REDEEM_URL))
                .andRespond(withStatus(HttpStatus.SERVICE_UNAVAILABLE));

        adapter.redeem(PROCESS_ID, SHIPMENT_ID, CODE, false);
        adapter.redeem(PROCESS_ID, SHIPMENT_ID, CODE, false);
        final HandoverTokenCheck check = adapter.redeem(PROCESS_ID, SHIPMENT_ID, CODE, true);

        assertThat(check).isEqualTo(HandoverTokenCheck.UNAVAILABLE);
        assertThat(publishedEvents()).hasSize(3);
        assertThat(publishedEvents().get(2).getFaultDescription()).isEqualTo("ServiceUnavailableException");
        server.verify();
    }

    @Test
    void shouldNotOpenCircuitBreakerOnClientErrors() {
        server.expect(ExpectedCount.times(4), requestTo(REDEEM_URL)).andRespond(withStatus(HttpStatus.TOO_MANY_REQUESTS));
        server.expect(requestTo(REDEEM_URL))
                .andRespond(withSuccess("{\"result\":\"CONFIRMED\"}", MediaType.APPLICATION_JSON));

        for (int attempt = 0; attempt < 4; attempt++) {
            assertThat(adapter.redeem(PROCESS_ID, SHIPMENT_ID, CODE, false)).isEqualTo(HandoverTokenCheck.REFUSED);
        }
        final HandoverTokenCheck check = adapter.redeem(PROCESS_ID, SHIPMENT_ID, CODE, false);

        assertThat(check).isEqualTo(HandoverTokenCheck.CONFIRMED);
        server.verify();
    }

    @ParameterizedTest
    @ValueSource(strings = {"{\"result\":\"SOMETHING_NEW\"}", "{\"result\":\"UNAVAILABLE\"}", "{\"result\":\"REFUSED\"}",
            "{\"result\":\"NOT_REQUIRED\"}", "{\"result\":null}", "{}", "{\"result\":", "not json"})
    void shouldRefuseUnreadableOrUnknownBodyWithoutOpeningCircuit(final String body) {
        server.expect(ExpectedCount.times(4), requestTo(REDEEM_URL))
                .andRespond(withSuccess(body, MediaType.APPLICATION_JSON));

        for (int attempt = 0; attempt < 4; attempt++) {
            assertThat(adapter.redeem(PROCESS_ID, SHIPMENT_ID, CODE, false)).isEqualTo(HandoverTokenCheck.REFUSED);
        }

        assertThat(publishedEvents()).hasSize(4);
        assertThat(publishedEvents().get(0).getFaultDescription()).startsWith("Unreadable response");
        assertThat(publishedEvents().get(0).getFaultDescription()).doesNotContain(body);
        server.verify();
    }

    @Test
    void shouldRefuseEmptyBody() {
        server.expect(requestTo(REDEEM_URL)).andRespond(withSuccess());

        final HandoverTokenCheck check = adapter.redeem(PROCESS_ID, SHIPMENT_ID, CODE, false);

        assertThat(check).isEqualTo(HandoverTokenCheck.REFUSED);
        assertThat(publishedEvent().getFaultDescription()).startsWith("Unreadable response");
    }

    @Test
    void shouldRefuseNonJsonContentType() {
        server.expect(requestTo(REDEEM_URL)).andRespond(withSuccess("<html>login</html>", MediaType.TEXT_HTML));

        final HandoverTokenCheck check = adapter.redeem(PROCESS_ID, SHIPMENT_ID, CODE, false);

        assertThat(check).isEqualTo(HandoverTokenCheck.REFUSED);
        assertThat(publishedEvent().getFaultDescription()).isEqualTo("Unreadable response: UnknownContentTypeException");
    }

    @Test
    void shouldPublishCommunicationWithResultAndOfflineFlagAndWithoutCode() {
        server.expect(requestTo(REDEEM_URL))
                .andRespond(withSuccess("{\"result\":\"INVALID\"}", MediaType.APPLICATION_JSON));

        adapter.redeem(PROCESS_ID, SHIPMENT_ID, CODE, true);

        final HandoverTokenVerificationCommunicationEvent event = publishedEvent();
        assertThat(event.getProcessLogId()).isEqualTo(PROCESS_ID);
        assertThat(event.getServiceType()).isEqualTo(ServiceType.DELIVERY_OPERATION);
        assertThat(event.getTargetServiceType()).isEqualTo(ServiceType.DELIVERY_PROTECTION);
        assertThat(event.getProcessType()).isEqualTo(ProcessType.HANDOVER);
        assertThat(event.getResponse())
                .isEqualTo("HandoverTokenVerificationResponseLogDto[result=INVALID, registeredOffline=true]");
        assertThat(event.getFaultDescription()).isNull();
        assertThat(event.getRequest()).isEqualTo("HandoverTokenVerificationRequestLogDto[processId=" + PROCESS_ID
                + ", shipmentId=7, codeProvided=true, registeredOffline=true]");
        assertThat(event.getRequest()).doesNotContain(CODE.value());
        assertThat(event.getResponse()).doesNotContain(CODE.value());
    }

    @Test
    void shouldPublishCommunicationForUnavailableWithoutCodeOrToken() {
        server.expect(requestTo(REDEEM_URL)).andRespond(withStatus(HttpStatus.BAD_GATEWAY));

        adapter.redeem(PROCESS_ID, SHIPMENT_ID, CODE, true);

        final HandoverTokenVerificationCommunicationEvent event = publishedEvent();
        assertThat(event.getResponse())
                .isEqualTo("HandoverTokenVerificationResponseLogDto[result=UNAVAILABLE, registeredOffline=true]");
        assertThat(event.getFaultDescription()).isEqualTo("HTTP 502");
        assertThat(String.join("|", event.getRequest(), event.getResponse(), event.getFaultDescription()))
                .doesNotContain(CODE.value())
                .doesNotContain(BEARER_TOKEN);
    }

    @Test
    void shouldRefuseAndLogWithoutCallingDeliveryProtectionWhenCurrentUserCannotBeResolved() {
        when(currentUserApiService.getCurrentUserAuthentication()).thenThrow(new IllegalStateException("no user"));

        final HandoverTokenCheck check = adapter.redeem(PROCESS_ID, SHIPMENT_ID, CODE, false);

        assertThat(check).isEqualTo(HandoverTokenCheck.REFUSED);
        assertThat(publishedEvent().getFaultDescription()).isEqualTo("IllegalStateException");
        assertThat(publishedEvent().getResponse())
                .isEqualTo("HandoverTokenVerificationResponseLogDto[result=REFUSED, registeredOffline=false]");
        server.verify();
    }

    @Test
    void shouldStillReturnDeliveryProtectionResultWhenProcessLogCannotBePublished() {
        server.expect(requestTo(REDEEM_URL))
                .andRespond(withSuccess("{\"result\":\"CONFIRMED\"}", MediaType.APPLICATION_JSON));
        doThrow(new IllegalStateException("process not found " + CODE.value()))
                .when(processHubEventPublisher).publish(any());

        final HandoverTokenCheck check = adapter.redeem(PROCESS_ID, SHIPMENT_ID, CODE, false);

        assertThat(check).isEqualTo(HandoverTokenCheck.CONFIRMED);
        verify(processHubEventPublisher).publish(any());
        server.verify();
    }

    @Test
    void shouldReportUnavailableWhenDeliveryProtectionDoesNotAnswerWithinReadTimeout() throws IOException {
        stubRelease = new CountDownLatch(1);
        stubServer = HttpServer.create(new InetSocketAddress("127.0.0.1", 0), 0);
        stubServer.createContext("/v1/api/handover-tokens/redeem", exchange -> {
            try {
                stubRelease.await(5, TimeUnit.SECONDS);
            } catch (final InterruptedException exception) {
                Thread.currentThread().interrupt();
            }
            exchange.close();
        });
        stubServer.start();
        final HandoverTokenServiceAdapter slowAdapter = (HandoverTokenServiceAdapter) new DeliveryHandoverConfiguration()
                .handoverTokenServicePort("http://127.0.0.1:" + stubServer.getAddress().getPort(),
                        Duration.ofMillis(300), executor(), processHubEventPublisher, currentUserApiService,
                        new ObjectConvertToStringService());

        final long startedAt = System.nanoTime();
        final HandoverTokenCheck check = slowAdapter.redeem(PROCESS_ID, SHIPMENT_ID, CODE, false);
        final Duration elapsed = Duration.ofNanos(System.nanoTime() - startedAt);

        assertThat(check).isEqualTo(HandoverTokenCheck.UNAVAILABLE);
        assertThat(elapsed).isLessThan(Duration.ofSeconds(3));
        assertThat(publishedEvent().getFaultDescription()).isEqualTo("ResourceAccessException");
    }

    private ResilientCallExecutor executor() {
        return ResilientCallExecutor.of("delivery-protection",
                new ResiliencePolicy(1, Duration.ofMillis(10), 1, 50, 2, 2, Duration.ofMinutes(1)));
    }

    private HandoverTokenVerificationCommunicationEvent publishedEvent() {
        return publishedEvents().get(publishedEvents().size() - 1);
    }

    private List<HandoverTokenVerificationCommunicationEvent> publishedEvents() {
        final ArgumentCaptor<ProcessLogEvent> captor = ArgumentCaptor.forClass(ProcessLogEvent.class);
        verify(processHubEventPublisher, atLeastOnce()).publish(captor.capture());
        return captor.getAllValues().stream()
                .map(HandoverTokenVerificationCommunicationEvent.class::cast)
                .toList();
    }
}
