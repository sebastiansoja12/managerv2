package com.warehouse.deliverytoken.infrastructure.adapter.secondary.mapper;

import com.warehouse.commonassets.enumeration.ShipmentType;
import com.warehouse.deliverytoken.domain.vo.Parcel;
import com.warehouse.deliverytoken.infrastructure.adapter.secondary.api.dto.ParcelDto;
import com.warehouse.deliverytoken.infrastructure.adapter.secondary.api.enumeration.ParcelTypeDto;

public class ParcelResponseMapper {

    public Parcel map(final ParcelDto parcel) {
        return new Parcel(
                parcel.getParcelId().getValue(),
                parcel.getParcelRelatedId(),
                mapToParcelType(parcel.getParcelType()),
                parcel.getDestination()
        );
    }

    public ShipmentType mapToParcelType(final ParcelTypeDto parcelType) {
        return switch (parcelType) {
            case PARENT -> ShipmentType.PARENT;
            case CHILD -> ShipmentType.CHILD;
        };
    }
}
