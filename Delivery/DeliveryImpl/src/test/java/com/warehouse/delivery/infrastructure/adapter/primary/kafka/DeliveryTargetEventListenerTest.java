package com.warehouse.delivery.infrastructure.adapter.primary.kafka;

import com.warehouse.delivery.application.port.secondary.DeliveryRelationRepository;
import com.warehouse.delivery.application.service.DeliveryRelationService;
import static com.warehouse.delivery.domain.model.DeliveryFixture.*;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.doAnswer;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import java.time.Clock;
import java.time.Instant;
import java.util.HashMap;
import java.util.LinkedList;
import java.util.List;
import java.util.Map;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import com.warehouse.commonassets.enumeration.HandoverPlace;
import com.warehouse.commonassets.enumeration.delivery.DeliveryAttemptResult;
import com.warehouse.commonassets.enumeration.delivery.DeliveryCancelReason;
import com.warehouse.commonassets.enumeration.delivery.DeliveryDerivationType;
import com.warehouse.commonassets.enumeration.delivery.DeliveryMethod;
import com.warehouse.commonassets.enumeration.delivery.DeliveryStatus;
import com.warehouse.commonassets.enumeration.delivery.DeliveryStepStatus;
import com.warehouse.commonassets.enumeration.delivery.PickupMethod;
import com.warehouse.commonassets.identificator.DepartmentId;
import com.warehouse.commonassets.identificator.SignatureId;
import com.warehouse.commonassets.identificator.TenantId;
import com.warehouse.delivery.api.dto.DeliveryHandoverReceiptDto;
import com.warehouse.delivery.api.dto.DeliveryRouteDto;
import com.warehouse.delivery.api.dto.DeliveryTargetDto;
import com.warehouse.delivery.api.event.DeliveryTargetAcceptedIntegrationEvent;
import com.warehouse.delivery.api.event.DeliveryTargetAttemptFailedIntegrationEvent;
import com.warehouse.delivery.api.event.DeliveryTargetCollectedIntegrationEvent;
import com.warehouse.delivery.api.event.DeliveryTargetDeliveredIntegrationEvent;
import com.warehouse.delivery.api.event.DeliveryTargetDepartmentsChangedIntegrationEvent;
import com.warehouse.delivery.api.event.DeliveryTargetDerivedIntegrationEvent;
import com.warehouse.delivery.api.event.DeliveryTargetDestinationChangedIntegrationEvent;
import com.warehouse.delivery.api.event.DeliveryTargetIntegrationEvent;
import com.warehouse.delivery.api.event.DeliveryTargetRegisteredIntegrationEvent;
import com.warehouse.delivery.api.event.DeliveryTargetSentOutIntegrationEvent;
import com.warehouse.delivery.api.event.DeliveryTargetWithdrawnIntegrationEvent;
import com.warehouse.delivery.api.event.DeliveryTargetsConsolidatedIntegrationEvent;
import com.warehouse.delivery.api.event.DeliveryTargetsConsolidationRevertedIntegrationEvent;
import com.warehouse.delivery.api.event.DeliveryTargetsUnloadedIntegrationEvent;
import com.warehouse.delivery.application.port.primary.DeliveryConsolidationPortImpl;
import com.warehouse.delivery.application.port.primary.DeliveryPortImpl;
import com.warehouse.delivery.application.port.secondary.DeliveryRepository;
import com.warehouse.delivery.application.service.DeliveryChangeService;
import com.warehouse.delivery.application.service.DeliveryFinder;
import com.warehouse.delivery.domain.exception.DeliveryModificationException;
import com.warehouse.delivery.domain.model.Delivery;
import com.warehouse.delivery.domain.model.DeliveryFactory;
import com.warehouse.delivery.domain.vo.DeliveryCarrier;
import com.warehouse.delivery.domain.vo.DeliveryDestination;
import com.warehouse.delivery.domain.vo.DeliveryOrigin;
import com.warehouse.delivery.domain.vo.DeliverySnapshot;
import com.warehouse.delivery.domain.vo.DeliveryStepSnapshot;
import com.warehouse.delivery.domain.vo.DeliveryTarget;
import com.warehouse.delivery.domain.vo.HandoverReceipt;
import com.warehouse.delivery.infrastructure.adapter.primary.mapper.DeliveryTargetEventMapper;
import com.warehouse.eventoutbox.application.port.secondary.DomainEventPublisher;

