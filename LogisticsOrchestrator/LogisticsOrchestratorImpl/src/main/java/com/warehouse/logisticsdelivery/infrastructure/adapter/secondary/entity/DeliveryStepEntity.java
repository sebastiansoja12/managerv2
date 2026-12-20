package com.warehouse.logisticsdelivery.infrastructure.adapter.secondary.entity;

import com.warehouse.commonassets.enumeration.DeliveryStatus;
import com.warehouse.commonassets.enumeration.HandoverPlace;
import com.warehouse.commonassets.identificator.*;
import com.warehouse.logisticsdelivery.domain.enumeration.DeliveryCommentCode;
import com.warehouse.logisticsdelivery.domain.enumeration.DeliveryStepOutcome;
import jakarta.persistence.*;

import java.time.LocalDateTime;

@Entity(name = "delivery.DeliveryStepEntity")
@Table(name = "delivery_step")
public class DeliveryStepEntity {

    @EmbeddedId
    @AttributeOverride(name = "value", column = @Column(name = "id", nullable = false))
    private DeliveryStepId id;

    @Embedded
    @AttributeOverride(name = "id", column = @Column(name = "delivery_id", nullable = false,
            insertable = false, updatable = false))
    private DeliveryId deliveryId;

    @Column(name = "step_number", nullable = false)
    private Integer stepNumber;

    @Column(name = "attempted_at", nullable = false)
    private LocalDateTime attemptedAt;

    @Column(name = "outcome", nullable = false)
    @Enumerated(EnumType.STRING)
    private DeliveryStepOutcome outcome;

    @Column(name = "delivery_status")
    @Enumerated(EnumType.STRING)
    private DeliveryStatus deliveryStatus;

    @Embedded
    @AttributeOverride(name = "value", column = @Column(name = "signature_id"))
    private SignatureId signatureId;

    @Embedded
    @AttributeOverride(name = "value", column = @Column(name = "user_id"))
    private UserId userId;

    @Embedded
    @AttributeOverride(name = "value", column = @Column(name = "supplier_id"))
    private SupplierId supplierId;

    @Embedded
    @AttributeOverride(name = "value", column = @Column(name = "department_id"))
    private DepartmentId departmentId;

    @Embedded
    @AttributeOverride(name = "value", column = @Column(name = "vehicle_id"))
    private VehicleId vehicleId;

    @Column(name = "comment", length = 1000)
    private String comment;

    @Column(name = "comment_code")
    @Enumerated(EnumType.STRING)
    private DeliveryCommentCode commentCode;

    @Column(name = "failure_reason", length = 1000)
    private String failureReason;

    @Column(name = "token")
    private String token;

    @Column(name = "handover_place")
    @Enumerated(EnumType.STRING)
    private HandoverPlace handoverPlace;

    @Column(name = "handover_received_by")
    private String handoverReceivedBy;

    @Column(name = "handover_note", length = 200)
    private String handoverNote;

    protected DeliveryStepEntity() {
    }

    private DeliveryStepEntity(final DeliveryStepId id,
                               final DeliveryId deliveryId,
                               final Integer stepNumber,
                               final LocalDateTime attemptedAt,
                               final DeliveryStepOutcome outcome,
                               final DeliveryStatus deliveryStatus,
                               final SignatureId signatureId,
                               final UserId userId,
                               final SupplierId supplierId,
                               final DepartmentId departmentId,
                               final VehicleId vehicleId,
                               final String comment,
                               final DeliveryCommentCode commentCode,
                               final String failureReason,
                               final String token,
                               final HandoverPlace handoverPlace,
                               final String handoverReceivedBy,
                               final String handoverNote) {
        this.id = id == null ? DeliveryStepId.generate() : id;
        this.deliveryId = deliveryId;
        this.stepNumber = stepNumber;
        this.attemptedAt = attemptedAt;
        this.outcome = outcome;
        this.deliveryStatus = deliveryStatus;
        this.signatureId = signatureId;
        this.userId = userId;
        this.supplierId = supplierId;
        this.departmentId = departmentId;
        this.vehicleId = vehicleId;
        this.comment = comment;
        this.commentCode = commentCode;
        this.failureReason = failureReason;
        this.token = token;
        this.handoverPlace = handoverPlace;
        this.handoverReceivedBy = handoverReceivedBy;
        this.handoverNote = handoverNote;
    }

    public DeliveryStepId getId() { return id; }
    public DeliveryId getDeliveryId() { return deliveryId; }
    public Integer getStepNumber() { return stepNumber; }
    public LocalDateTime getAttemptedAt() { return attemptedAt; }
    public DeliveryStepOutcome getOutcome() { return outcome; }
    public DeliveryStatus getDeliveryStatus() { return deliveryStatus; }
    public SignatureId getSignatureId() { return signatureId; }
    public UserId getUserId() { return userId; }
    public SupplierId getSupplierId() { return supplierId; }
    public DepartmentId getDepartmentId() { return departmentId; }
    public VehicleId getVehicleId() { return vehicleId; }
    public String getComment() { return comment; }
    public DeliveryCommentCode getCommentCode() { return commentCode; }
    public String getFailureReason() { return failureReason; }
    public String getToken() { return token; }
    public HandoverPlace getHandoverPlace() { return handoverPlace; }

