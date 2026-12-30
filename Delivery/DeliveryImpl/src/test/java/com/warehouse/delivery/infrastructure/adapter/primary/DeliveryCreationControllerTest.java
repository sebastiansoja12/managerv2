package com.warehouse.delivery.infrastructure.adapter.primary;

import static org.mockito.Mockito.atLeastOnce;
import com.warehouse.delivery.application.port.secondary.DeliveryRelationRepository;
import com.warehouse.delivery.application.service.DeliveryRelationService;
import static com.warehouse.delivery.domain.model.DeliveryFixture.*;
import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.time.Clock;
import java.util.List;
import java.util.Optional;
import java.util.Set;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.ValueSource;
import org.mockito.ArgumentCaptor;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import com.warehouse.commonassets.enumeration.delivery.DeliveryMethod;
import com.warehouse.commonassets.enumeration.delivery.DeliveryTargetType;
import com.warehouse.commonassets.enumeration.delivery.PickupMethod;
import com.warehouse.commonassets.identificator.TenantId;
import com.warehouse.commonassets.repository.TenantDetails;
import com.warehouse.delivery.application.port.primary.DeliveryPortImpl;
import com.warehouse.delivery.application.port.secondary.DeliveryRepository;
import com.warehouse.delivery.application.service.DeliveryChangeService;
import com.warehouse.delivery.application.service.DeliveryFinder;
import com.warehouse.delivery.domain.model.Delivery;
import com.warehouse.delivery.domain.model.DeliveryFactory;
import com.warehouse.delivery.domain.vo.DeliveryDestination;
import com.warehouse.delivery.domain.vo.DeliveryOrigin;
import com.warehouse.delivery.domain.vo.DeliverySnapshot;
import com.warehouse.delivery.domain.vo.DeliveryTarget;
import com.warehouse.delivery.infrastructure.adapter.primary.mapper.DeliveryApiRequestMapper;
import com.warehouse.eventoutbox.application.port.secondary.DomainEventPublisher;
import com.warehouse.exceptionhandler.ExceptionHandler;

class DeliveryCreationControllerTest {

    private static final String CREATE = """
            {
              "target": {"type": "%s", "id": "%s"},
              "originDepartmentId": {"value": 1},
              "pickupMethod": "DEPARTMENT",
              "destinationDepartmentId": {"value": 2},
              "deliveryMethod": "DEPARTMENT",
              "signatureRequired": true
            }
            """;
    private static final String DERIVE = """
            {
              "target": {"type": "%1$s", "id": "NEW-1"},
              "source": {"type": "%1$s", "id": "%2$s"},
              "derivationType": "%3$s",
              "signatureRequired": false
            }
            """;

    private final DeliveryRepository deliveryRepository = mock(DeliveryRepository.class);
    private final DeliveryFinder deliveryFinder = new DeliveryFinder(deliveryRepository);
    private final MockMvc mockMvc = MockMvcBuilders.standaloneSetup(new DeliveryCreationController(
                    new DeliveryPortImpl(new DeliveryFactory(Clock.systemUTC()), deliveryFinder,
                            new DeliveryChangeService(deliveryFinder, deliveryRepository,
                                    mock(DomainEventPublisher.class)),
                            new DeliveryRelationService(mock(DeliveryRelationRepository.class))),
                    new DeliveryApiRequestMapper(),
                    () -> Optional.of(new TenantDetails(new TenantId(1L), USER_ID, ORIGIN))))
            .setControllerAdvice(new ExceptionHandler())
            .build();

    @ParameterizedTest
    @CsvSource({"SHIPMENT, 10", "PALLET, PAL-1"})
    void shouldCreateDeliveryOfAnyTarget(final DeliveryTargetType type, final String id) throws Exception {
        final String response = send("/v2/deliveries", CREATE.formatted(type, id), 201);

        final DeliverySnapshot delivery = saved();
        assertThat(response).isEqualTo("{\"value\":\"" + delivery.deliveryId().getId() + "\"}");
        assertThat(delivery.target()).isEqualTo(new DeliveryTarget(type, id));
        assertThat(delivery.origin()).isEqualTo(new DeliveryOrigin(ORIGIN, PickupMethod.DEPARTMENT, null));
        assertThat(delivery.destination())
                .isEqualTo(new DeliveryDestination(DESTINATION, DeliveryMethod.DEPARTMENT, null));
        assertThat(delivery.conditions().signatureRequired()).isTrue();
        assertThat(delivery.steps().getFirst().userId()).isEqualTo(USER_ID);
    }

