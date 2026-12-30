package com.warehouse.delivery.infrastructure.adapter.primary;

import com.warehouse.delivery.application.port.secondary.DeliveryRelationRepository;
import com.warehouse.delivery.application.service.DeliveryRelationService;
import static com.warehouse.delivery.domain.model.DeliveryFixture.*;
import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.nullValue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.time.Clock;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.mockito.ArgumentCaptor;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import com.warehouse.commonassets.enumeration.delivery.DeliveryAttemptResult;
import com.warehouse.commonassets.enumeration.delivery.DeliveryMethod;
import com.warehouse.commonassets.enumeration.delivery.DeliveryStatus;
import com.warehouse.commonassets.enumeration.delivery.DeliveryStepStatus;
import com.warehouse.commonassets.enumeration.delivery.DeliveryTargetType;
import com.warehouse.commonassets.enumeration.delivery.PickupMethod;
import com.warehouse.commonassets.identificator.DeliveryId;
import com.warehouse.commonassets.identificator.DepartmentId;
import com.warehouse.commonassets.identificator.SupplierId;
import com.warehouse.delivery.application.port.primary.DeliveryPortImpl;
import com.warehouse.delivery.application.port.primary.DeliveryReadModelPortImpl;
import com.warehouse.delivery.application.port.primary.command.DeliveryReadFilter;
import com.warehouse.delivery.application.port.primary.command.DeliveryReadSort;
import com.warehouse.delivery.application.port.primary.command.DeliveryReadSortField;
import com.warehouse.delivery.application.port.primary.command.SearchDeliveriesCommand;
import com.warehouse.delivery.application.port.primary.result.DeliveryReadItem;
import com.warehouse.delivery.application.port.primary.result.DeliveryReadPage;
import com.warehouse.delivery.application.port.secondary.DeliveryReadModelRepository;
import com.warehouse.delivery.application.port.secondary.DeliveryRepository;
import com.warehouse.delivery.application.service.DeliveryChangeService;
import com.warehouse.delivery.application.service.DeliveryFinder;
import com.warehouse.delivery.domain.model.Delivery;
import com.warehouse.delivery.domain.model.DeliveryFactory;
import com.warehouse.delivery.infrastructure.adapter.primary.mapper.DeliveryApiRequestMapper;
import com.warehouse.delivery.infrastructure.adapter.primary.mapper.DeliveryApiResponseMapper;
import com.warehouse.eventoutbox.application.port.secondary.DomainEventPublisher;
import com.warehouse.exceptionhandler.ExceptionHandler;

class DeliveryReadControllerTest {

    private final DeliveryRepository deliveryRepository = mock(DeliveryRepository.class);
    private final DeliveryReadModelRepository readModelRepository = mock(DeliveryReadModelRepository.class);
    private final DomainEventPublisher domainEventPublisher = mock(DomainEventPublisher.class);
    private final DeliveryFinder deliveryFinder = new DeliveryFinder(deliveryRepository);
    private final MockMvc mockMvc = MockMvcBuilders.standaloneSetup(new DeliveryReadController(
                    new DeliveryPortImpl(new DeliveryFactory(Clock.systemUTC()), deliveryFinder,
                            new DeliveryChangeService(deliveryFinder, deliveryRepository, domainEventPublisher),
                            new DeliveryRelationService(mock(DeliveryRelationRepository.class))),
                    new DeliveryReadModelPortImpl(deliveryRepository, readModelRepository, domainEventPublisher,
                            Clock.systemUTC()),
                    new DeliveryApiRequestMapper(), new DeliveryApiResponseMapper()))
            .setControllerAdvice(new ExceptionHandler())
            .build();

    @BeforeEach
    void returnNoDeliveries() {
        when(readModelRepository.search(any())).thenReturn(new DeliveryReadPage(List.of(), 0, 25, false));
    }

