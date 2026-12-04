package com.warehouse.deliveryreturn.domain.model;

import java.util.List;

import com.warehouse.deliveryreturn.domain.vo.ReturnPackageRequest;
import com.warehouse.deliveryreturn.domain.vo.Supplier;

public class ReturnTokenRequest {
    private List<ReturnPackageRequest> returnPackageRequests;
    private Supplier supplier;

    public ReturnTokenRequest(final List<ReturnPackageRequest> returnPackageRequests, final Supplier supplier) {
        this.returnPackageRequests = returnPackageRequests;
        this.supplier = supplier;
    }

    public List<ReturnPackageRequest> getReturnPackageRequests() {
        return returnPackageRequests;
    }

    public void setReturnPackageRequests(final List<ReturnPackageRequest> returnPackageRequests) {
        this.returnPackageRequests = returnPackageRequests;
    }

    public Supplier getSupplier() {
        return supplier;
    }

    public void setSupplier(final Supplier supplier) {
        this.supplier = supplier;
    }

    public static ReturnTokenRequestBuilder builder() {
        return new ReturnTokenRequestBuilder();
    }

    public static class ReturnTokenRequestBuilder {

        private List<ReturnPackageRequest> returnPackageRequests;
        private Supplier supplier;

        ReturnTokenRequestBuilder() {
        }

        public ReturnTokenRequestBuilder returnPackageRequests(final List<ReturnPackageRequest> returnPackageRequests) {
            this.returnPackageRequests = returnPackageRequests;
            return this;
        }

        public ReturnTokenRequestBuilder supplier(final Supplier supplier) {
            this.supplier = supplier;
            return this;
        }

        public ReturnTokenRequest build() {
            return new ReturnTokenRequest(returnPackageRequests, supplier);
        }
    }
}