    @Test
    void shouldCreateReturnDeliveryWithReversedRoute() throws Exception {
        when(deliveryRepository.findByTarget(SHIPMENT)).thenReturn(List.of(closedDelivery()));

        send("/v2/deliveries/derived", DERIVE.formatted("SHIPMENT", "10", "RETURN"), 201);

        assertThat(saved().origin().departmentId()).isEqualTo(DESTINATION);
    }

    @Test
    void shouldCreateSplitDeliveryWithSameRoute() throws Exception {
        when(deliveryRepository.findByTarget(PALLET)).thenReturn(List.of(palletDelivery()));

        send("/v2/deliveries/derived", DERIVE.formatted("PALLET", "PAL-1", "SPLIT"), 201);

        assertThat(saved().origin().departmentId()).isEqualTo(ORIGIN);
    }

    @Test
    void shouldAnswerNotFoundWhenSourceHasNoDelivery() throws Exception {
        send("/v2/deliveries/derived", DERIVE.formatted("PALLET", "PAL-1", "RETURN"), 404);
    }

    @Test
    void shouldRejectDerivedDeliveryWithoutType() throws Exception {
        send("/v2/deliveries/derived", DERIVE.formatted("PALLET", "PAL-1", "RETURN")
                .replace("derivationType", "unknown"), 400);

        verify(deliveryRepository, never()).createOrUpdate(any());
    }

    @Test
    void shouldRefuseSecondDeliveryOfSameTarget() throws Exception {
        when(deliveryRepository.findTargetIdsWithCurrentDelivery(DeliveryTargetType.PALLET, Set.of("PAL-1")))
                .thenReturn(Set.of("PAL-1"));

        send("/v2/deliveries", CREATE.formatted("PALLET", "PAL-1"), 409);

        verify(deliveryRepository, never()).createOrUpdate(any());
    }

    @Test
    void shouldAnswerWithConflictWhenDeliveryWasCreatedAtTheSameTime() throws Exception {
        doThrow(new DataIntegrityViolationException("uk_deliveries_active_target"))
                .when(deliveryRepository).createOrUpdate(any());

        send("/v2/deliveries", CREATE.formatted("PALLET", "PAL-1"), 409);
    }

    @ParameterizedTest
    @ValueSource(strings = {"target", "originDepartmentId", "pickupMethod", "destinationDepartmentId",
            "deliveryMethod", "signatureRequired"})
    void shouldRejectRequestWithoutRequiredField(final String field) throws Exception {
        send("/v2/deliveries", CREATE.formatted("PALLET", "PAL-1").replace(field, "unknown"), 400);

        verify(deliveryRepository, never()).createOrUpdate(any());
    }

    @ParameterizedTest
    @ValueSource(strings = {"LOCKER", "PICKUP_POINT"})
    void shouldRejectPointDeliveryWithoutPoint(final String method) throws Exception {
        send("/v2/deliveries", CREATE.formatted("SHIPMENT", "10")
                .replace("\"deliveryMethod\": \"DEPARTMENT\"", "\"deliveryMethod\": \"" + method + "\""), 400);

        verify(deliveryRepository, never()).createOrUpdate(any());
    }

    private DeliverySnapshot lastSaved() {
        final ArgumentCaptor<Delivery> delivery = ArgumentCaptor.forClass(Delivery.class);
        verify(deliveryRepository, atLeastOnce()).createOrUpdate(delivery.capture());
        return delivery.getValue().snapshot();
    }

    private DeliverySnapshot saved() {
        final ArgumentCaptor<Delivery> delivery = ArgumentCaptor.forClass(Delivery.class);
        verify(deliveryRepository).createOrUpdate(delivery.capture());
        return delivery.getValue().snapshot();
    }

    private String send(final String path, final String body, final int expectedStatus) throws Exception {
        return mockMvc.perform(post(path).contentType(MediaType.APPLICATION_JSON).content(body))
                .andExpect(status().is(expectedStatus)).andReturn().getResponse().getContentAsString();
    }
}
