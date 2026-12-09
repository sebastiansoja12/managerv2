package com.warehouse.returning.infrastructure.adapter.secondary;

import com.warehouse.returning.api.dto.ReturnDetailsDto;
import com.warehouse.auth.CurrentUserApiService;
import com.warehouse.auth.ServiceTokenApiService;
import com.warehouse.auth.infrastructure.dto.CurrentUserAuthenticationDto;
import com.warehouse.commonassets.identificator.DepartmentId;
import com.warehouse.commonassets.enumeration.ShipmentStatus;
import com.warehouse.commonassets.identificator.ShipmentId;
import com.warehouse.commonassets.identificator.TrackingNumber;
import com.warehouse.returning.domain.model.ReturnableShipment;
import com.warehouse.returning.application.port.secondary.DepartmentServicePort;
import com.warehouse.returning.application.port.secondary.ShipmentServicePort;
import com.warehouse.returning.application.port.secondary.UserServicePort;
import com.warehouse.commonassets.resilience.ResiliencePolicy;
import com.warehouse.commonassets.resilience.ResilientCallExecutor;
import com.warehouse.commonassets.resilience.ServiceUnavailableException;
import com.warehouse.exceptionhandler.exception.RestException;
import org.springframework.test.web.client.ExpectedCount;

import java.time.Duration;
import com.warehouse.commonassets.identificator.UserId;
import com.warehouse.returning.domain.vo.ReturnPackageId;
import com.warehouse.returning.domain.vo.ReturnToken;
import com.warehouse.returning.infrastructure.adapter.secondary.mapper.ReturnDetailsMapper;
import com.warehouse.returning.infrastructure.adapter.secondary.mapper.ReturnPackageOutboundMapper;
import com.warehouse.returning.infrastructure.adapter.secondary.mapper.ReturnPackageResponseMapper;
import com.warehouse.tools.returning.ReturnProperties;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpMethod;
import org.springframework.http.MediaType;
import org.springframework.test.web.client.MockRestServiceServer;
import org.springframework.web.client.RestClient;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.*;
import static org.springframework.test.web.client.response.MockRestResponseCreators.*;

class ReturningTrackManagerServiceClientAdapterTest {
    private final DepartmentServicePort departments = mock(DepartmentServicePort.class);
    private final ShipmentServicePort shipments = mock(ShipmentServicePort.class);
    private final UserServicePort users = mock(UserServicePort.class);
    private MockRestServiceServer server;
    private ReturningTrackManagerServiceClientAdapter client;

    @BeforeEach
    void setUp() {
        final RestClient.Builder builder = RestClient.builder();
        server = MockRestServiceServer.bindTo(builder).build();
        final ReturnProperties properties = new ReturnProperties();
        properties.setUrl("http://rtm");
        properties.setEndpoint("/returns");
        final CurrentUserApiService user = mock(CurrentUserApiService.class);
        when(user.getCurrentUserAuthentication()).thenReturn(new CurrentUserAuthenticationDto("test-token", null));
        client = new ReturningTrackManagerServiceClientAdapter(builder, properties,
                new ReturningTrackManagerAuthorization(user, mock(ServiceTokenApiService.class)),
                new ReturnPackageOutboundMapper(), new ReturnPackageResponseMapper(), new ReturnDetailsMapper(departments, shipments, users),
                ResilientCallExecutor.of("returning-track-manager", new ResiliencePolicy(3, Duration.ofMillis(1), 1, 50, 4, 4, Duration.ofMinutes(1))));
    }

    @Test
    void shouldProcessCompleteAndCancelTheExactReturnPackage() {
        server.expect(requestTo("http://rtm/returns/123/process")).andExpect(method(HttpMethod.PUT))
                .andExpect(header("Authorization", "Bearer test-token")).andRespond(withNoContent());
        server.expect(requestTo("http://rtm/returns/123/complete")).andExpect(method(HttpMethod.PUT)).andRespond(withNoContent());
        server.expect(requestTo("http://rtm/returns/123")).andExpect(method(HttpMethod.DELETE)).andRespond(withNoContent());

        client.startProcessing(new ReturnPackageId(123L));
        client.complete(new ReturnPackageId(123L));
        client.cancel(new ReturnPackageId(123L));

        server.verify();
    }

