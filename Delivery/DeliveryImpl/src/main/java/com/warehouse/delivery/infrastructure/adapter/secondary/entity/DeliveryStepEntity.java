package com.warehouse.delivery.infrastructure.adapter.secondary.entity;

import com.warehouse.commonassets.enumeration.delivery.DeliveryAttemptResult;
import com.warehouse.commonassets.enumeration.delivery.DeliveryStepStatus;
import com.warehouse.commonassets.identificator.DeliveryStepId;
import com.warehouse.commonassets.identificator.SignatureId;
import com.warehouse.commonassets.identificator.UserId;
import jakarta.persistence.AttributeOverride;
import jakarta.persistence.Column;
import jakarta.persistence.Embedded;
import jakarta.persistence.EmbeddedId;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Table;

import java.time.LocalDateTime;

@Entity(name = "delivery.DeliveryStepEntity")
@Table(name = "shipping_delivery_step")
public class DeliveryStepEntity {

    @EmbeddedId
    @AttributeOverride(name = "value", column = @Column(name = "id", nullable = false))
    private DeliveryStepId id;

    @Column(name = "step_number", nullable = false)
    private Integer stepNumber;

    @Column(name = "status", nullable = false)
    @Enumerated(EnumType.STRING)
    private DeliveryStepStatus status;

    @Column(name = "attempt_result")
    @Enumerated(EnumType.STRING)
    private DeliveryAttemptResult attemptResult;

    @Embedded
    private DeliveryLocationEmbeddable location;

    @Column(name = "occurred_at", nullable = false)
    private LocalDateTime occurredAt;

    @Embedded
    @AttributeOverride(name = "value", column = @Column(name = "user_id"))
    private UserId userId;

    @Embedded
    private DeliveryCarrierEmbeddable carrier;

    @Column(name = "comment", length = 1000)
    private String comment;

    @Embedded
    @AttributeOverride(name = "value", column = @Column(name = "signature_id"))
    private SignatureId signatureId;

    @Embedded
    private HandoverReceiptEmbeddable handoverReceipt;

    protected DeliveryStepEntity() {
    }

    public DeliveryStepEntity(final DeliveryStepId id,
                              final Integer stepNumber,
                              final DeliveryStepStatus status,
                              final DeliveryAttemptResult attemptResult,
                              final DeliveryLocationEmbeddable location,
                              final LocalDateTime occurredAt,
                              final UserId userId,
                              final DeliveryCarrierEmbeddable carrier,
                              final String comment,
                              final SignatureId signatureId,
                              final HandoverReceiptEmbeddable handoverReceipt) {
        this.id = id;
        this.stepNumber = stepNumber;
        this.status = status;
        this.attemptResult = attemptResult;
        this.location = location;
        this.occurredAt = occurredAt;
        this.userId = userId;
        this.carrier = carrier;
        this.comment = comment;
        this.signatureId = signatureId;
        this.handoverReceipt = handoverReceipt;
    }

    public DeliveryStepId getId() {
        return id;
    }

    public Integer getStepNumber() {
        return stepNumber;
    }

    public DeliveryStepStatus getStatus() {
        return status;
    }

    public DeliveryAttemptResult getAttemptResult() {
        return attemptResult;
    }

    public DeliveryLocationEmbeddable getLocation() {
        return location;
    }

    public LocalDateTime getOccurredAt() {
        return occurredAt;
    }

    public UserId getUserId() {
        return userId;
    }

    public DeliveryCarrierEmbeddable getCarrier() {
        return carrier;
    }

    public String getComment() {
        return comment;
    }

    public SignatureId getSignatureId() {
        return signatureId;
    }

    public HandoverReceiptEmbeddable getHandoverReceipt() {
        return handoverReceipt;
    }
}
