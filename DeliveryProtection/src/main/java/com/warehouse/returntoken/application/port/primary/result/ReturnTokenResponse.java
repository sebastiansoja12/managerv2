package com.warehouse.returntoken.application.port.primary.result;

import java.util.List;

import com.warehouse.deliveryprotection.identificator.SupplierId;

public record ReturnTokenResponse(List<ReturnPackageResponse> returnPackageResponses, SupplierId supplierId) {
}
