package com.warehouse.deliveryreturn.domain.vo;

import java.util.List;

import com.warehouse.commonassets.identificator.SupplierId;

public class ReturnTokenResponse {
    private final List<ReturnPackageResponse> returnPackageResponses;
    private final SupplierId supplierId;

    public ReturnTokenResponse(final List<ReturnPackageResponse> returnPackageResponses, final SupplierId supplierId) {
        this.returnPackageResponses = returnPackageResponses;
        this.supplierId = supplierId;
    }

    public List<ReturnPackageResponse> getDeliveryReturnSignatures() {
        return returnPackageResponses;
    }

    public SupplierId getSupplierId() {
        return supplierId;
    }
}
