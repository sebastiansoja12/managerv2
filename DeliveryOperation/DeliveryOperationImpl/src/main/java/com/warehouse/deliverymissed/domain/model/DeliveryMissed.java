package com.warehouse.deliverymissed.domain.model;

import com.warehouse.commonassets.enumeration.SuggestedDeliveryAction;
import com.warehouse.commonassets.identificator.ShipmentId;
import com.warehouse.commonassets.identificator.TrackingNumber;
import com.warehouse.deliverymissed.domain.enumeration.DeliveryInstruction;
import com.warehouse.deliverymissed.domain.vo.DeliveryAttemptNumber;
import com.warehouse.deliverymissed.domain.vo.DeliveryMissedDetailId;
import com.warehouse.deliverymissed.domain.vo.DeliveryMissedInstruction;
import com.warehouse.deliverymissed.domain.vo.IncidentReport;

import java.time.Instant;

public class DeliveryMissed {

    private final DeliveryMissedDetailId deliveryMissedDetailId;

    private final ShipmentId shipmentId;

    private final TrackingNumber trackingNumber;

    private final DeliveryAttemptNumber deliveryAttemptNumber;

    private final DeliveryInstruction deliveryInstruction;

    private final IncidentReport incidentReport;

    private final Instant plannedDeliveryDate;

    private final Instant newProposedDate;

    private final Instant created;

    private final int maxDeliveryAttempts;

    private DeliveryMissed(final DeliveryMissedDetailId deliveryMissedDetailId,
                           final ShipmentId shipmentId,
                           final TrackingNumber trackingNumber,
                           final DeliveryAttemptNumber deliveryAttemptNumber,
                           final DeliveryInstruction deliveryInstruction,
                           final IncidentReport incidentReport,
                           final Instant plannedDeliveryDate,
                           final Instant newProposedDate,
                           final Instant created,
                           final int maxDeliveryAttempts) {
        this.deliveryMissedDetailId = deliveryMissedDetailId;
        this.shipmentId = shipmentId;
        this.trackingNumber = trackingNumber;
        this.deliveryAttemptNumber = deliveryAttemptNumber;
        this.deliveryInstruction = deliveryInstruction;
        this.incidentReport = incidentReport;
        this.plannedDeliveryDate = plannedDeliveryDate;
        this.newProposedDate = newProposedDate;
        this.created = created;
        this.maxDeliveryAttempts = maxDeliveryAttempts;
    }

    static DeliveryMissed register(final DeliveryMissedDetailId deliveryMissedDetailId,
                                   final ShipmentId shipmentId,
                                   final TrackingNumber trackingNumber,
                                   final DeliveryAttemptNumber previousAttempts,
                                   final DeliveryMissedInstruction instruction,
                                   final Instant registeredAt,
                                   final int maxDeliveryAttempts) {
        return new DeliveryMissed(deliveryMissedDetailId, shipmentId, trackingNumber, previousAttempts.next(),
                instruction.deliveryInstruction(), new IncidentReport(instruction.instruction()), registeredAt,
                instruction.proposedDate(), registeredAt, maxDeliveryAttempts);
    }

    public SuggestedDeliveryAction suggestedAction() {
        if (deliveryAttemptNumber.reached(maxDeliveryAttempts)) {
            return SuggestedDeliveryAction.RETURN_TO_SENDER;
        }
        if (deliveryInstruction == DeliveryInstruction.NEW_ADDRESS) {
            return SuggestedDeliveryAction.REDIRECT_TO_NEW_ADDRESS;
        }
        if (newProposedDate != null) {
            return SuggestedDeliveryAction.RESCHEDULE;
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

    public TrackingNumber trackingNumber() {
        return trackingNumber;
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

    public int maxDeliveryAttempts() {
        return maxDeliveryAttempts;
    }
}
