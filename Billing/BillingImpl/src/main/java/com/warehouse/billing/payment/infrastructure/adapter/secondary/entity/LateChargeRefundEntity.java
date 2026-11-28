package com.warehouse.billing.payment.infrastructure.adapter.secondary.entity;

import com.warehouse.billing.payment.domain.enumeration.LateChargeRefundStatus;
import com.warehouse.commonassets.identificator.PaymentId;
import com.warehouse.commonassets.model.BelongsToOperator;
import com.warehouse.commonassets.model.Money;
import jakarta.persistence.AttributeOverride;
import jakarta.persistence.AttributeOverrides;
import jakarta.persistence.Column;
import jakarta.persistence.Embedded;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

import java.time.Instant;

@Entity(name = "billing.LateChargeRefundEntity")
@Table(name = "payment_late_refunds")
public class LateChargeRefundEntity extends BelongsToOperator {

    @Id
    @Column(name = "session_id")
    private String gatewayReference;

    @Column(name = "gateway_payment_intent", unique = true)
    private String gatewayPaymentIntent;

    @Embedded
    @AttributeOverride(name = "value", column = @Column(name = "payment_id", nullable = false))
    private PaymentId paymentId;

    @Embedded
    @AttributeOverrides({
            @AttributeOverride(name = "amount",
                    column = @Column(name = "amount", nullable = false, precision = 12, scale = 2)),
            @AttributeOverride(name = "currency", column = @Column(name = "currency", nullable = false, length = 3))
    })
    private Money amount;

    @Column(name = "refunded_at", nullable = false)
    private Instant refundedAt;

    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false, length = 20)
    private LateChargeRefundStatus status;

    @Column(name = "failure_reason", length = 100)
    private String failureReason;

    public LateChargeRefundEntity() {
    }

    public LateChargeRefundEntity(final String gatewayReference, final String gatewayPaymentIntent,
                                  final PaymentId paymentId, final Money amount, final Instant refundedAt,
                                  final LateChargeRefundStatus status, final String failureReason) {
        this.gatewayReference = gatewayReference;
        this.gatewayPaymentIntent = gatewayPaymentIntent;
        this.paymentId = paymentId;
        this.amount = amount;
        this.refundedAt = refundedAt;
        this.status = status;
        this.failureReason = failureReason;
    }

    public String getGatewayReference() {
        return gatewayReference;
    }

    public String getGatewayPaymentIntent() {
        return gatewayPaymentIntent;
    }

    public PaymentId getPaymentId() {
        return paymentId;
    }

    public Money getAmount() {
        return amount;
    }

    public Instant getRefundedAt() {
        return refundedAt;
    }

    public LateChargeRefundStatus getStatus() {
        return status;
    }

    public String getFailureReason() {
        return failureReason;
    }
}
