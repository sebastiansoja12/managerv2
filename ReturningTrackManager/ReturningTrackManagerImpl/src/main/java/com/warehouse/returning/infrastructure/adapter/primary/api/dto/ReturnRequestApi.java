package com.warehouse.returning.infrastructure.adapter.primary.api.dto;

import java.util.List;

public record ReturnRequestApi(
        List<ReturnPackageRequestApi> requests
) {
    @Override
    public String toString() {
        return "ReturnRequestApi{" +
                "requests=" + requests.toString() +
                '}';
    }

    public String getClassName() {
        return this.getClass().getSimpleName();
    }

    public static ReturnRequestApiBuilder builder() {
        return new ReturnRequestApiBuilder();
    }

    public static class ReturnRequestApiBuilder {

        private List<ReturnPackageRequestApi> requests;

        ReturnRequestApiBuilder() {
        }

        public ReturnRequestApiBuilder requests(final List<ReturnPackageRequestApi> requests) {
            this.requests = requests;
            return this;
        }

        public ReturnRequestApi build() {
            return new ReturnRequestApi(requests);
        }
    }
}
