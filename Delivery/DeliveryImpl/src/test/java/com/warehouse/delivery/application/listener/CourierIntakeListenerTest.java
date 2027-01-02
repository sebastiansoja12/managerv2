package com.warehouse.delivery.application.listener;

import static com.warehouse.delivery.domain.model.DeliveryFixture.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;

import java.time.Instant;

import org.junit.jupiter.api.Test;

import com.warehouse.delivery.application.port.primary.CourierIntakePortImpl;
import com.warehouse.delivery.application.port.secondary.CourierIntakeRepository;
import com.warehouse.delivery.domain.event.DeliveryAccepted;
import com.warehouse.delivery.domain.event.DeliveryCompleted;
import com.warehouse.delivery.domain.event.DeliveryModified;
import com.warehouse.delivery.domain.model.Delivery;
import com.warehouse.delivery.domain.vo.CourierIntake;

class CourierIntakeListenerTest {

    private static final Instant NOW = Instant.parse("2027-01-02T10:00:00Z");

    private final CourierIntakeRepository repository = mock(CourierIntakeRepository.class);
    private final CourierIntakeListener listener = new CourierIntakeListener(new CourierIntakePortImpl(repository));

    @Test
    void shouldRecordShipmentBroughtByCourier() {
        final Delivery delivery = shipmentDelivery();
        delivery.notifyAcceptedAtDepartment(ORIGIN, BY_COURIER, STEP_REQUESTED_AT);

        listener.handle(new DeliveryAccepted(delivery.snapshot(), NOW));

        verify(repository).createOrUpdate(new CourierIntake(stepId(delivery, 2), SHIPMENT, COURIER, ORIGIN, USER_ID,
                OCCURRED_AT));
    }

    @Test
    void shouldRecordPalletBroughtByCourierOnce() {
        final Delivery delivery = palletDelivery();
        delivery.notifyDeliveredToDepartment(DESTINATION, BY_COURIER, STEP_REQUESTED_AT);

        listener.handle(new DeliveryCompleted(delivery.snapshot(), NOW));

        verify(repository).createOrUpdate(new CourierIntake(stepId(delivery, 2), PALLET, COURIER, DESTINATION,
                USER_ID, OCCURRED_AT));
    }

    @Test
    void shouldCorrectCourierOfRecordedIntake() {
        final Delivery delivery = shipmentDelivery();
        delivery.notifyAcceptedAtDepartment(ORIGIN, BY_COURIER, STEP_REQUESTED_AT);
        delivery.reassignStepCarrier(stepId(delivery, 2), OTHER_COURIER);

        listener.handle(new DeliveryModified(delivery.snapshot(), NOW));

        verify(repository).createOrUpdate(new CourierIntake(stepId(delivery, 2), SHIPMENT, OTHER_COURIER, ORIGIN,
                USER_ID, OCCURRED_AT));
    }

    @Test
    void shouldNotRecordShipmentFromAnotherDepartment() {
        final Delivery delivery = shipmentDelivery();
        delivery.notifyAcceptedAtDepartment(ORIGIN, BY_DEPARTMENT, STEP_REQUESTED_AT);

        listener.handle(new DeliveryAccepted(delivery.snapshot(), NOW));

        verify(repository, never()).createOrUpdate(any());
    }
}
