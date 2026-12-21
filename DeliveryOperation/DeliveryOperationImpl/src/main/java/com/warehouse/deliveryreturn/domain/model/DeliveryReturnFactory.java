package com.warehouse.deliveryreturn.domain.model;

import java.util.List;

import com.warehouse.commonassets.enumeration.DeliveryStatus;
import com.warehouse.commonassets.enumeration.ProcessType;
import com.warehouse.commonassets.enumeration.ServiceType;
import com.warehouse.commonassets.exception.ProcessFailureDetails;
import com.warehouse.commonassets.identificator.ProcessId;
import com.warehouse.deliveryreturn.domain.exception.DeliveryReturnDetailsException;
import com.warehouse.deliveryreturn.domain.exception.WrongDeliveryStatusException;
import com.warehouse.deliveryreturn.domain.exception.WrongProcessTypeException;
import com.warehouse.deliveryreturn.domain.vo.ReturnCourier;
import com.warehouse.deliveryreturn.domain.vo.ReturnItemDetails;

public class DeliveryReturnFactory {

    public DeliveryReturn create(final ProcessId processId,
                                 final ProcessType processType,
                                 final ReturnCourier deviceCourier,
                                 final List<ReturnItemDetails> items) {
        if (items == null || items.isEmpty()) {
            throw new DeliveryReturnDetailsException("Delivery return details cannot be null");
        }
        if (processType != ProcessType.RETURN) {
            throw new WrongProcessTypeException(403, "Wrong process type");
        }
        ensureReturnStatuses(processId, items);
        return DeliveryReturn.issue(processId, deviceCourier, items.stream().map(ReturnItem::new).toList());
    }

    private void ensureReturnStatuses(final ProcessId processId, final List<ReturnItemDetails> items) {
        items.stream()
                .filter(item -> item.deliveryStatus() != DeliveryStatus.RETURN)
                .findFirst()
                .ifPresent(item -> {
                    throw new WrongDeliveryStatusException(ProcessFailureDetails.now(processId,
                            ServiceType.LOGISTICS_ORCHESTRATOR.name(), ServiceType.DELIVERY_OPERATION.name(),
                            "Wrong delivery status %s for shipment %s".formatted(item.deliveryStatus(),
                                    item.trackingNumber().value())));
                });
    }
}
