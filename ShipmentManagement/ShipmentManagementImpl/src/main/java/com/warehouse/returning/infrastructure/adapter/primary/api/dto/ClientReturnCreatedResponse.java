package com.warehouse.returning.infrastructure.adapter.primary.api.dto;

import com.warehouse.commonassets.identificator.TrackingNumber;

public record ClientReturnCreatedResponse(TrackingNumber originalTrackingNumber,
                                          TrackingNumber returnTrackingNumber,
                                          String returnToken) {
}
