package com.warehouse.returntoken.application.port.primary.result;

import java.util.List;

import com.warehouse.returntoken.domain.vo.Supplier;


public class ReturnTokenResponse {
    private final List<ReturnPackageResponse> returnPackageResponses;
    private final Supplier supplier;

    public ReturnTokenResponse(final List<ReturnPackageResponse> returnPackageResponses, final Supplier supplier) {
        this.returnPackageResponses = returnPackageResponses;
        this.supplier = supplier;
    }

    public List<ReturnPackageResponse> getReturnPackageResponses() {
        return returnPackageResponses;
    }

    public Supplier getSupplier() {
        return supplier;
    }
}
