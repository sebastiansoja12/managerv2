package com.warehouse.deliveryreturn.domain.vo;

import com.warehouse.commonassets.identificator.TrackingNumber;

public record ReturnLabel(TrackingNumber originalTrackingNumber, TrackingNumber returnTrackingNumber,
                          LabelParty sender, LabelParty recipient) {
}
