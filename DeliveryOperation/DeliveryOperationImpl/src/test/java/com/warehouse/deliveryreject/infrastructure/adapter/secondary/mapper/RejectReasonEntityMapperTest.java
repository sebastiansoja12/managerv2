package com.warehouse.deliveryreject.infrastructure.adapter.secondary.mapper;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;

import com.warehouse.commonassets.enumeration.DeliveryStatus;
import com.warehouse.commonassets.identificator.DepartmentId;
import com.warehouse.commonassets.identificator.ShipmentId;
import com.warehouse.commonassets.identificator.SupplierCode;
import com.warehouse.commonassets.identificator.SupplierId;
import com.warehouse.commonassets.identificator.TrackingNumber;
import com.warehouse.deliveryreject.domain.model.DeliveryReject;
import com.warehouse.deliveryreject.domain.model.DeliveryRejectFactory;
import com.warehouse.deliveryreject.domain.vo.DeliveryRejectDetails;
import com.warehouse.deliveryreject.domain.vo.RejectReason;
import com.warehouse.deliveryreject.infrastructure.adapter.secondary.entity.RejectReasonEntity;

class RejectReasonEntityMapperTest {

    private static final ShipmentId SHIPMENT_ID = new ShipmentId(1L);
    private static final DepartmentId DEPARTMENT_ID = new DepartmentId(10L);
    private static final SupplierCode SUPPLIER_CODE = new SupplierCode("SUP-01");
    private static final SupplierId SUPPLIER_ID = new SupplierId(20L);
    private static final RejectReason REJECT_REASON = new RejectReason("Damaged");

    @Test
    void shouldMapDeliveryRejectToEntity() {
        final DeliveryReject deliveryReject = new DeliveryRejectFactory().create(SHIPMENT_ID, DEPARTMENT_ID, SUPPLIER_ID,
                new DeliveryRejectDetails(new TrackingNumber("TRK-1"), SUPPLIER_CODE, DeliveryStatus.REJECTED,
                        REJECT_REASON));

        final RejectReasonEntity entity = RejectReasonEntityMapper.toEntity(deliveryReject);
        assertThat(entity.getDeliveryRejectId()).isEqualTo(deliveryReject.deliveryRejectId());
        assertThat(entity.getShipmentId()).isEqualTo(SHIPMENT_ID);
        assertThat(entity.getDepartmentId()).isEqualTo(DEPARTMENT_ID);
        assertThat(entity.getSupplierId()).isEqualTo(SUPPLIER_ID);
        assertThat(entity.getDeliveryStatus()).isEqualTo("REJECTED");
        assertThat(entity.getReason()).isEqualTo("Damaged");
    }
}
