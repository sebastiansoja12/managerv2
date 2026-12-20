package com.warehouse.deliverymissed.infrastructure.adapter.secondary.entity;

import com.warehouse.commonassets.identificator.ShipmentId;
import com.warehouse.commonassets.model.BelongsToOperator;
import com.warehouse.deliverymissed.infrastructure.adapter.secondary.entity.id.DeliveryMissedDetailId;
import jakarta.persistence.*;

import java.math.BigDecimal;
import java.time.Instant;

@Entity
@Table(name = "delivery_missed_details", uniqueConstraints = @UniqueConstraint(
        name = "uk_delivery_missed_details_shipment_attempt",
        columnNames = {"shipment_id", "delivery_attempt_number"}))
public class DeliveryMissedDetailsEntity extends BelongsToOperator {

    @Column(name = "delivery_missed_detail_id")
    @AttributeOverride(name = "value", column = @Column(name = "delivery_missed_detail_id"))
	@EmbeddedId
	private DeliveryMissedDetailId deliveryMissedDetailId;

	@Column(name = "planned_delivery_date", nullable = false)
	private Instant plannedDeliveryDate;

	@Column(name = "delivery_date")
	private Instant deliveryDate;

	@Column(name = "created", nullable = false, updatable = false)
	private Instant created;

	@Column(name = "new_proposed_date")
	private Instant newProposedDate;

	@Column(name = "address_changed", nullable = false)
	private Boolean addressChanged;

	@Column(name = "delivery_attempt_number", nullable = false)
	private Integer deliveryAttemptNumber;

	@Column(name = "penalty_fee")
	private BigDecimal penaltyFee;

	@Column(name = "suggested_action", length = 500)
	private String suggestedAction;

	@Column(name = "incident_report", length = 2000)
	private String incidentReport;

    @Column(name = "shipment_id")
	@Embedded
    @AttributeOverride(name = "value", column = @Column(name = "shipment_id"))
    private ShipmentId shipmentId;

    protected DeliveryMissedDetailsEntity() {
    }

    private DeliveryMissedDetailsEntity(final DeliveryMissedDetailsEntityBuilder builder) {
        this.deliveryMissedDetailId = builder.deliveryMissedDetailId;
        this.plannedDeliveryDate = builder.plannedDeliveryDate;
        this.deliveryDate = builder.deliveryDate;
        this.created = builder.created;
        this.newProposedDate = builder.newProposedDate;
        this.addressChanged = builder.addressChanged;
        this.deliveryAttemptNumber = builder.deliveryAttemptNumber;
        this.penaltyFee = builder.penaltyFee;
        this.suggestedAction = builder.suggestedAction;
        this.incidentReport = builder.incidentReport;
        this.shipmentId = builder.shipmentId;
    }

    public static DeliveryMissedDetailsEntityBuilder builder() {
        return new DeliveryMissedDetailsEntityBuilder();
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

    public Integer getDeliveryAttemptNumber() {
        return deliveryAttemptNumber;
    }

    public BigDecimal getPenaltyFee() {
        return penaltyFee;
    }

    public String getSuggestedAction() {
        return suggestedAction;
    }

    public String getIncidentReport() {
        return incidentReport;
    }

    public ShipmentId getShipmentId() {
        return shipmentId;
    }

    public static class DeliveryMissedDetailsEntityBuilder {

        private DeliveryMissedDetailId deliveryMissedDetailId;

        private Instant plannedDeliveryDate;

        private Instant deliveryDate;

        private Instant created;

        private Instant newProposedDate;

        private Boolean addressChanged;

        private Integer deliveryAttemptNumber;

        private BigDecimal penaltyFee;

        private String suggestedAction;

        private String incidentReport;

        private ShipmentId shipmentId;

        DeliveryMissedDetailsEntityBuilder() {
        }

        public DeliveryMissedDetailsEntityBuilder deliveryMissedDetailId(final DeliveryMissedDetailId deliveryMissedDetailId) {
            this.deliveryMissedDetailId = deliveryMissedDetailId;
            return this;
        }

        public DeliveryMissedDetailsEntityBuilder plannedDeliveryDate(final Instant plannedDeliveryDate) {
            this.plannedDeliveryDate = plannedDeliveryDate;
            return this;
        }

        public DeliveryMissedDetailsEntityBuilder deliveryDate(final Instant deliveryDate) {
            this.deliveryDate = deliveryDate;
            return this;
        }

        public DeliveryMissedDetailsEntityBuilder created(final Instant created) {
            this.created = created;
            return this;
        }

        public DeliveryMissedDetailsEntityBuilder newProposedDate(final Instant newProposedDate) {
            this.newProposedDate = newProposedDate;
            return this;
        }

        public DeliveryMissedDetailsEntityBuilder addressChanged(final Boolean addressChanged) {
            this.addressChanged = addressChanged;
            return this;
        }

        public DeliveryMissedDetailsEntityBuilder deliveryAttemptNumber(final Integer deliveryAttemptNumber) {
            this.deliveryAttemptNumber = deliveryAttemptNumber;
            return this;
        }

        public DeliveryMissedDetailsEntityBuilder penaltyFee(final BigDecimal penaltyFee) {
            this.penaltyFee = penaltyFee;
            return this;
        }

        public DeliveryMissedDetailsEntityBuilder suggestedAction(final String suggestedAction) {
            this.suggestedAction = suggestedAction;
            return this;
        }

        public DeliveryMissedDetailsEntityBuilder incidentReport(final String incidentReport) {
            this.incidentReport = incidentReport;
            return this;
        }

        public DeliveryMissedDetailsEntityBuilder shipmentId(final ShipmentId shipmentId) {
            this.shipmentId = shipmentId;
            return this;
        }

        public DeliveryMissedDetailsEntity build() {
            return new DeliveryMissedDetailsEntity(this);
        }
    }
}
