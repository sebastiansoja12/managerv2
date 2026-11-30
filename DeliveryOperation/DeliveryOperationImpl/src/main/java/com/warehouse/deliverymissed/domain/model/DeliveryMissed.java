package com.warehouse.deliverymissed.domain.model;

import java.time.Instant;

import com.warehouse.commonassets.identificator.ShipmentId;
import com.warehouse.deliverymissed.domain.vo.DeliveryAttemptNumber;
import com.warehouse.deliverymissed.domain.vo.IncidentReport;
import com.warehouse.deliverymissed.domain.vo.PenaltyFee;
import com.warehouse.deliverymissed.domain.vo.SuggestedAction;
import com.warehouse.deliverymissed.infrastructure.adapter.secondary.entity.id.DeliveryMissedDetailId;

public class DeliveryMissed {
    private DeliveryMissedDetailId deliveryMissedDetailId;
    private Instant plannedDeliveryDate;
    private Instant deliveryDate;
    private Instant created;
    private Instant newProposedDate;
    private Boolean addressChanged;
    private DeliveryAttemptNumber deliveryAttemptNumber;
    private PenaltyFee penaltyFee;
    private SuggestedAction suggestedAction;
    private IncidentReport incidentReport;
    private ShipmentId shipmentId;

	public DeliveryMissed(final DeliveryMissedDetailId deliveryMissedDetailId, final Instant plannedDeliveryDate,
			final Instant deliveryDate, final Instant created, final Instant newProposedDate,
			final Boolean addressChanged, final DeliveryAttemptNumber deliveryAttemptNumber,
			final PenaltyFee penaltyFee, final SuggestedAction suggestedAction, final IncidentReport incidentReport,
			final ShipmentId shipmentId) {
        this.deliveryMissedDetailId = deliveryMissedDetailId;
        this.plannedDeliveryDate = plannedDeliveryDate;
        this.deliveryDate = deliveryDate;
        this.created = created;
        this.newProposedDate = newProposedDate;
        this.addressChanged = addressChanged;
        this.deliveryAttemptNumber = deliveryAttemptNumber;
        this.penaltyFee = penaltyFee;
        this.suggestedAction = suggestedAction;
        this.incidentReport = incidentReport;
        this.shipmentId = shipmentId;
    }

    public DeliveryMissedDetailId getDeliveryMissedDetailId() {
        return deliveryMissedDetailId;
    }

    public Instant getPlannedDeliveryDate() {
        return plannedDeliveryDate;
    }

    public Instant getDeliveryDate() {
        return deliveryDate;
    }

    public Instant getCreated() {
        return created;
    }

    public Instant getNewProposedDate() {
        return newProposedDate;
    }

    public Boolean getAddressChanged() {
        return addressChanged;
    }

    public DeliveryAttemptNumber getDeliveryAttemptNumber() {
        return deliveryAttemptNumber;
    }

    public PenaltyFee getPenaltyFee() {
        return penaltyFee;
    }

    public SuggestedAction getSuggestedAction() {
        return suggestedAction;
    }

    public IncidentReport getIncidentReport() {
        return incidentReport;
    }

    public ShipmentId getShipmentId() {
        return shipmentId;
    }

    public static DeliveryMissedBuilder builder() {
        return new DeliveryMissedBuilder();
    }

    public static class DeliveryMissedBuilder {

        private DeliveryMissedDetailId deliveryMissedDetailId;
        private Instant plannedDeliveryDate;
        private Instant deliveryDate;
        private Instant created;
        private Instant newProposedDate;
        private Boolean addressChanged;
        private DeliveryAttemptNumber deliveryAttemptNumber;
        private PenaltyFee penaltyFee;
        private SuggestedAction suggestedAction;
        private IncidentReport incidentReport;
        private ShipmentId shipmentId;

        DeliveryMissedBuilder() {
        }

        public DeliveryMissedBuilder deliveryMissedDetailId(final DeliveryMissedDetailId deliveryMissedDetailId) {
            this.deliveryMissedDetailId = deliveryMissedDetailId;
            return this;
        }

        public DeliveryMissedBuilder plannedDeliveryDate(final Instant plannedDeliveryDate) {
            this.plannedDeliveryDate = plannedDeliveryDate;
            return this;
        }

        public DeliveryMissedBuilder deliveryDate(final Instant deliveryDate) {
            this.deliveryDate = deliveryDate;
            return this;
        }

        public DeliveryMissedBuilder created(final Instant created) {
            this.created = created;
            return this;
        }

        public DeliveryMissedBuilder newProposedDate(final Instant newProposedDate) {
            this.newProposedDate = newProposedDate;
            return this;
        }

        public DeliveryMissedBuilder addressChanged(final Boolean addressChanged) {
            this.addressChanged = addressChanged;
            return this;
        }

        public DeliveryMissedBuilder deliveryAttemptNumber(final DeliveryAttemptNumber deliveryAttemptNumber) {
            this.deliveryAttemptNumber = deliveryAttemptNumber;
            return this;
        }

        public DeliveryMissedBuilder penaltyFee(final PenaltyFee penaltyFee) {
            this.penaltyFee = penaltyFee;
            return this;
        }

        public DeliveryMissedBuilder suggestedAction(final SuggestedAction suggestedAction) {
            this.suggestedAction = suggestedAction;
            return this;
        }

        public DeliveryMissedBuilder incidentReport(final IncidentReport incidentReport) {
            this.incidentReport = incidentReport;
            return this;
        }

        public DeliveryMissedBuilder shipmentId(final ShipmentId shipmentId) {
            this.shipmentId = shipmentId;
            return this;
        }

        public DeliveryMissed build() {
            return new DeliveryMissed(deliveryMissedDetailId, plannedDeliveryDate, deliveryDate, created, newProposedDate, addressChanged, deliveryAttemptNumber, penaltyFee, suggestedAction, incidentReport, shipmentId);
        }
    }
}
