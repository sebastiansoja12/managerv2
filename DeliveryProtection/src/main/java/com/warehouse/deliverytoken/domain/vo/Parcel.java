package com.warehouse.deliverytoken.domain.vo;

import com.warehouse.deliverytoken.domain.enumeration.ShipmentType;

public record Parcel(Long id,
                     Long parcelRelatedId,
                     ShipmentType shipmentType,
                     String destination) {
}
