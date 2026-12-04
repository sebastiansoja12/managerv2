package com.warehouse.deliverytoken.domain.vo;

public record DeliveryPackageResponse(Parcel parcel,
                                      String supplierTokenServiceApplicationId,
                                      ProtectedDelivery protectedDelivery) {
}
