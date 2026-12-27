package com.warehouse.logisticsdelivery.domain;

import com.warehouse.commonassets.identificator.ShipmentId;
import com.warehouse.commonassets.identificator.SupplierId;
import com.warehouse.commonassets.identificator.VehicleId;
import com.warehouse.logisticsdelivery.domain.exception.DeliveryModificationException;
import com.warehouse.logisticsdelivery.domain.model.Delivery;
import com.warehouse.logisticsdelivery.domain.vo.DeliveryCollection;
import org.junit.jupiter.api.Test;

import static com.warehouse.logisticsdelivery.DeliveryFixture.DESTINATION_DEPARTMENT_ID;
import static com.warehouse.logisticsdelivery.DeliveryFixture.USER_ID;
import static com.warehouse.logisticsdelivery.DeliveryFixture.localCourierShipmentDelivery;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class DeliveryCollectionTest {

    private static final SupplierId COLLECTING = new SupplierId(4L);
    private static final VehicleId COLLECTING_VEHICLE = new VehicleId(9L);
    private static final SupplierId ASSIGNED = new SupplierId(3L);
    private static final VehicleId ASSIGNED_VEHICLE = new VehicleId(8L);

    private final Delivery delivery = localCourierShipmentDelivery(new ShipmentId(10L));

    @Test
    void shouldAssignCollectingCourierWhenDeliveryHasNoCourier() {
        delivery.collectBy(COLLECTING, COLLECTING_VEHICLE);

        assertThat(delivery.getSupplierId()).isEqualTo(COLLECTING);
        assertThat(delivery.getVehicleId()).isEqualTo(COLLECTING_VEHICLE);
        assertThat(delivery.getCollectedBy().supplierId()).isEqualTo(COLLECTING);
        assertThat(delivery.getCollectedBy().collectedAt()).isNotNull();
        assertThat(delivery.getCollectedBy().releasedAt()).isNull();
    }

    @Test
    void shouldKeepAssignmentWhenAnotherCourierCollects() {
        delivery.assignSupplier(ASSIGNED, ASSIGNED_VEHICLE);

        delivery.collectBy(COLLECTING, COLLECTING_VEHICLE);

        assertThat(delivery.getSupplierId()).isEqualTo(ASSIGNED);
        assertThat(delivery.getVehicleId()).isEqualTo(ASSIGNED_VEHICLE);
        assertThat(delivery.getCollectedBy().supplierId()).isEqualTo(COLLECTING);
        assertThat(delivery.getCollectedBy().vehicleId()).isEqualTo(COLLECTING_VEHICLE);
        assertThat(delivery.snapshot().collectedBy()).isEqualTo(delivery.getCollectedBy());
    }

    @Test
    void shouldUpdateVehicleWhenAssignedCourierCollectsWithAnotherVehicle() {
        delivery.assignSupplier(COLLECTING, ASSIGNED_VEHICLE);

        delivery.collectBy(COLLECTING, COLLECTING_VEHICLE);

        assertThat(delivery.getVehicleId()).isEqualTo(COLLECTING_VEHICLE);
    }

    @Test
    void shouldRejectCollectionOfCanceledDelivery() {
        delivery.markAsCanceled();

        assertThatThrownBy(() -> delivery.collectBy(COLLECTING, COLLECTING_VEHICLE))
                .isInstanceOf(DeliveryModificationException.class);
        assertThat(delivery.getCollectedBy()).isNull();
    }

    @Test
    void shouldReleaseCollectionWhenAcceptedInDepartment() {
        delivery.collectBy(COLLECTING, COLLECTING_VEHICLE);

        delivery.acceptAtDepartment(DESTINATION_DEPARTMENT_ID, USER_ID);

        assertThat(delivery.getCollectedBy().releasedAt()).isNotNull();
        assertThat(delivery.getCollectedBy().supplierId()).isEqualTo(COLLECTING);
    }

    @Test
    void shouldReleaseCollectionWhenSentOut() {
        delivery.collectBy(COLLECTING, COLLECTING_VEHICLE);

        delivery.sendOut(USER_ID);

        assertThat(delivery.getCollectedBy().releasedAt()).isNotNull();
        assertThat(delivery.getCollectedBy().supplierId()).isEqualTo(COLLECTING);
    }

    @Test
    void shouldKeepFirstReleaseTimeOnSecondAcceptance() {
        delivery.collectBy(COLLECTING, COLLECTING_VEHICLE);
        delivery.acceptAtDepartment(DESTINATION_DEPARTMENT_ID, USER_ID);
        final DeliveryCollection released = delivery.getCollectedBy();

        delivery.acceptAtDepartment(DESTINATION_DEPARTMENT_ID, USER_ID);

        assertThat(delivery.getCollectedBy()).isEqualTo(released);
    }

    @Test
    void shouldAcceptDeliveryThatWasNotCollected() {
        delivery.acceptAtDepartment(DESTINATION_DEPARTMENT_ID, USER_ID);

        assertThat(delivery.getCollectedBy()).isNull();
    }
}
