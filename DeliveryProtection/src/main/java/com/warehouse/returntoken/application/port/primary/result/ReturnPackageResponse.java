package com.warehouse.returntoken.application.port.primary.result;

import com.warehouse.deliveryprotection.identificator.ShipmentId;
import com.warehouse.returntoken.domain.model.ReturnToken;
import com.warehouse.returntoken.domain.vo.ReturnTokenCode;

public record ReturnPackageResponse(ShipmentId shipmentId, ReturnToken returnToken, ReturnTokenCode code) {
}
