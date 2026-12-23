package com.warehouse.logisticsdelivery.infrastructure.adapter.secondary;

import com.warehouse.commonassets.enumeration.DeliveryStatus;
import com.warehouse.commonassets.identificator.DeliveryId;
import com.warehouse.commonassets.identificator.DepartmentId;
import com.warehouse.commonassets.identificator.OperatorId;
import com.warehouse.commonassets.identificator.ShipmentId;
import com.warehouse.commonassets.identificator.SupplierId;
import com.warehouse.commonassets.identificator.UserId;
import com.warehouse.commonassets.repository.BaseRepository;
import com.warehouse.commonassets.repository.OperatorContextProvider;
import com.warehouse.commonassets.repository.OperatorDetails;
import com.warehouse.logisticsdelivery.application.port.primary.command.CourierWorkFilter;
import com.warehouse.logisticsdelivery.application.port.primary.result.DeliveryReadItem;
import com.warehouse.logisticsdelivery.application.port.secondary.DeliveryReadModelRepository;
import com.warehouse.logisticsdelivery.domain.enumeration.CourierWorkState;
import com.warehouse.logisticsdelivery.domain.enumeration.DeliveryMethod;
import com.warehouse.logisticsdelivery.domain.enumeration.DeliveryType;
import com.warehouse.logisticsdelivery.domain.enumeration.PickupMethod;
import com.warehouse.logisticsdelivery.domain.model.Delivery;
import com.warehouse.logisticsdelivery.domain.vo.DeliveryReadModelSnapshot;
import com.warehouse.logisticsdelivery.domain.vo.DeliverySnapshot;
import com.warehouse.logisticsdelivery.domain.vo.DeliveryTarget;
import com.warehouse.logisticsdelivery.infrastructure.adapter.secondary.entity.DeliveryReadEntity;
import com.warehouse.logisticsdelivery.infrastructure.adapter.secondary.mapper.DeliveryReadModelMapper;
import jakarta.persistence.EntityManager;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.boot.jdbc.test.autoconfigure.AutoConfigureTestDatabase;
import org.springframework.boot.persistence.autoconfigure.EntityScan;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.data.jpa.repository.config.EnableJpaRepositories;
import org.springframework.test.context.ContextConfiguration;
import org.springframework.test.context.junit.jupiter.SpringExtension;
import org.springframework.transaction.PlatformTransactionManager;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.transaction.support.TransactionTemplate;

import java.time.Instant;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import static com.warehouse.logisticsdelivery.DeliveryFixture.DELIVERY_PICKUP_POINT_ID;
import static com.warehouse.logisticsdelivery.DeliveryFixture.USER_ID;
import static com.warehouse.logisticsdelivery.DeliveryFixture.shipmentDelivery;
import static org.assertj.core.api.Assertions.assertThat;

@ExtendWith(SpringExtension.class)
@DataJpaTest(properties = {
        "spring.jpa.hibernate.ddl-auto=create-drop",
        "spring.liquibase.enabled=false"
})
@AutoConfigureTestDatabase(replace = AutoConfigureTestDatabase.Replace.ANY)
@ContextConfiguration(classes = DeliveryReadModelRepositoryImplTest.Config.class)
@Transactional(propagation = Propagation.NOT_SUPPORTED)
class DeliveryReadModelRepositoryImplTest {

    private static final Instant OCCURRED_AT = Instant.parse("2026-11-27T10:00:00Z");

    private static final SupplierId COURIER_ID = new SupplierId(30L);

    @Autowired
    private DeliveryReadModelRepository repository;

    @Autowired
    private EntityManager entityManager;

    @Autowired
    private PlatformTransactionManager transactionManager;

    @Test
    void shouldCreateReadModelWhenMissing() {
        final Delivery delivery = shipmentDelivery(new ShipmentId(10L));

        sync(delivery.snapshot(), OCCURRED_AT);

        final DeliveryReadEntity entity = read(delivery);
        assertThat(entity.getShipmentId()).isEqualTo(new ShipmentId(10L));
        assertThat(entity.getStepCount()).isEqualTo(delivery.snapshot().deliverySteps().size());
    }

    @Test
    void shouldUpdateReadModelWithNewerEvent() {
        final Delivery delivery = shipmentDelivery(new ShipmentId(11L));
        sync(delivery.snapshot(), OCCURRED_AT);
        delivery.acceptAtDepartment(new DepartmentId(99L), new UserId(7L));

        sync(delivery.snapshot(), OCCURRED_AT.plusSeconds(1));

        assertThat(read(delivery).getCurrentDepartmentId()).isEqualTo(new DepartmentId(99L));
    }

    @Test
    void shouldIgnoreOlderEvent() {
        final Delivery delivery = shipmentDelivery(new ShipmentId(12L));
        final DeliverySnapshot created = delivery.snapshot();
        delivery.complete(null, USER_ID, null);
        sync(delivery.snapshot(), OCCURRED_AT);

        sync(created, OCCURRED_AT.minusSeconds(1));

        assertThat(read(delivery).getDeliveryStatus()).isEqualTo(DeliveryStatus.DELIVERED);
    }

