package com.warehouse.deliveryreturn.application.port.primary.command;

import com.warehouse.commonassets.identificator.DeviceId;
import com.warehouse.commonassets.identificator.TrackingNumber;
import com.warehouse.deliveryreturn.domain.vo.ReturnToken;

public record ReturnPickupLookupCommand(TrackingNumber scannedTrackingNumber, ReturnToken returnToken, DeviceId deviceId) {
}
