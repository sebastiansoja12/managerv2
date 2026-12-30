package com.warehouse.delivery.infrastructure.adapter.primary;

import static com.warehouse.delivery.domain.model.DeliveryFixture.*;
import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.time.Clock;
import java.time.LocalDateTime;
import java.util.Optional;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.ValueSource;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.request.MockHttpServletRequestBuilder;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import com.warehouse.commonassets.enumeration.delivery.DeliveryAttemptResult;
import com.warehouse.commonassets.enumeration.delivery.DeliveryCancelReason;
import com.warehouse.commonassets.enumeration.delivery.DeliveryMethod;
import com.warehouse.commonassets.enumeration.delivery.DeliveryStatus;
import com.warehouse.commonassets.enumeration.delivery.DeliveryStepStatus;
import com.warehouse.commonassets.enumeration.delivery.PickupMethod;
import com.warehouse.commonassets.identificator.SupplierId;
import com.warehouse.commonassets.identificator.TenantId;
import com.warehouse.commonassets.identificator.VehicleId;
import com.warehouse.commonassets.repository.TenantDetails;
import com.warehouse.delivery.application.port.primary.DeliveryPortImpl;
import com.warehouse.delivery.application.port.secondary.DeliveryRelationRepository;
import com.warehouse.delivery.application.port.secondary.DeliveryRepository;
import com.warehouse.delivery.application.service.DeliveryChangeService;
import com.warehouse.delivery.application.service.DeliveryFinder;
import com.warehouse.delivery.application.service.DeliveryRelationService;
import com.warehouse.delivery.domain.event.DeliveryAttemptRecorded;
import com.warehouse.delivery.domain.event.DeliveryCanceled;
import com.warehouse.delivery.domain.event.DeliveryCompleted;
import com.warehouse.delivery.domain.event.DeliveryModified;
import com.warehouse.delivery.domain.model.Delivery;
import com.warehouse.delivery.domain.model.DeliveryFactory;
import com.warehouse.delivery.domain.vo.DeliveryCarrier;
import com.warehouse.delivery.domain.vo.DeliveryConditions;
import com.warehouse.delivery.domain.vo.DeliveryDestination;
import com.warehouse.delivery.domain.vo.DeliveryInstruction;
import com.warehouse.delivery.domain.vo.DeliveryOrigin;
import com.warehouse.delivery.domain.vo.DeliveryStepSnapshot;
import com.warehouse.delivery.infrastructure.adapter.primary.mapper.DeliveryApiRequestMapper;
import com.warehouse.eventoutbox.application.port.secondary.DomainEventPublisher;
import com.warehouse.exceptionhandler.ExceptionHandler;

class DeliveryModificationControllerTest {

    private static final String CARRIER = """
            {"supplierId": {"value": "8848895274846433832"}, "vehicleId": {"value": "22"}}
            """;
    private static final String PLAN = """
            {
              "origin": {"departmentId": {"value": 2}, "method": "DEPARTMENT", "pickupPointId": null},
              "destination": {"departmentId": {"value": 1}, "method": "LOCKER", "pickupPointId": {"value": "%s"}},
              "conditions": {"signatureRequired": true, "instructions": "Gate 2", "plannedAt": "2026-12-30T12:00:00"}
            }
            """.formatted(PICKUP_POINT.value());

    private final DeliveryRepository deliveryRepository = mock(DeliveryRepository.class);
    private final DomainEventPublisher eventPublisher = mock(DomainEventPublisher.class);
    private final DeliveryFinder deliveryFinder = new DeliveryFinder(deliveryRepository);
    private final MockMvc mockMvc = MockMvcBuilders.standaloneSetup(new DeliveryModificationController(
                    new DeliveryPortImpl(new DeliveryFactory(Clock.systemUTC()), deliveryFinder,
                            new DeliveryChangeService(deliveryFinder, deliveryRepository, eventPublisher),
                            new DeliveryRelationService(mock(DeliveryRelationRepository.class))),
                    new DeliveryApiRequestMapper(),
                    () -> Optional.of(new TenantDetails(new TenantId(1L), USER_ID, ORIGIN))))
            .setControllerAdvice(new ExceptionHandler())
            .build();

    @Test
    void shouldAssignCourier() throws Exception {
        final Delivery delivery = stored(shipmentDelivery());

        send(put(path(delivery, "carriers")), CARRIER, 204);

        assertThat(delivery.snapshot().carrier())
                .isEqualTo(new DeliveryCarrier(new SupplierId(8848895274846433832L), new VehicleId(22L)));
        verify(deliveryRepository).createOrUpdate(delivery);
        verify(eventPublisher).publish(any(DeliveryModified.class));
    }

    @Test
    void shouldAssignCourierWithoutVehicle() throws Exception {
        final Delivery delivery = stored(shipmentDelivery());

        send(put(path(delivery, "carriers")), "{\"supplierId\": {\"value\": 11}, \"vehicleId\": null}", 204);

        assertThat(delivery.snapshot().carrier()).isEqualTo(new DeliveryCarrier(new SupplierId(11L), null));
    }

