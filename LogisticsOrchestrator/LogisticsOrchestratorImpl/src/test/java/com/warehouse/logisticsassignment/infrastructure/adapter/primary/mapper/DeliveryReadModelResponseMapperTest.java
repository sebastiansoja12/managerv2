package com.warehouse.logisticsassignment.infrastructure.adapter.primary.mapper;

import java.util.Map;
import com.warehouse.commonassets.identificator.SupplierId;
import com.warehouse.commonassets.identificator.TrackingNumber;
import com.warehouse.commonassets.enumeration.DeliveryStatus;
import com.warehouse.commonassets.identificator.DeliveryId;
import com.warehouse.commonassets.identificator.DepartmentId;
import com.warehouse.commonassets.identificator.ShipmentId;
import com.warehouse.logisticsassignment.application.port.primary.result.DeliveryReadItem;
import com.warehouse.logisticsassignment.application.port.primary.result.DeliveryReadPage;
import com.warehouse.logisticsassignment.domain.enumeration.DeliveryLifecycleStatus;
import com.warehouse.logisticsassignment.domain.enumeration.DeliveryMethod;
import com.warehouse.logisticsassignment.domain.enumeration.DeliveryTargetType;
import com.warehouse.logisticsassignment.domain.enumeration.DeliveryType;
import com.warehouse.logisticsassignment.infrastructure.adapter.primary.api.DeliveryReadItemResponseDto;
import com.warehouse.logisticsassignment.infrastructure.adapter.primary.api.DeliveryReadPageResponseDto;
import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;
import java.util.List;

import static com.warehouse.logisticsassignment.CourierAssignmentFixture.DESTINATION_DEPARTMENT_ID;
import static org.assertj.core.api.Assertions.assertThat;

class DeliveryReadModelResponseMapperTest {

    private static final DepartmentId ORIGIN_DEPARTMENT_ID = new DepartmentId(3L);

    @Test
    void shouldMapReadPageToResponse() {
        final LocalDateTime createdAt = LocalDateTime.of(2026, 10, 20, 9, 0);
        final DeliveryReadPage page = new DeliveryReadPage(List.of(new DeliveryReadItem(new DeliveryId("delivery-1"),
                new ShipmentId(10L), DeliveryTargetType.SHIPMENT, "10", DeliveryType.OUTBOUND, DeliveryStatus.DEPOT,
                DeliveryLifecycleStatus.CREATED, ORIGIN_DEPARTMENT_ID, DESTINATION_DEPARTMENT_ID, ORIGIN_DEPARTMENT_ID,
                DeliveryMethod.COURIER, 1, createdAt, null, new SupplierId(30L), DeliveryStatus.UNAVAILABLE)), 2, 25, true);

        final DeliveryReadPageResponseDto response = new DeliveryReadModelResponseMapper().map(page,
                Map.of(new ShipmentId(10L), new TrackingNumber("MGR-10")));

        assertThat(response.page()).isEqualTo(2);
        assertThat(response.size()).isEqualTo(25);
        assertThat(response.hasNext()).isTrue();
        final DeliveryReadItemResponseDto item = response.items().get(0);
        assertThat(item.id()).isEqualTo("delivery-1");
        assertThat(item.shipmentId()).isEqualTo("10");
        assertThat(item.trackingNumber()).isEqualTo("MGR-10");
        assertThat(item.targetType()).isEqualTo("SHIPMENT");
        assertThat(item.deliveryStatus()).isEqualTo("DEPOT");
        assertThat(item.lifecycleStatus()).isEqualTo("CREATED");
        assertThat(item.originDepartmentId()).isEqualTo("3");
        assertThat(item.destinationDepartmentId()).isEqualTo("5");
        assertThat(item.currentDepartmentId()).isEqualTo("3");
        assertThat(item.method()).isEqualTo("COURIER");
        assertThat(item.stepCount()).isEqualTo(1);
        assertThat(item.createdAt()).isEqualTo(createdAt);
        assertThat(item.supplierId()).isEqualTo("30");
        assertThat(item.lastStepStatus()).isEqualTo("UNAVAILABLE");
    }
}
