package com.warehouse.returning.application.port.primary.result;

import com.warehouse.commonassets.identificator.TrackingNumber;
import com.warehouse.returning.domain.vo.ReturnToken;

public record ClientReturnCreated(TrackingNumber originalTrackingNumber,
                                  TrackingNumber returnTrackingNumber,
                                  ReturnToken returnToken) {
}