    @Test
    void shouldReturnPageOfDeliveries() throws Exception {
        when(readModelRepository.search(any())).thenReturn(new DeliveryReadPage(List.of(new DeliveryReadItem(
                new DeliveryId("d-1"), PALLET, DeliveryStatus.IN_PROGRESS, ORIGIN, null, ORIGIN,
                DeliveryMethod.DEPARTMENT, 3, CREATED_AT, null, new SupplierId(Long.MAX_VALUE),
                DeliveryStepStatus.ATTEMPT_FAILED, DeliveryAttemptResult.REJECTED)), 1, 10, true));

        mockMvc.perform(get("/v2/deliveries/query").param("page", "1").param("size", "10"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.page").value(1))
                .andExpect(jsonPath("$.size").value(10))
                .andExpect(jsonPath("$.hasNext").value(true))
                .andExpect(jsonPath("$.items[0].id.value").value("d-1"))
                .andExpect(jsonPath("$.items[0].target.type").value("PALLET"))
                .andExpect(jsonPath("$.items[0].target.id").value("PAL-1"))
                .andExpect(jsonPath("$.items[0].status").value("IN_PROGRESS"))
                .andExpect(jsonPath("$.items[0].originDepartmentId.value").value(1))
                .andExpect(jsonPath("$.items[0].destinationDepartmentId").value(nullValue()))
                .andExpect(jsonPath("$.items[0].method").value("DEPARTMENT"))
                .andExpect(jsonPath("$.items[0].stepCount").value(3))
                .andExpect(jsonPath("$.items[0].supplierId.value").value(Long.MAX_VALUE))
                .andExpect(jsonPath("$.items[0].lastStepStatus").value("ATTEMPT_FAILED"))
                .andExpect(jsonPath("$.items[0].attemptResult").value("REJECTED"));
    }

    @Test
    void shouldPassAllFiltersToSearch() throws Exception {
        mockMvc.perform(get("/v2/deliveries/query?page=2&size=50&text= pal &statuses=CREATED,IN_PROGRESS&hideCanceled=true"
                        + "&hideClosed=true&lastStepStatuses=ACCEPTED&attemptResults=REJECTED&targetType=PALLET"
                        + "&method=LOCKER&departmentId=1&currentDepartmentId=2&missingDestination=true"
                        + "&createdFrom=2026-12-01&createdTo=2026-12-31&sort=TARGET&direction=ASC"))
                .andExpect(status().isOk());

        assertThat(searched()).isEqualTo(new SearchDeliveriesCommand(2, 50, new DeliveryReadFilter(List.of(), "pal",
                List.of(DeliveryStatus.CREATED, DeliveryStatus.IN_PROGRESS), true, true,
                List.of(DeliveryStepStatus.ACCEPTED), List.of(DeliveryAttemptResult.REJECTED),
                DeliveryTargetType.PALLET, DeliveryMethod.LOCKER, new DepartmentId(1L), new DepartmentId(2L), true,
                LocalDate.of(2026, 12, 1), LocalDate.of(2026, 12, 31)),
                new DeliveryReadSort(DeliveryReadSortField.TARGET, true)));
    }

    @Test
    void shouldSearchNewestDeliveriesWhenNothingIsGiven() throws Exception {
        mockMvc.perform(get("/v2/deliveries/query")).andExpect(status().isOk());

        assertThat(searched()).isEqualTo(new SearchDeliveriesCommand(0, 25, DeliveryReadFilter.none(),
                DeliveryReadSort.newestFirst()));
    }

    @ParameterizedTest
    @ValueSource(strings = {"page=-1", "page=1000001", "size=0", "size=101", "statuses=MODIFIED", "sort=TYPE",
            "createdFrom=yesterday", "createdFrom=2026-12-31&createdTo=2026-12-01", "departmentId=KT1"})
    void shouldRejectInvalidSearch(final String query) throws Exception {
        mockMvc.perform(get("/v2/deliveries/query?" + query)).andExpect(status().isBadRequest());

        verify(readModelRepository, never()).search(any());
    }

    @Test
    void shouldReturnDeliveryWithSteps() throws Exception {
        final Delivery delivery = failedDelivery();
        final DeliveryId deliveryId = delivery.snapshot().deliveryId();
        when(deliveryRepository.findById(deliveryId)).thenReturn(Optional.of(delivery));

        mockMvc.perform(get("/v2/deliveries/{id}", deliveryId.getId()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id.value").value(deliveryId.getId()))
                .andExpect(jsonPath("$.target.type").value("SHIPMENT"))
                .andExpect(jsonPath("$.target.id").value("10"))
                .andExpect(jsonPath("$.status").value("IN_PROGRESS"))
                .andExpect(jsonPath("$.origin.departmentId.value").value(1))
                .andExpect(jsonPath("$.origin.method").value("COURIER"))
                .andExpect(jsonPath("$.destination.departmentId.value").value(2))
                .andExpect(jsonPath("$.conditions.signatureRequired").value(false))
                .andExpect(jsonPath("$.steps.length()").value(2))
                .andExpect(jsonPath("$.steps[0].id.value").value(stepId(delivery, 1).value().toString()))
                .andExpect(jsonPath("$.steps[0].status").value("CREATED"))
                .andExpect(jsonPath("$.steps[0].location.type").value("SENDER"))
                .andExpect(jsonPath("$.steps[0].userId.value").value(5))
                .andExpect(jsonPath("$.steps[0].carrier").value(nullValue()))
                .andExpect(jsonPath("$.steps[1].status").value("ATTEMPT_FAILED"))
                .andExpect(jsonPath("$.steps[1].attemptResult").value("RECIPIENT_UNAVAILABLE"))
                .andExpect(jsonPath("$.steps[1].carrier.supplierId.value").value(11))
                .andExpect(jsonPath("$.steps[1].carrier.vehicleId.value").value(21));
    }

    @Test
    void shouldReturnPickupPointsAndPalletWithoutPickupMethod() throws Exception {
        final Delivery toLocker = delivery(SHIPMENT, PickupMethod.PICKUP_POINT, DeliveryMethod.LOCKER, true);
        final Delivery pallet = palletDelivery();
        when(deliveryRepository.findById(new DeliveryId("locker"))).thenReturn(Optional.of(toLocker));
        when(deliveryRepository.findById(new DeliveryId("pallet"))).thenReturn(Optional.of(pallet));

        mockMvc.perform(get("/v2/deliveries/locker"))
                .andExpect(jsonPath("$.origin.pickupPointId.value").value(PICKUP_POINT.value().toString()))
                .andExpect(jsonPath("$.destination.pickupPointId.value").value(PICKUP_POINT.value().toString()));
        mockMvc.perform(get("/v2/deliveries/pallet"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.origin.method").value(nullValue()));
    }

    @Test
    void shouldAnswerNotFoundWhenDeliveryDoesNotExist() throws Exception {
        mockMvc.perform(get("/v2/deliveries/unknown")).andExpect(status().isNotFound());
    }

    private SearchDeliveriesCommand searched() {
        final ArgumentCaptor<SearchDeliveriesCommand> command = ArgumentCaptor.forClass(SearchDeliveriesCommand.class);
        verify(readModelRepository).search(command.capture());
        return command.getValue();
    }
}