    @Test
    void shouldRetryReadAfterTransientServerError() {
        server.expect(requestTo("http://rtm/returns/token/validate")).andRespond(withServerError());
        server.expect(requestTo("http://rtm/returns/token/validate"))
                .andRespond(withSuccess("{\"valid\":true}", MediaType.APPLICATION_JSON));

        assertTrue(client.validateToken(new ShipmentId(456L), new ReturnToken("TOKEN")));

        server.verify();
    }

    @Test
    void shouldNotRetryRejectedRead() {
        server.expect(ExpectedCount.once(), requestTo("http://rtm/returns/123")).andRespond(withBadRequest());
        final ReturnPackageId returnPackageId = new ReturnPackageId(123L);

        final RestException exception = assertThrows(RestException.class, () -> client.get(returnPackageId));

        assertEquals(400, exception.getStatus());
        server.verify();
    }

    @Test
    void shouldNotRetryStatusChangeAfterServerError() {
        server.expect(ExpectedCount.once(), requestTo("http://rtm/returns/123/process")).andRespond(withServerError());
        final ReturnPackageId returnPackageId = new ReturnPackageId(123L);

        assertThrows(RestException.class, () -> client.startProcessing(returnPackageId));

        server.verify();
    }

    @Test
    void shouldReportUnavailableServiceWhenCircuitIsOpen() {
        server.expect(ExpectedCount.times(4), requestTo("http://rtm/returns/123/complete")).andRespond(withServerError());
        final ReturnPackageId returnPackageId = new ReturnPackageId(123L);
        for (int attempt = 0; attempt < 4; attempt++) {
            assertThrows(RestException.class, () -> client.complete(returnPackageId));
        }

        final ServiceUnavailableException exception = assertThrows(ServiceUnavailableException.class,
                () -> client.complete(returnPackageId));

        assertEquals(503, exception.getStatus());
        server.verify();
    }

    @Test
    void shouldAssignReturnPackageToUser() {
        server.expect(requestTo("http://rtm/returns/123/assignee")).andExpect(method(HttpMethod.PUT))
                .andExpect(header("Authorization", "Bearer test-token"))
                .andExpect(jsonPath("$.assignedTo.value").value(42))
                .andRespond(withNoContent());

        client.assign(new ReturnPackageId(123L), new UserId(42L));

        server.verify();
    }

    @Test
    void shouldReadReturnDetailsAndResolveDepartmentCodesAndTrackingNumber() {
        when(departments.getCode(new DepartmentId(3L))).thenReturn("KT1");
        when(shipments.getShipment(new ShipmentId(456L))).thenReturn(new ReturnableShipment(new ShipmentId(456L),
                new TrackingNumber("TRK456"), ShipmentStatus.RETURN, null));
        when(shipments.getShipment(new ShipmentId(789L))).thenReturn(new ReturnableShipment(new ShipmentId(789L),
                new TrackingNumber("TRK789"), ShipmentStatus.CREATED, null));
        server.expect(requestTo("http://rtm/returns/123")).andRespond(withSuccess("""
                {"returnPackageId":{"value":123},"shipmentId":{"value":456},"returnShipmentId":{"value":789},"reason":"Damaged",
                 "returnStatus":"CREATED","returnToken":{"value":"TOKEN"},
                 "assignedDepartmentId":{"value":3},"reasonCode":{"value":"DAMAGED"}}
                """, MediaType.APPLICATION_JSON));

        final ReturnDetailsDto details = client.getDetails(new ReturnPackageId(123L));

        assertEquals(123L, details.returnPackageId().value());
        assertEquals(456L, details.shipmentId().value());
        assertEquals("TRK456", details.trackingNumber().value());
        assertEquals("TRK789", details.returnTrackingNumber().value());
        assertEquals("KT1", details.assignedDepartmentCode().value());
        assertEquals("DAMAGED", details.reasonCode().value());
        assertNull(details.returnedDepartmentCode());
        server.verify();
    }

    @Test
    void shouldHandleShipmentWithoutReturn() {
        server.expect(requestTo("http://rtm/returns/shipment/456")).andRespond(withNoContent());

        assertTrue(client.findByShipmentId(new ShipmentId(456L)).isEmpty());
        server.verify();
    }
}