    @Test
    void shouldSplitCourierWorkIntoToDoFailedAndCompleted() {
        final DepartmentId department = new DepartmentId(71L);
        final Delivery planned = assigned(new ShipmentId(20L), department, COURIER_ID);
        final Delivery failed = assigned(new ShipmentId(21L), department, COURIER_ID);
        failed.recordAttempt(DeliveryStatus.UNAVAILABLE, USER_ID, COURIER_ID, department, null, "nobody home", null);
        final Delivery completed = assigned(new ShipmentId(22L), department, COURIER_ID);
        completed.complete(COURIER_ID, USER_ID, department);
        final Delivery canceled = assigned(new ShipmentId(23L), department, COURIER_ID);
        canceled.markAsCanceled();
        final Delivery otherCourier = assigned(new ShipmentId(24L), department, new SupplierId(31L));
        final Delivery otherDepartment = assigned(new ShipmentId(25L), new DepartmentId(72L), COURIER_ID);
        List.of(planned, failed, completed, canceled, otherCourier, otherDepartment)
                .forEach(delivery -> sync(delivery.snapshot(), OCCURRED_AT));

        assertThat(courierWork(department, COURIER_ID, CourierWorkState.TO_DO)).containsExactly(planned.getDeliveryId());
        assertThat(courierWork(department, COURIER_ID, CourierWorkState.FAILED)).containsExactly(failed.getDeliveryId());
        assertThat(courierWork(department, COURIER_ID, CourierWorkState.COMPLETED))
                .containsExactly(completed.getDeliveryId());
        assertThat(this.repository.findCourierWork(filter(department, CourierWorkState.TO_DO)))
                .extracting(DeliveryReadItem::deliveryId)
                .containsExactlyInAnyOrder(planned.getDeliveryId(), otherCourier.getDeliveryId());
        assertThat(this.repository.findCourierWork(new CourierWorkFilter(department, CourierWorkState.COMPLETED,
                LocalDate.now().minusDays(1)))).isEmpty();
    }

    @Test
    void shouldFindOnlyCourierDeliveriesWaitingInTheirDestinationWithoutCourier() {
        final DepartmentId department = new DepartmentId(73L);
        final Delivery waiting = delivery(new ShipmentId(30L), department, department, DeliveryMethod.COURIER);
        final Delivery inTransit = delivery(new ShipmentId(31L), department, new DepartmentId(74L),
                DeliveryMethod.COURIER);
        final Delivery pickupPoint = delivery(new ShipmentId(32L), department, department, DeliveryMethod.PICKUP_POINT);
        List.of(waiting, inTransit, pickupPoint).forEach(delivery -> sync(delivery.snapshot(), OCCURRED_AT));

        assertThat(courierWork(department, null, CourierWorkState.TO_DO)).containsExactly(waiting.getDeliveryId());
    }

    private List<DeliveryId> courierWork(final DepartmentId department, final SupplierId supplierId,
                                         final CourierWorkState state) {
        return this.repository.searchCourierWork(filter(department, state), supplierId, 0, 25).items().stream()
                .map(DeliveryReadItem::deliveryId)
                .toList();
    }

    private CourierWorkFilter filter(final DepartmentId department, final CourierWorkState state) {
        return new CourierWorkFilter(department, state, LocalDate.now());
    }

    private Delivery assigned(final ShipmentId shipmentId, final DepartmentId department, final SupplierId supplierId) {
        final Delivery delivery = delivery(shipmentId, department, department, DeliveryMethod.COURIER);
        delivery.assignSupplier(supplierId, null);
        return delivery;
    }

    private Delivery delivery(final ShipmentId shipmentId, final DepartmentId origin, final DepartmentId destination,
                              final DeliveryMethod method) {
        return new Delivery(DeliveryTarget.shipment(shipmentId), shipmentId, DeliveryType.OUTBOUND, origin, destination,
                PickupMethod.DEPARTMENT, method, null,
                method == DeliveryMethod.PICKUP_POINT ? DELIVERY_PICKUP_POINT_ID : null, null, false, USER_ID);
    }

    private void sync(final DeliverySnapshot snapshot, final Instant occurredAt) {
        new TransactionTemplate(this.transactionManager).executeWithoutResult(status ->
                this.repository.sync(new DeliveryReadModelSnapshot(snapshot, occurredAt)));
    }

    private DeliveryReadEntity read(final Delivery delivery) {
        return new TransactionTemplate(this.transactionManager).execute(status ->
                this.entityManager.find(DeliveryReadEntity.class, delivery.getDeliveryId()));
    }

    @Configuration
    @EnableJpaRepositories(basePackageClasses = DeliveryReadEntity.class)
    @EntityScan(basePackageClasses = DeliveryReadEntity.class)
    static class Config {

        @Bean
        OperatorContextProvider operatorContextProvider() {
            return () -> Optional.of(new OperatorDetails(OperatorId.of(10L), new UserId(7L), new DepartmentId(1L)));
        }

        @Bean
        DeliveryReadModelRepository deliveryReadModelRepository(final EntityManager entityManager,
                                                                final OperatorContextProvider operatorContextProvider) {
            return new DeliveryReadModelRepositoryImpl(
                    new BaseRepository<DeliveryReadEntity>(entityManager, operatorContextProvider),
                    new DeliveryReadModelMapper());
        }
    }
}