import tools.jackson.databind.json.JsonMapper;

class DeliveryTargetEventListenerTest {

    private static final DeliveryTargetDto SHIPMENT_DTO = new DeliveryTargetDto(SHIPMENT.type(), SHIPMENT.id());
    private static final DeliveryTargetDto PALLET_DTO = new DeliveryTargetDto(PALLET.type(), PALLET.id());
    private static final DepartmentId OTHER_DEPARTMENT = new DepartmentId(8L);
    private static final Instant PRECISE = REQUESTED_AT.plusNanos(123_456_789);
    private static final JsonMapper JSON = JsonMapper.builder().configureForJackson2().build();

    private final Map<DeliveryTarget, LinkedList<Delivery>> deliveries = new HashMap<>();
    private final DeliveryRepository deliveryRepository = mock(DeliveryRepository.class);
    private final DeliveryFinder deliveryFinder = new DeliveryFinder(deliveryRepository);
    private final DeliveryFactory deliveryFactory = new DeliveryFactory(Clock.systemUTC());
    private final DeliveryChangeService deliveryChangeService =
            new DeliveryChangeService(deliveryFinder, deliveryRepository, mock(DomainEventPublisher.class));
    private final DeliveryRelationService deliveryRelationService =
            new DeliveryRelationService(mock(DeliveryRelationRepository.class));
    private final DeliveryTargetEventListener listener = new DeliveryTargetEventListener(
            new DeliveryPortImpl(deliveryFactory, deliveryFinder, deliveryChangeService, deliveryRelationService),
            new DeliveryConsolidationPortImpl(deliveryFactory, deliveryFinder, deliveryChangeService,
                    mock(DomainEventPublisher.class)),
            new DeliveryTargetEventMapper());

    @BeforeEach
    void storeDeliveriesInMemory() {
        doAnswer(invocation -> {
            final Delivery delivery = invocation.getArgument(0);
            final LinkedList<Delivery> stored = stored(delivery.snapshot().target());
            stored.remove(delivery);
            stored.addFirst(delivery);
            return null;
        }).when(deliveryRepository).createOrUpdate(any(Delivery.class));
        when(deliveryRepository.findByTarget(any())).thenAnswer(call -> List.copyOf(stored(call.getArgument(0))));
        when(deliveryRepository.findActiveByTarget(any())).thenAnswer(call -> stored(call.getArgument(0)).stream()
                .filter(delivery -> delivery.isOpen() && !delivery.isConsolidated()).findFirst());
    }

    @Test
    void shouldCreateDeliveryFromRequestedRoute() {
        createShipmentDelivery(DeliveryMethod.LOCKER);

        final DeliverySnapshot delivery = latest(SHIPMENT);
        assertThat(delivery.origin()).isEqualTo(new DeliveryOrigin(ORIGIN, PickupMethod.DEPARTMENT, null));
        assertThat(delivery.destination())
                .isEqualTo(new DeliveryDestination(DESTINATION, DeliveryMethod.LOCKER, PICKUP_POINT));
        assertThat(delivery.conditions().signatureRequired()).isTrue();
        assertThat(delivery.steps().getFirst().userId()).isEqualTo(USER_ID);
    }

    @Test
    void shouldTakeRouteOfDerivedDeliveriesFromSourceDelivery() {
        createShipmentDelivery(DeliveryMethod.COURIER);

        listener.handle(sent(derivation("43", DeliveryDerivationType.RETURN)));
        listener.handle(sent(derivation("44", DeliveryDerivationType.SPLIT)));

        final DeliverySnapshot returned = latest(new DeliveryTarget(SHIPMENT.type(), "43"));
        final DeliverySnapshot following = latest(new DeliveryTarget(SHIPMENT.type(), "44"));
        assertThat(returned.origin().departmentId()).isEqualTo(ORIGIN);
        assertThat(returned.destination().departmentId()).isEqualTo(ORIGIN);
        assertThat(following.origin().departmentId()).isEqualTo(ORIGIN);
        assertThat(following.destination().departmentId()).isEqualTo(DESTINATION);
    }

