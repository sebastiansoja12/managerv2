package com.warehouse.returntoken.application.port.primary.command;

import java.util.List;

import org.springframework.web.client.RestClientException;

import com.warehouse.commonassets.enumeration.DeliveryStatus;
import com.warehouse.commonassets.identificator.OperatorId;
import com.warehouse.commonassets.identificator.UserId;
import com.warehouse.returntoken.domain.vo.Supplier;

public class ReturnTokenRequest {
    private final List<ReturnPackageRequest> returnPackageRequests;
    private final Supplier supplier;
    private final OperatorId operatorId;
    private final UserId userId;

    public ReturnTokenRequest(final List<ReturnPackageRequest> returnPackageRequests, final Supplier supplier,
                              final OperatorId operatorId, final UserId userId) {
        this.returnPackageRequests = returnPackageRequests;
        this.supplier = supplier;
        this.operatorId = operatorId;
        this.userId = userId;
    }

    public List<ReturnPackageRequest> getReturnPackageRequests() {
        return returnPackageRequests;
    }

    public Supplier getSupplier() {
        return supplier;
    }

    public OperatorId getOperatorId() {
        return operatorId;
    }

    public UserId getUserId() {
        return userId;
    }

    public void checkAllShipmentsHaveCorrectDeliveryStatus() {
        for (final ReturnPackageRequest returnPackageRequest : returnPackageRequests) {
            if (!returnPackageRequest.getDeliveryStatus().equals(DeliveryStatus.RETURN)) {
                throw new RestClientException("Wrong delivery status for shipment {} " + returnPackageRequest.getShipmentId());
            }
        }
    }

    public List<ReturnPackageRequest> filterOutAllLockedShipments() {
        return this.returnPackageRequests
                .stream()
                .filter(returnPackageRequest -> !returnPackageRequest.isLocked())
                .toList();
    }

    public static ReturnTokenRequestBuilder builder() {
        return new ReturnTokenRequestBuilder();
    }

    public static class ReturnTokenRequestBuilder {

        private List<ReturnPackageRequest> returnPackageRequests;
        private Supplier supplier;
        private OperatorId operatorId;
        private UserId userId;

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

        public ReturnTokenRequestBuilder operatorId(final OperatorId operatorId) {
            this.operatorId = operatorId;
            return this;
        }

        public ReturnTokenRequestBuilder userId(final UserId userId) {
            this.userId = userId;
            return this;
        }

        public ReturnTokenRequest build() {
            return new ReturnTokenRequest(returnPackageRequests, supplier, operatorId, userId);
        }
    }
}
