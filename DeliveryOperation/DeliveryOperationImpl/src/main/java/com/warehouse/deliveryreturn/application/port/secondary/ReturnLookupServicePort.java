package com.warehouse.deliveryreturn.application.port.secondary;

import com.warehouse.commonassets.identificator.DeviceId;
import com.warehouse.commonassets.identificator.ShipmentId;
import com.warehouse.deliveryreturn.domain.vo.ReturnLookupResult;
import com.warehouse.deliveryreturn.domain.vo.ReturnToken;

public interface ReturnLookupServicePort {

    ReturnLookupResult lookup(final ShipmentId originalShipmentId, final ReturnToken returnToken, final DeviceId deviceId);
}