    @Test
    void shouldReverseRouteOfDeliveredShipmentWhenItIsReturned() {
        createShipmentDelivery(DeliveryMethod.LOCKER);
        listener.handle(sent(completion(4)));

        listener.handle(sent(derivation("43", DeliveryDerivationType.RETURN)));

        final DeliverySnapshot returned = latest(new DeliveryTarget(SHIPMENT.type(), "43"));
        assertThat(returned.origin()).isEqualTo(new DeliveryOrigin(DESTINATION, PickupMethod.DEPARTMENT, null));
        assertThat(returned.destination())
                .isEqualTo(new DeliveryDestination(ORIGIN, DeliveryMethod.COURIER, null));
    }

    @Test
    void shouldKeepNewestDestinationWhenRequestsArriveInWrongOrder() {
        createShipmentDelivery(DeliveryMethod.COURIER);

        listener.handle(sent(new DeliveryTargetDestinationChangedIntegrationEvent(SHIPMENT_DTO, OTHER_DEPARTMENT,
                PRECISE.plusSeconds(20))));
        listener.handle(sent(new DeliveryTargetDestinationChangedIntegrationEvent(SHIPMENT_DTO,
                new DepartmentId(9L), PRECISE.plusSeconds(10))));

        assertThat(latest(SHIPMENT).destination().departmentId()).isEqualTo(OTHER_DEPARTMENT);
    }

    @Test
    void shouldCancelDelivery() {
        createShipmentDelivery(DeliveryMethod.COURIER);

        listener.handle(sent(new DeliveryTargetWithdrawnIntegrationEvent(SHIPMENT_DTO,
                DeliveryCancelReason.SHIPMENT_WITHDRAWN, PRECISE.plusSeconds(10))));

        assertThat(latest(SHIPMENT).cancelReason()).isEqualTo(DeliveryCancelReason.SHIPMENT_WITHDRAWN);
    }

    @Test
    void shouldConsolidateAndResumeDeliveryWhenConsolidationIsCanceled() {
        createShipmentDelivery(DeliveryMethod.COURIER);

        listener.handle(sent(consolidation(10)));
        assertThat(latest(SHIPMENT).cancelReason()).isEqualTo(DeliveryCancelReason.CONSOLIDATED);
        listener.handle(sent(new DeliveryTargetDepartmentsChangedIntegrationEvent(PALLET_DTO, ORIGIN,
                OTHER_DEPARTMENT, PRECISE.plusSeconds(15))));
        listener.handle(sent(new DeliveryTargetsConsolidationRevertedIntegrationEvent(PALLET_DTO,
                DeliveryCancelReason.PALLET_LOADING_REVERTED, List.of(SHIPMENT_DTO), PRECISE.plusSeconds(20))));

        assertThat(latest(PALLET).destination().departmentId()).isEqualTo(OTHER_DEPARTMENT);
        assertThat(latest(PALLET).cancelReason()).isEqualTo(DeliveryCancelReason.PALLET_LOADING_REVERTED);
        assertThat(latest(SHIPMENT).status()).isEqualTo(DeliveryStatus.CREATED);
    }

    @Test
    void shouldIgnoreRepeatedRequests() {
        createShipmentDelivery(DeliveryMethod.COURIER);
        final DeliveryTargetsUnloadedIntegrationEvent completion =
                sent(new DeliveryTargetsUnloadedIntegrationEvent(PALLET_DTO, DESTINATION,
                        List.of(SHIPMENT_DTO), COURIER.supplierId(), COURIER.vehicleId(),
                        PRECISE.plusSeconds(20)));

        listener.handle(sent(consolidation(10)));
        listener.handle(sent(consolidation(10)));
        listener.handle(completion);
        listener.handle(completion);
        listener.handle(sent(consolidation(10)));

        assertThat(stored(PALLET)).hasSize(1);
        assertThat(latest(PALLET).status()).isEqualTo(DeliveryStatus.CLOSED);
        assertThat(latest(PALLET).steps()).filteredOn(step -> step.status() == DeliveryStepStatus.ACCEPTED)
                .extracting(DeliveryStepSnapshot::carrier).containsExactly(COURIER);
        assertThat(latest(SHIPMENT).steps()).extracting(DeliveryStepSnapshot::carrier).containsOnlyNulls();
        assertThat(stored(SHIPMENT)).hasSize(2);
        assertThat(latest(SHIPMENT).currentDepartmentId()).isEqualTo(DESTINATION);
    }

