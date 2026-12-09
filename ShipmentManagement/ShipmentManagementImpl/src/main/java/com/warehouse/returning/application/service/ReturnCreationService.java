package com.warehouse.returning.application.service;

import java.util.List;

import org.springframework.transaction.support.TransactionTemplate;

import com.warehouse.commonassets.identificator.DepartmentId;
import com.warehouse.commonassets.identificator.ShipmentId;
import com.warehouse.commonassets.identificator.UserId;
import com.warehouse.returning.application.port.secondary.ReturningTrackManagerServicePort;
import com.warehouse.returning.application.port.secondary.ShipmentServicePort;
import com.warehouse.returning.domain.enumeration.ReasonCode;
import com.warehouse.returning.domain.model.ReturnableShipment;
import com.warehouse.returning.domain.vo.CreateReturnRequest;
import com.warehouse.returning.domain.vo.CreatedReturn;

public class ReturnCreationService {

    private final ShipmentServicePort shipmentServicePort;
    private final ReturningTrackManagerServicePort returningTrackManagerServicePort;
    private final TransactionTemplate transactionTemplate;

    public ReturnCreationService(final ShipmentServicePort shipmentServicePort,
                                 final ReturningTrackManagerServicePort returningTrackManagerServicePort,
                                 final TransactionTemplate transactionTemplate) {
        this.shipmentServicePort = shipmentServicePort;
        this.returningTrackManagerServicePort = returningTrackManagerServicePort;
        this.transactionTemplate = transactionTemplate;
    }

    public List<CreatedReturn> create(final ReturnableShipment shipment,
                                      final DepartmentId departmentId,
                                      final UserId userId,
                                      final String reason,
                                      final ReasonCode reasonCode) {
        return transactionTemplate.execute(status -> {
            final ShipmentId returnShipmentId = shipmentServicePort.createReturnShipmentDraft(shipment.shipmentId());
            final CreateReturnRequest request = new CreateReturnRequest(
                    shipment.shipmentId(), returnShipmentId, reason, departmentId, userId, reasonCode);
            final List<CreatedReturn> createdReturns = returningTrackManagerServicePort.create(request);
            if (createdReturns.stream().anyMatch(created -> !returnShipmentId.equals(created.returnShipmentId()))) {
                throw new IllegalArgumentException("Return for shipment already exists");
            }
            return createdReturns;
        });
    }
}
