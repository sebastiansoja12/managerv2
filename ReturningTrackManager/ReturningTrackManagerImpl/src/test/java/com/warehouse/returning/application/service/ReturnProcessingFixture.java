package com.warehouse.returning.application.service;

import com.warehouse.returning.domain.vo.DepartmentId;
import com.warehouse.returning.domain.vo.OperatorId;
import com.warehouse.returning.domain.enumeration.ReasonCode;
import com.warehouse.returning.domain.model.ReturnPackage;
import com.warehouse.returning.domain.model.ReturnStatus;
import com.warehouse.returning.domain.vo.*;
import java.time.Instant;

public final class ReturnProcessingFixture {

    public static final ShipmentId RETURN_SHIPMENT_ID = new ShipmentId(789L);

    private ReturnProcessingFixture() {
    }

    public static ReturnPackage returning(final ReturnStatus status) {
        return returning(status, new ReturnToken("123456"));
    }

    public static ReturnPackage awaitingReturnToken() {
        return returning(ReturnStatus.CREATED, null);
    }

    private static ReturnPackage returning(final ReturnStatus status, final ReturnToken returnToken) {
        return ReturnPackage.builder()
                .returnPackageId(new ReturnPackageId(123L))
                .shipmentId(new ShipmentId(456L))
                .returnShipmentId(RETURN_SHIPMENT_ID)
                .reason("Damaged parcel")
                .returnStatus(status)
                .returnToken(returnToken)
                .assignedDepartmentId(new DepartmentId(3L))
                .assignedTo(new UserId(11L))
                .processedBy(new UserId(12L))
                .reasonCode(ReasonCode.DAMAGED)
                .operatorId(new OperatorId(7L))
                .createdAt(Instant.parse("2026-09-01T12:00:00Z"))
                .updatedAt(Instant.parse("2026-09-01T12:00:00Z"))
                .build();
    }
}
