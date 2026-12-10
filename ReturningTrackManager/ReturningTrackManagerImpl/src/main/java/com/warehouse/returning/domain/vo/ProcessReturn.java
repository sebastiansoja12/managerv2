package com.warehouse.returning.domain.vo;

import com.warehouse.returning.domain.model.ReturnPackage;
import com.warehouse.returning.domain.model.ReturnStatus;

public record ProcessReturn(ShipmentId shipmentId, ShipmentId returnShipmentId, ReturnId returnId,
                            ReturnStatus processStatus, ReturnToken returnToken) {
    public static ProcessReturn from(final ReturnPackage returnPackage) {
        return from(returnPackage, null);
    }

    public static ProcessReturn from(final ReturnPackage returnPackage, final ReturnToken returnToken) {
        return new ProcessReturn(returnPackage.getShipmentId(), returnPackage.getReturnShipmentId(),
                new ReturnId(returnPackage.getReturnPackageId().value()), returnPackage.getReturnStatus(),
                returnToken);
    }
}
