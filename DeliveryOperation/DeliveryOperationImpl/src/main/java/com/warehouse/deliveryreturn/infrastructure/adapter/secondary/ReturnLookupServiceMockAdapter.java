package com.warehouse.deliveryreturn.infrastructure.adapter.secondary;

import com.warehouse.commonassets.identificator.DeviceId;
import com.warehouse.commonassets.identificator.ShipmentId;
import com.warehouse.deliveryreturn.domain.enumeration.ReturnPickupLookupFailure;
import com.warehouse.deliveryreturn.domain.exception.ReturnPickupLookupException;
import com.warehouse.deliveryreturn.application.port.secondary.ReturnLookupServicePort;
import com.warehouse.deliveryreturn.domain.vo.ReturnLookupResult;
import com.warehouse.deliveryreturn.domain.vo.ReturnToken;

public class ReturnLookupServiceMockAdapter implements ReturnLookupServicePort {

    @Override
    public ReturnLookupResult lookup(final ShipmentId originalShipmentId, final ReturnToken returnToken,
                                     final DeviceId deviceId) {
        throw new ReturnPickupLookupException(ReturnPickupLookupFailure.UNAVAILABLE);
    }
}