    public String getHandoverReceivedBy() { return handoverReceivedBy; }

    public String getHandoverNote() { return handoverNote; }

    public static DeliveryStepEntityBuilder builder() {
        return new DeliveryStepEntityBuilder();
    }

    public DeliveryStepEntityBuilder toBuilder() {
        return new DeliveryStepEntityBuilder()
                .id(this.id)
                .deliveryId(this.deliveryId)
                .stepNumber(this.stepNumber)
                .attemptedAt(this.attemptedAt)
                .outcome(this.outcome)
                .deliveryStatus(this.deliveryStatus)
                .signatureId(this.signatureId)
                .userId(this.userId)
                .supplierId(this.supplierId)
                .departmentId(this.departmentId)
                .vehicleId(this.vehicleId)
                .comment(this.comment)
                .commentCode(this.commentCode)
                .failureReason(this.failureReason)
                .token(this.token)
                .handoverPlace(this.handoverPlace)
                .handoverReceivedBy(this.handoverReceivedBy)
                .handoverNote(this.handoverNote);
    }

    public static class DeliveryStepEntityBuilder {

        private DeliveryStepId id;
        private DeliveryId deliveryId;
        private Integer stepNumber;
        private LocalDateTime attemptedAt;
        private DeliveryStepOutcome outcome;
        private DeliveryStatus deliveryStatus;
        private SignatureId signatureId;
        private UserId userId;
        private SupplierId supplierId;
        private DepartmentId departmentId;
        private VehicleId vehicleId;
        private String comment;
        private DeliveryCommentCode commentCode;
        private String failureReason;
        private String token;
        private HandoverPlace handoverPlace;
        private String handoverReceivedBy;
        private String handoverNote;

        DeliveryStepEntityBuilder() {
        }

        public DeliveryStepEntityBuilder id(final DeliveryStepId id) {
            this.id = id;
            return this;
        }

        public DeliveryStepEntityBuilder deliveryId(final DeliveryId deliveryId) {
            this.deliveryId = deliveryId;
            return this;
        }

        public DeliveryStepEntityBuilder stepNumber(final Integer stepNumber) {
            this.stepNumber = stepNumber;
            return this;
        }

        public DeliveryStepEntityBuilder attemptedAt(final LocalDateTime attemptedAt) {
            this.attemptedAt = attemptedAt;
            return this;
        }

        public DeliveryStepEntityBuilder outcome(final DeliveryStepOutcome outcome) {
            this.outcome = outcome;
            return this;
        }

        public DeliveryStepEntityBuilder deliveryStatus(final DeliveryStatus deliveryStatus) {
            this.deliveryStatus = deliveryStatus;
            return this;
        }

        public DeliveryStepEntityBuilder signatureId(final SignatureId signatureId) {
            this.signatureId = signatureId;
            return this;
        }

        public DeliveryStepEntityBuilder userId(final UserId userId) {
            this.userId = userId;
            return this;
        }

        public DeliveryStepEntityBuilder supplierId(final SupplierId supplierId) {
            this.supplierId = supplierId;
            return this;
        }

        public DeliveryStepEntityBuilder departmentId(final DepartmentId departmentId) {
            this.departmentId = departmentId;
            return this;
        }

        public DeliveryStepEntityBuilder vehicleId(final VehicleId vehicleId) {
            this.vehicleId = vehicleId;
            return this;
        }

        public DeliveryStepEntityBuilder comment(final String comment) {
            this.comment = comment;
            return this;
        }

        public DeliveryStepEntityBuilder commentCode(final DeliveryCommentCode commentCode) {
            this.commentCode = commentCode;
            return this;
        }

        public DeliveryStepEntityBuilder failureReason(final String failureReason) {
            this.failureReason = failureReason;
            return this;
        }

        public DeliveryStepEntityBuilder token(final String token) {
            this.token = token;
            return this;
        }

        public DeliveryStepEntityBuilder handoverPlace(final HandoverPlace handoverPlace) {
            this.handoverPlace = handoverPlace;
            return this;
        }

        public DeliveryStepEntityBuilder handoverReceivedBy(final String handoverReceivedBy) {
            this.handoverReceivedBy = handoverReceivedBy;
            return this;
        }

        public DeliveryStepEntityBuilder handoverNote(final String handoverNote) {
            this.handoverNote = handoverNote;
            return this;
        }

        public DeliveryStepEntity build() {
            return new DeliveryStepEntity(id, deliveryId, stepNumber, attemptedAt, outcome, deliveryStatus, signatureId, userId, supplierId, departmentId, vehicleId, comment, commentCode, failureReason, token, handoverPlace, handoverReceivedBy, handoverNote);
        }
    }
}
