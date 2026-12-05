package com.warehouse.deliveryreturn.domain.model;

import java.util.List;

import com.warehouse.commonassets.identificator.SupplierId;
import com.warehouse.deliveryreturn.domain.vo.ReturnPackageRequest;

public class ReturnTokenRequest {
    private List<ReturnPackageRequest> returnPackageRequests;
    private SupplierId supplierId;

    public ReturnTokenRequest(final List<ReturnPackageRequest> returnPackageRequests, final SupplierId supplierId) {
        this.returnPackageRequests = returnPackageRequests;
        this.supplierId = supplierId;
    }

    public List<ReturnPackageRequest> getReturnPackageRequests() {
        return returnPackageRequests;
    }

    public void setReturnPackageRequests(final List<ReturnPackageRequest> returnPackageRequests) {
        this.returnPackageRequests = returnPackageRequests;
    }

    public SupplierId getSupplierId() {
        return supplierId;
    }

    public void setSupplierId(final SupplierId supplierId) {
        this.supplierId = supplierId;
    }

    public static ReturnTokenRequestBuilder builder() {
        return new ReturnTokenRequestBuilder();
    }

    public static class ReturnTokenRequestBuilder {

        private List<ReturnPackageRequest> returnPackageRequests;
        private SupplierId supplierId;

        ReturnTokenRequestBuilder() {
        }

        public ReturnTokenRequestBuilder returnPackageRequests(final List<ReturnPackageRequest> returnPackageRequests) {
            this.returnPackageRequests = returnPackageRequests;
            return this;
        }

        public ReturnTokenRequestBuilder supplierId(final SupplierId supplierId) {
            this.supplierId = supplierId;
            return this;
        }

        public ReturnTokenRequest build() {
            return new ReturnTokenRequest(returnPackageRequests, supplierId);
        }
    }
}
