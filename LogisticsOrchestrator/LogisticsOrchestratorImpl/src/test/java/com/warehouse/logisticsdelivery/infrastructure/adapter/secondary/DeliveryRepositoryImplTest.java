package com.warehouse.logisticsdelivery.infrastructure.adapter.secondary;

import com.warehouse.commonassets.identificator.DeliveryId;
import com.warehouse.commonassets.identificator.DepartmentId;
import com.warehouse.commonassets.identificator.ShipmentId;
import com.warehouse.commonassets.identificator.SupplierId;
import com.warehouse.commonassets.identificator.TenantId;
import com.warehouse.commonassets.identificator.UserId;
import com.warehouse.commonassets.identificator.VehicleId;
import com.warehouse.commonassets.repository.BaseRepository;
import com.warehouse.commonassets.repository.TenantContextProvider;
import com.warehouse.commonassets.repository.TenantDetails;
import com.warehouse.logisticsdelivery.application.port.secondary.DeliveryRepository;
import com.warehouse.logisticsdelivery.domain.model.Delivery;
import com.warehouse.logisticsdelivery.infrastructure.adapter.secondary.entity.DeliveryEntity;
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

import java.util.List;
import java.util.Optional;

import static com.warehouse.logisticsdelivery.DeliveryFixture.DESTINATION_DEPARTMENT_ID;
import static com.warehouse.logisticsdelivery.DeliveryFixture.USER_ID;
import static com.warehouse.logisticsdelivery.DeliveryFixture.localCourierShipmentDelivery;
import static org.assertj.core.api.Assertions.assertThat;

@ExtendWith(SpringExtension.class)
@DataJpaTest(properties = {
        "spring.jpa.hibernate.ddl-auto=create-drop",
        "spring.liquibase.enabled=false"
})
@AutoConfigureTestDatabase(replace = AutoConfigureTestDatabase.Replace.ANY)
@ContextConfiguration(classes = DeliveryRepositoryImplTest.Config.class)
class DeliveryRepositoryImplTest {

    private static final SupplierId COLLECTING = new SupplierId(4L);
    private static final SupplierId OTHER = new SupplierId(3L);
    private static final VehicleId VEHICLE_ID = new VehicleId(9L);

    @Autowired
    private DeliveryRepository repository;

    @Autowired
    private EntityManager entityManager;

    @Test
    void shouldListOnlyShipmentsStillHeldByCourier() {
        final Delivery own = delivery(1L);
        own.collectBy(COLLECTING, VEHICLE_ID);
        final Delivery ofAnotherCourier = delivery(2L);
        ofAnotherCourier.assignSupplier(OTHER, null);
        ofAnotherCourier.collectBy(COLLECTING, VEHICLE_ID);
        final Delivery accepted = delivery(3L);
        accepted.collectBy(COLLECTING, VEHICLE_ID);
        accepted.acceptAtDepartment(DESTINATION_DEPARTMENT_ID, USER_ID);
        final Delivery canceled = delivery(4L);
        canceled.collectBy(COLLECTING, VEHICLE_ID);
        canceled.markAsCanceled();
        final Delivery collectedByOther = delivery(5L);
        collectedByOther.collectBy(new SupplierId(5L), VEHICLE_ID);
        final Delivery onlyAssigned = delivery(6L);
        onlyAssigned.assignSupplier(COLLECTING, VEHICLE_ID);
        save(own, ofAnotherCourier, accepted, canceled, collectedByOther, onlyAssigned);

        assertThat(collected(0, 25)).containsExactly(ofAnotherCourier.getDeliveryId(), own.getDeliveryId());
    }

    @Test
    void shouldPageCollectedShipments() {
        final Delivery first = delivery(1L);
        first.collectBy(COLLECTING, VEHICLE_ID);
        final Delivery second = delivery(2L);
        second.collectBy(COLLECTING, VEHICLE_ID);
        save(first, second);

        assertThat(collected(1, 1)).containsExactly(first.getDeliveryId());
    }

    private Delivery delivery(final Long shipmentId) {
        return localCourierShipmentDelivery(new ShipmentId(shipmentId));
    }

    private void save(final Delivery... deliveries) {
        List.of(deliveries).forEach(this.repository::createOrUpdate);
        this.entityManager.flush();
        this.entityManager.clear();
    }

    private List<DeliveryId> collected(final int offset, final int limit) {
        return this.repository.findCollectedBy(COLLECTING, offset, limit).stream()
                .map(Delivery::getDeliveryId)
                .toList();
    }

    @Configuration
    @EnableJpaRepositories(basePackageClasses = DeliveryEntity.class)
    @EntityScan(basePackageClasses = DeliveryEntity.class)
    static class Config {

        @Bean
        TenantContextProvider tenantContextProvider() {
            return () -> Optional.of(new TenantDetails(TenantId.of(10L), new UserId(7L), new DepartmentId(1L)));
        }

        @Bean
        DeliveryRepository deliveryRepository(final EntityManager entityManager,
                                              final TenantContextProvider tenantContextProvider) {
            return new DeliveryRepositoryImpl(
                    new BaseRepository<DeliveryEntity>(entityManager, tenantContextProvider));
        }
    }
}
