package com.warehouse.returntoken.application.port.primary.result;

import com.warehouse.commonassets.identificator.ShipmentId;
import com.warehouse.returntoken.domain.model.ReturnToken;

public record ReturnPackageResponse(ShipmentId shipmentId, ReturnToken returnToken, String code) {
}
