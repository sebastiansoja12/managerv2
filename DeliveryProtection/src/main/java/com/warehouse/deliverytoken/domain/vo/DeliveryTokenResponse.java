package com.warehouse.deliverytoken.domain.vo;

import java.util.List;

public record DeliveryTokenResponse(List<DeliveryPackageResponse> packageResponses,
                                    String supplierCode) {
}