    @Test
    void shouldRecordFailedAttemptOnceFromRequest() {
        createShipmentDelivery(DeliveryMethod.COURIER);
        final DeliveryTargetAttemptFailedIntegrationEvent attempt = sent(
                new DeliveryTargetAttemptFailedIntegrationEvent(SHIPMENT_DTO, DeliveryAttemptResult.REJECTED,
                        "Damaged", PRECISE.plusSeconds(10)));

        listener.handle(attempt);
        listener.handle(attempt);

        assertThat(latest(SHIPMENT).steps()).extracting(DeliveryStepSnapshot::status)
                .containsExactly(DeliveryStepStatus.CREATED, DeliveryStepStatus.ATTEMPT_FAILED);
        assertThat(latest(SHIPMENT).steps().getLast().attemptResult()).isEqualTo(DeliveryAttemptResult.REJECTED);
        assertThat(latest(SHIPMENT).steps().getLast().comment()).isEqualTo("Damaged");
    }

    @Test
    void shouldRecordCourseOfDeliveryFromRequests() {
        createShipmentDelivery(DeliveryMethod.COURIER);

        listener.handle(sent(collection(10)));
        listener.handle(sent(acceptance(20, null)));
        listener.handle(sent(new DeliveryTargetSentOutIntegrationEvent(SHIPMENT_DTO, PRECISE.plusSeconds(30))));
        listener.handle(sent(completion(40)));

        final DeliverySnapshot delivery = latest(SHIPMENT);
        assertThat(delivery.status()).isEqualTo(DeliveryStatus.CLOSED);
        assertThat(delivery.carrier()).isEqualTo(COURIER);
        assertThat(delivery.steps()).extracting(DeliveryStepSnapshot::status).containsExactly(
                DeliveryStepStatus.CREATED, DeliveryStepStatus.COLLECTED, DeliveryStepStatus.ACCEPTED,
                DeliveryStepStatus.OUT_FOR_DELIVERY, DeliveryStepStatus.DELIVERED);
        assertThat(delivery.steps().get(2).location().departmentId()).isEqualTo(ORIGIN);
        assertThat(delivery.steps().getLast().signatureId()).isEqualTo(new SignatureId(55L));
        assertThat(delivery.steps().getLast().handoverReceipt())
                .isEqualTo(new HandoverReceipt(HandoverPlace.NEIGHBOUR, "Jan", null));
    }

    @Test
    void shouldRecordCourierWhoBroughtShipmentToDepartment() {
        createShipmentDelivery(DeliveryMethod.COURIER);
        listener.handle(sent(collection(10)));

        listener.handle(sent(acceptance(20, OTHER_COURIER)));

        assertThat(latest(SHIPMENT).carrier()).isEqualTo(COURIER);
        assertThat(latest(SHIPMENT).steps().getLast().status()).isEqualTo(DeliveryStepStatus.ACCEPTED);
        assertThat(latest(SHIPMENT).steps().getLast().carrier()).isEqualTo(OTHER_COURIER);
    }

    @Test
    void shouldIgnoreRepeatedAndLateSteps() {
        createShipmentDelivery(DeliveryMethod.COURIER);
        listener.handle(sent(collection(10)));
        listener.handle(sent(acceptance(20, null)));

        listener.handle(sent(collection(10)));
        listener.handle(sent(acceptance(20, null)));
        listener.handle(sent(completion(40)));
        listener.handle(sent(completion(40)));
        listener.handle(sent(new DeliveryTargetDeliveredIntegrationEvent(SHIPMENT_DTO, null, null,
                PRECISE.plusSeconds(50))));

        assertThat(latest(SHIPMENT).steps()).hasSize(4);
        assertThat(latest(SHIPMENT).steps().getLast().signatureId()).isEqualTo(new SignatureId(55L));
    }

