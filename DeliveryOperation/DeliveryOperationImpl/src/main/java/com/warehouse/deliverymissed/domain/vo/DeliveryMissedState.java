package com.warehouse.deliverymissed.domain.vo;

import java.time.Instant;

import com.warehouse.commonassets.identificator.ShipmentId;
import com.warehouse.deliverymissed.domain.enumeration.DeliveryInstruction;

public record DeliveryMissedState(DeliveryMissedDetailId deliveryMissedDetailId, ShipmentId shipmentId,
                                  DeliveryAttemptNumber deliveryAttemptNumber, DeliveryInstruction deliveryInstruction,
                                  IncidentReport incidentReport, Instant plannedDeliveryDate,
                                  Instant newProposedDate, Instant created) {
}