    @Test
    void shouldUnassignCourier() throws Exception {
        final Delivery delivery = shipmentDelivery();
        delivery.assignCourier(COURIER);
        stored(delivery);

        mockMvc.perform(delete(path(delivery, "carriers"))).andExpect(status().isNoContent());

        assertThat(delivery.snapshot().carrier()).isNull();
        verify(deliveryRepository).createOrUpdate(delivery);
    }

    @Test
    void shouldChangePlan() throws Exception {
        final Delivery delivery = stored(shipmentDelivery());

        send(put(path(delivery, "plans")), PLAN, 204);

        assertThat(delivery.snapshot().origin())
                .isEqualTo(new DeliveryOrigin(DESTINATION, PickupMethod.DEPARTMENT, null));
        assertThat(delivery.snapshot().destination())
                .isEqualTo(new DeliveryDestination(ORIGIN, DeliveryMethod.LOCKER, PICKUP_POINT));
        assertThat(delivery.snapshot().conditions()).isEqualTo(new DeliveryConditions(true,
                new DeliveryInstruction("Gate 2"), LocalDateTime.of(2026, 12, 30, 12, 0)));
        verify(deliveryRepository).createOrUpdate(delivery);
    }

    @Test
    void shouldAcceptPlanWithoutPickupMethodAndDestinationDepartment() throws Exception {
        final Delivery delivery = stored(palletDelivery());

        send(put(path(delivery, "plans")), """
                {
                  "origin": {"departmentId": {"value": 1}, "method": null, "pickupPointId": null},
                  "destination": {"departmentId": null, "method": "DEPARTMENT", "pickupPointId": null},
                  "conditions": {"signatureRequired": false, "instructions": null, "plannedAt": null}
                }
                """, 204);

        assertThat(delivery.snapshot().destination().departmentId()).isNull();
    }

    @Test
    void shouldRefuseRouteChangeAfterPickup() throws Exception {
        final Delivery delivery = stored(failedDelivery());

        send(put(path(delivery, "plans")), PLAN, 409);

        assertThat(delivery.snapshot().origin().departmentId()).isEqualTo(ORIGIN);
        verify(deliveryRepository, never()).createOrUpdate(any());
    }

    @Test
    void shouldChangeConditionsAndCourierAfterPickup() throws Exception {
        final Delivery delivery = stored(failedDelivery());

        send(put(path(delivery, "plans")), """
                {
                  "origin": {"departmentId": {"value": 1}, "method": "COURIER", "pickupPointId": null},
                  "destination": {"departmentId": {"value": 2}, "method": "COURIER", "pickupPointId": null},
                  "conditions": {"signatureRequired": true, "instructions": "Gate 2", "plannedAt": null}
                }
                """, 204);
        send(put(path(delivery, "carriers")), CARRIER, 204);

        assertThat(delivery.snapshot().conditions().instructions()).isEqualTo(new DeliveryInstruction("Gate 2"));
        assertThat(delivery.snapshot().carrier().vehicleId()).isEqualTo(new VehicleId(22L));
    }

    @ParameterizedTest
    @ValueSource(strings = {"carriers", "plans"})
    void shouldRefuseChangeOfClosedDelivery(final String part) throws Exception {
        final Delivery delivery = stored(closedDelivery());

        send(put(path(delivery, part)), "plans".equals(part) ? PLAN : CARRIER, 409);

        verify(deliveryRepository, never()).createOrUpdate(any());
    }

    @Test
    void shouldAnswerNotFoundForUnknownDelivery() throws Exception {
        send(put("/v2/deliveries/unknown/carriers"), CARRIER, 404);
    }

    @ParameterizedTest
    @ValueSource(strings = {"{}", "{\"supplierId\": {}}", "{\"supplierId\": {\"value\": 11}, \"vehicleId\": {}}"})
    void shouldRejectIncompleteCourier(final String body) throws Exception {
        final Delivery delivery = stored(shipmentDelivery());

        send(put(path(delivery, "carriers")), body, 400);

        verify(deliveryRepository, never()).createOrUpdate(any());
    }

    @ParameterizedTest
    @CsvSource(delimiter = '|', value = {
            "\"origin\"|\"unknown\"",
            "\"destination\"|\"unknown\"",
            "\"conditions\"|\"unknown\"",
            "\"signatureRequired\"|\"unknown\"",
            "\"departmentId\": {\"value\": 2}|\"departmentId\": null",
            "\"LOCKER\"|null",
            "\"method\": \"DEPARTMENT\"|\"method\": \"LOCKER\"",
            "\"pickupPointId\": {|\"unknown\": {"})
    void shouldRejectIncompletePlan(final String field, final String replacement) throws Exception {
        final Delivery delivery = stored(shipmentDelivery());
        assertThat(PLAN).contains(field);

        send(put(path(delivery, "plans")), PLAN.replace(field, replacement), 400);

        verify(deliveryRepository, never()).createOrUpdate(any());
    }