    @Test
    void shouldRefuseStepUntilConsolidatedDeliveryIsResumed() {
        createShipmentDelivery(DeliveryMethod.COURIER);
        listener.handle(sent(consolidation(10)));
        final DeliveryTargetAcceptedIntegrationEvent acceptance =
                sent(acceptance(30, null));

        assertThatThrownBy(() -> listener.handle(acceptance)).isInstanceOf(DeliveryModificationException.class);
        listener.handle(sent(new DeliveryTargetsUnloadedIntegrationEvent(PALLET_DTO, DESTINATION,
                List.of(SHIPMENT_DTO), null, null, PRECISE.plusSeconds(20))));
        listener.handle(acceptance);

        assertThat(latest(SHIPMENT).currentDepartmentId()).isEqualTo(ORIGIN);
    }

    private static DeliveryTargetCollectedIntegrationEvent collection(final int second) {
        return new DeliveryTargetCollectedIntegrationEvent(SHIPMENT_DTO, COURIER.supplierId(),
                COURIER.vehicleId(), PRECISE.plusSeconds(second));
    }

    private static DeliveryTargetAcceptedIntegrationEvent acceptance(final int second,
                                                                     final DeliveryCarrier courier) {
        return new DeliveryTargetAcceptedIntegrationEvent(SHIPMENT_DTO,
                courier == null ? null : courier.supplierId(), courier == null ? null : courier.vehicleId(),
                PRECISE.plusSeconds(second));
    }

    private static DeliveryTargetDeliveredIntegrationEvent completion(final int second) {
        return new DeliveryTargetDeliveredIntegrationEvent(SHIPMENT_DTO, new SignatureId(55L),
                new DeliveryHandoverReceiptDto(HandoverPlace.NEIGHBOUR, "Jan", null), PRECISE.plusSeconds(second));
    }

    private void createShipmentDelivery(final DeliveryMethod method) {
        listener.handle(sent(new DeliveryTargetRegisteredIntegrationEvent(SHIPMENT_DTO,
                new DeliveryRouteDto(ORIGIN, PickupMethod.DEPARTMENT, null, DESTINATION, method,
                        method == DeliveryMethod.LOCKER ? PICKUP_POINT : null), true, PRECISE)));
    }

    private static DeliveryTargetDerivedIntegrationEvent derivation(final String targetId,
                                                                    final DeliveryDerivationType type) {
        return new DeliveryTargetDerivedIntegrationEvent(new DeliveryTargetDto(SHIPMENT.type(), targetId),
                SHIPMENT_DTO, type, true, PRECISE.plusSeconds(5));
    }

    private static DeliveryTargetsConsolidatedIntegrationEvent consolidation(final int second) {
        return new DeliveryTargetsConsolidatedIntegrationEvent(PALLET_DTO, new DeliveryRouteDto(ORIGIN,
                PickupMethod.DEPARTMENT, null, DESTINATION, DeliveryMethod.DEPARTMENT, null),
                List.of(SHIPMENT_DTO), PRECISE.plusSeconds(second));
    }

    private static <T extends DeliveryTargetIntegrationEvent> T sent(final T request) {
        request.assignTenantContext(new TenantId(1L), USER_ID, ORIGIN);
        final String json = JSON.writeValueAsString(request);
        final T received = JSON.readerFor(request.getClass()).readValue(json);
        assertThat(JSON.writeValueAsString(received)).isEqualTo(json);
        return received;
    }

    private LinkedList<Delivery> stored(final DeliveryTarget target) {
        return deliveries.computeIfAbsent(target, key -> new LinkedList<>());
    }

    private DeliverySnapshot latest(final DeliveryTarget target) {
        return stored(target).getFirst().snapshot();
    }
}
