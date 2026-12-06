package com.warehouse.returntoken.application.port.primary.command;

import com.warehouse.deliveryprotection.identificator.OperatorId;
import com.warehouse.deliveryprotection.identificator.SupplierId;
import com.warehouse.deliveryprotection.identificator.UserId;
import com.warehouse.returntoken.domain.enumeration.DeliveryStatus;
import org.springframework.web.client.RestClientException;

import java.util.List;

public record ReturnTokenRequest(List<ReturnPackageRequest> returnPackageRequests, SupplierId supplierId,
                                 OperatorId operatorId, UserId userId) {

    public void checkAllShipmentsHaveCorrectDeliveryStatus() {
        for (final ReturnPackageRequest returnPackageRequest : returnPackageRequests) {
            if (!DeliveryStatus.RETURN.equals(returnPackageRequest.deliveryStatus())) {
                throw new RestClientException("Wrong delivery status for shipment " + returnPackageRequest.shipmentId());
            }
        }
    }

    public List<ReturnPackageRequest> filterOutAllLockedShipments() {
        return returnPackageRequests.stream()
                .filter(returnPackageRequest -> !Boolean.TRUE.equals(returnPackageRequest.locked()))
                .toList();
    }
}