    @Test
    void shouldRejectTooLongInstructions() throws Exception {
        final Delivery delivery = stored(shipmentDelivery());

        send(put(path(delivery, "plans")), PLAN.replace("Gate 2", "x".repeat(1001)), 400);

        verify(deliveryRepository, never()).createOrUpdate(any());
    }

    @Test
    void shouldRegisterFailedAttemptByAssignedCourier() throws Exception {
        final Delivery delivery = shipmentDelivery();
        delivery.assignCourier(COURIER);
        stored(delivery);

        send(post(path(delivery, "attempts")), "{\"result\": \"REJECTED\", \"comment\": \"Refused\"}", 204);

        final DeliveryStepSnapshot attempt = delivery.snapshot().steps().getLast();
        assertThat(attempt.status()).isEqualTo(DeliveryStepStatus.ATTEMPT_FAILED);
        assertThat(attempt.attemptResult()).isEqualTo(DeliveryAttemptResult.REJECTED);
        assertThat(attempt.comment()).isEqualTo("Refused");
        assertThat(attempt.userId()).isEqualTo(USER_ID);
        assertThat(attempt.carrier()).isEqualTo(COURIER);
        verify(eventPublisher).publish(any(DeliveryAttemptRecorded.class));
    }

    @ParameterizedTest
    @ValueSource(strings = {"{}", "{\"result\": \"DELIVERED\"}"})
    void shouldRejectAttemptWithoutFailureResult(final String body) throws Exception {
        final Delivery delivery = stored(shipmentDelivery());

        send(post(path(delivery, "attempts")), body, 400);

        verify(deliveryRepository, never()).createOrUpdate(any());
    }

    @Test
    void shouldCompleteDelivery() throws Exception {
        final Delivery delivery = stored(failedDelivery());

        mockMvc.perform(post(path(delivery, "completions"))).andExpect(status().isNoContent());

        assertThat(delivery.snapshot().status()).isEqualTo(DeliveryStatus.CLOSED);
        assertThat(delivery.snapshot().closedAt()).isNotNull();
        assertThat(delivery.snapshot().steps().getLast().status()).isEqualTo(DeliveryStepStatus.DELIVERED);
        assertThat(delivery.snapshot().steps().getLast().userId()).isEqualTo(USER_ID);
        verify(eventPublisher).publish(any(DeliveryCompleted.class));
    }

    @Test
    void shouldCancelDeliveryManually() throws Exception {
        final Delivery delivery = stored(failedDelivery());

        mockMvc.perform(post(path(delivery, "cancellations"))).andExpect(status().isNoContent());

        assertThat(delivery.snapshot().status()).isEqualTo(DeliveryStatus.CANCELED);
        assertThat(delivery.snapshot().cancelReason()).isEqualTo(DeliveryCancelReason.MANUAL);
        verify(eventPublisher).publish(any(DeliveryCanceled.class));
    }

    @Test
    void shouldKeepReasonWhenCanceledDeliveryIsCanceledAgain() throws Exception {
        final Delivery delivery = stored(canceledDelivery());

        mockMvc.perform(post(path(delivery, "cancellations"))).andExpect(status().isNoContent());

        assertThat(delivery.snapshot().cancelReason()).isEqualTo(DeliveryCancelReason.REROUTED);
        verify(deliveryRepository, never()).createOrUpdate(any());
    }

    @ParameterizedTest
    @ValueSource(strings = {"attempts", "completions", "cancellations"})
    void shouldRefuseToFinishClosedDeliveryAgain(final String part) throws Exception {
        final Delivery delivery = stored(closedDelivery());

        mockMvc.perform(post(path(delivery, part)).contentType(MediaType.APPLICATION_JSON)
                        .content("{\"result\": \"REJECTED\"}"))
                .andExpect(status().isConflict())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_PROBLEM_JSON));

        verify(deliveryRepository, never()).createOrUpdate(any());
    }

    @ParameterizedTest
    @ValueSource(strings = {"attempts", "completions", "cancellations"})
    void shouldAnswerNotFoundWhenUnknownDeliveryIsFinished(final String part) throws Exception {
        send(post("/v2/deliveries/unknown/" + part), "{\"result\": \"REJECTED\"}", 404);
    }

    private Delivery stored(final Delivery delivery) {
        when(deliveryRepository.findById(delivery.snapshot().deliveryId())).thenReturn(Optional.of(delivery));
        return delivery;
    }

    private String path(final Delivery delivery, final String part) {
        return "/v2/deliveries/" + delivery.snapshot().deliveryId().getId() + "/" + part;
    }

    private void send(final MockHttpServletRequestBuilder request, final String body, final int expectedStatus)
            throws Exception {
        mockMvc.perform(request.contentType(MediaType.APPLICATION_JSON).content(body))
                .andExpect(status().is(expectedStatus));
    }
}
