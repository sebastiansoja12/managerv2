package com.warehouse.deliverymissed.domain.model;

import java.time.Instant;

import com.warehouse.commonassets.enumeration.SuggestedDeliveryAction;
import com.warehouse.commonassets.identificator.ShipmentId;
import com.warehouse.deliverymissed.domain.enumeration.DeliveryInstruction;
import com.warehouse.deliverymissed.domain.vo.DeliveryAttemptNumber;
import com.warehouse.deliverymissed.domain.vo.DeliveryMissedDetailId;
import com.warehouse.deliverymissed.domain.vo.DeliveryMissedInstruction;
import com.warehouse.deliverymissed.domain.vo.IncidentReport;

public class DeliveryMissed {

    private static final int MAX_DELIVERY_ATTEMPTS = 3;

    private final DeliveryMissedDetailId deliveryMissedDetailId;

    private final ShipmentId shipmentId;

    private final DeliveryAttemptNumber deliveryAttemptNumber;

    private final DeliveryInstruction deliveryInstruction;

    private final IncidentReport incidentReport;

    private final Instant plannedDeliveryDate;

    private final Instant newProposedDate;

    private final Instant created;

    private DeliveryMissed(final DeliveryMissedDetailId deliveryMissedDetailId,
                           final ShipmentId shipmentId,
                           final DeliveryAttemptNumber deliveryAttemptNumber,
                           final DeliveryInstruction deliveryInstruction,
                           final IncidentReport incidentReport,
                           final Instant plannedDeliveryDate,
                           final Instant newProposedDate,
                           final Instant created) {
        this.deliveryMissedDetailId = deliveryMissedDetailId;
        this.shipmentId = shipmentId;
        this.deliveryAttemptNumber = deliveryAttemptNumber;
        this.deliveryInstruction = deliveryInstruction;
        this.incidentReport = incidentReport;
        this.plannedDeliveryDate = plannedDeliveryDate;
        this.newProposedDate = newProposedDate;
        this.created = created;
    }

    static DeliveryMissed register(final DeliveryMissedDetailId deliveryMissedDetailId,
                                   final ShipmentId shipmentId,
                                   final DeliveryAttemptNumber previousAttempts,
                                   final DeliveryMissedInstruction instruction,
                                   final Instant registeredAt) {
        return new DeliveryMissed(deliveryMissedDetailId, shipmentId, previousAttempts.next(),
                instruction.deliveryInstruction(), new IncidentReport(instruction.instruction()), registeredAt,
                instruction.proposedDate(), registeredAt);
    }

    public SuggestedDeliveryAction suggestedAction() {
        if (deliveryInstruction == DeliveryInstruction.NEW_ADDRESS) {
            return SuggestedDeliveryAction.REDIRECT_TO_NEW_ADDRESS;
        }
        if (newProposedDate != null) {
            return SuggestedDeliveryAction.RESCHEDULE;
        }
        if (deliveryAttemptNumber.reached(MAX_DELIVERY_ATTEMPTS)) {
            return SuggestedDeliveryAction.RETURN_TO_SENDER;
        }
        if (deliveryInstruction == DeliveryInstruction.NO_CONFIRMATION) {
            return SuggestedDeliveryAction.CONTACT_RECIPIENT;
        }
        return SuggestedDeliveryAction.RETRY_NEXT_DAY;
    }

    public DeliveryMissedDetailId deliveryMissedDetailId() {
        return deliveryMissedDetailId;
    }

    public ShipmentId shipmentId() {
        return shipmentId;
    }

    public DeliveryAttemptNumber deliveryAttemptNumber() {
        return deliveryAttemptNumber;
    }

    public DeliveryInstruction deliveryInstruction() {
        return deliveryInstruction;
    }

    public IncidentReport incidentReport() {
        return incidentReport;
    }

    public Instant plannedDeliveryDate() {
        return plannedDeliveryDate;
    }

    public Instant newProposedDate() {
        return newProposedDate;
    }

    public Instant created() {
        return created;
    }
}
