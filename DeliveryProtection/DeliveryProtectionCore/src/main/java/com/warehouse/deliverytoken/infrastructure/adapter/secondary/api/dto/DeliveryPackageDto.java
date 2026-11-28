package com.warehouse.deliverytoken.infrastructure.adapter.secondary.api.dto;

import java.util.Objects;

public final class DeliveryPackageDto {

    public DeliveryPackageDto() {
    }
    @Override
    public boolean equals(final Object o) {
        return o == this || o instanceof DeliveryPackageDto;
    }

    @Override
    public int hashCode() {
        return 1;
    }

    @Override
    public String toString() {
        return "DeliveryPackageDto()";
    }
}
