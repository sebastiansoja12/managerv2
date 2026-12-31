package com.warehouse.delivery.infrastructure.adapter.primary;

import static com.warehouse.delivery.domain.model.DeliveryFixture.*;
import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.time.Clock;
import java.util.Optional;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import com.warehouse.commonassets.enumeration.delivery.DeliveryAttemptResult;
import com.warehouse.commonassets.identificator.DeliveryStepId;
import com.warehouse.commonassets.identificator.SignatureId;
import com.warehouse.delivery.application.port.primary.DeliveryPortImpl;
import com.warehouse.delivery.application.port.secondary.DeliveryRelationRepository;
import com.warehouse.delivery.application.port.secondary.DeliveryRepository;
import com.warehouse.delivery.application.service.DeliveryChangeService;
import com.warehouse.delivery.application.service.DeliveryFinder;
import com.warehouse.delivery.application.service.DeliveryRelationService;
import com.warehouse.delivery.domain.event.DeliveryModified;
import com.warehouse.delivery.domain.model.Delivery;
import com.warehouse.delivery.domain.model.DeliveryFactory;
import com.warehouse.delivery.domain.vo.DeliveryStepSnapshot;
import com.warehouse.delivery.infrastructure.adapter.primary.mapper.DeliveryApiRequestMapper;
import com.warehouse.eventoutbox.application.port.secondary.DomainEventPublisher;
import com.warehouse.exceptionhandler.ExceptionHandler;

class DeliveryStepControllerTest {

    private static final String COMMENT = "{\"comment\": \"Gate was closed\"}";
    private static final String RESULT = "{\"result\": \"REJECTED\"}";
    private static final String CARRIER = "{\"supplierId\": {\"value\": 12}, \"vehicleId\": {\"value\": 22}}";
    private static final String SIGNATURE = "{\"signatureId\": {\"value\": \"3\"}}";

    private final DeliveryRepository deliveryRepository = mock(DeliveryRepository.class);
    private final DomainEventPublisher eventPublisher = mock(DomainEventPublisher.class);
    private final DeliveryFinder deliveryFinder = new DeliveryFinder(deliveryRepository);
    private final MockMvc mockMvc = MockMvcBuilders.standaloneSetup(new DeliveryStepController(
                    new DeliveryPortImpl(new DeliveryFactory(Clock.systemUTC()), deliveryFinder,
                            new DeliveryChangeService(deliveryFinder, deliveryRepository, eventPublisher),
                            new DeliveryRelationService(mock(DeliveryRelationRepository.class))),
                    new DeliveryApiRequestMapper()))
            .setControllerAdvice(new ExceptionHandler())
            .build();

    @Test
    void shouldChangeStep() throws Exception {
        final Delivery delivery = stored(failedDelivery());

        send(delivery, stepId(delivery, 2), "comments", COMMENT, 204);
        send(delivery, stepId(delivery, 2), "attempt-results", RESULT, 204);
        send(delivery, stepId(delivery, 2), "carriers", CARRIER, 204);

        final DeliveryStepSnapshot step = delivery.snapshot().steps().getLast();
        assertThat(step.comment()).isEqualTo("Gate was closed");
        assertThat(step.attemptResult()).isEqualTo(DeliveryAttemptResult.REJECTED);
        assertThat(step.carrier()).isEqualTo(OTHER_COURIER);
        verify(eventPublisher, times(3)).publish(any(DeliveryModified.class));
    }

    @Test
    void shouldAttachSignatureAndCommentAfterHandover() throws Exception {
        final Delivery delivery = stored(closedDelivery());

        send(delivery, stepId(delivery, 3), "signatures", SIGNATURE, 204);
        send(delivery, stepId(delivery, 3), "comments", COMMENT, 204);

        assertThat(delivery.snapshot().steps().getLast().signatureId()).isEqualTo(new SignatureId(3L));
        assertThat(delivery.snapshot().steps().getLast().comment()).isEqualTo("Gate was closed");
    }

    @Test
    void shouldRefuseSignatureOfStepThatWasNotDelivered() throws Exception {
        final Delivery delivery = stored(closedDelivery());

        send(delivery, stepId(delivery, 2), "signatures", SIGNATURE, 409);

        verify(deliveryRepository, never()).createOrUpdate(any());
    }

    @Test
    void shouldRefuseChangeOfClosedDelivery() throws Exception {
        final Delivery delivery = stored(closedDelivery());

        send(delivery, stepId(delivery, 2), "attempt-results", RESULT, 409);
        send(delivery, stepId(delivery, 2), "carriers", CARRIER, 409);

        verify(deliveryRepository, never()).createOrUpdate(any());
    }

    @ParameterizedTest
    @CsvSource(delimiter = '|', value = {
            "attempt-results|{}",
            "attempt-results|{\"result\": \"DELIVERED\"}",
            "carriers|{}",
            "signatures|{}",
            "signatures|{\"signatureId\": {}}"})
    void shouldRejectInvalidRequest(final String part, final String body) throws Exception {
        final Delivery delivery = stored(failedDelivery());

        send(delivery, stepId(delivery, 2), part, body, 400);

        verify(deliveryRepository, never()).createOrUpdate(any());
    }

    @Test
    void shouldRejectStepNumberInsteadOfIdentifier() throws Exception {
        mockMvc.perform(put("/v2/deliveries/{id}/steps/2/comments", stored(failedDelivery()).deliveryId().getId())
                        .contentType(MediaType.APPLICATION_JSON).content(COMMENT))
                .andExpect(status().isBadRequest());
    }

    @Test
    void shouldRejectTooLongComment() throws Exception {
        final Delivery delivery = stored(failedDelivery());

        send(delivery, stepId(delivery, 2), "comments", "{\"comment\": \"" + "x".repeat(1001) + "\"}", 400);
    }

    @ParameterizedTest
    @CsvSource(delimiter = '|', value = {"comments|" + COMMENT, "attempt-results|" + RESULT, "carriers|" + CARRIER,
            "signatures|" + SIGNATURE})
    void shouldAnswerNotFoundForUnknownStepOrDelivery(final String part, final String body) throws Exception {
        final Delivery unknown = shipmentDelivery();

        send(stored(failedDelivery()), stepId(unknown, 1), part, body, 404);
        send(unknown, stepId(unknown, 1), part, body, 404);
    }

    private Delivery stored(final Delivery delivery) {
        when(deliveryRepository.findById(delivery.deliveryId())).thenReturn(Optional.of(delivery));
        return delivery;
    }

    private void send(final Delivery delivery, final DeliveryStepId stepId, final String part, final String body,
                      final int expectedStatus) throws Exception {
        mockMvc.perform(put("/v2/deliveries/" + delivery.deliveryId().getId() + "/steps/" + stepId.value()
                        + "/" + part)
                        .contentType(MediaType.APPLICATION_JSON).content(body))
                .andExpect(status().is(expectedStatus));
    }
}
