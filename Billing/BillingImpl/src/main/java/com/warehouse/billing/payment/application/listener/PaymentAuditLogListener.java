package com.warehouse.billing.payment.application.listener;

import com.warehouse.billing.payment.application.port.secondary.PaymentAuditLogServicePort;
import com.warehouse.billing.payment.domain.enumeration.PaymentAuditLogType;
import com.warehouse.billing.payment.domain.event.LateChargeRefundRejected;
import com.warehouse.billing.payment.domain.event.ManualPaymentChanged;
import com.warehouse.billing.payment.domain.event.ManualPaymentRecorded;
import com.warehouse.billing.payment.domain.event.PaymentPaid;
import com.warehouse.billing.payment.domain.event.PaymentRefundRejected;
import com.warehouse.billing.payment.domain.event.PaymentRefundRequested;
import com.warehouse.billing.payment.domain.event.PaymentRefunded;
import com.warehouse.billing.payment.domain.vo.PaymentAuditLog;
import com.warehouse.billing.payment.domain.vo.PaymentSnapshot;
import com.warehouse.commonassets.helper.FieldDifference;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.List;

@Component
@ConditionalOnProperty(
        name = "manager.events.outbox.enabled",
        havingValue = "true")
public class PaymentAuditLogListener {

    private final PaymentAuditLogServicePort paymentAuditLogServicePort;

    public PaymentAuditLogListener(final PaymentAuditLogServicePort paymentAuditLogServicePort) {
        this.paymentAuditLogServicePort = paymentAuditLogServicePort;
    }

    @EventListener
    public void handle(final PaymentPaid event) {
        record(event.getSnapshot(), PaymentAuditLogType.PAID, List.of());
    }

    @EventListener
    public void handle(final ManualPaymentRecorded event) {
        record(event.getSnapshot(), PaymentAuditLogType.MANUALLY_RECORDED, List.of());
    }

    @EventListener
    public void handle(final ManualPaymentChanged event) {
        record(event.getSnapshot(), PaymentAuditLogType.MANUALLY_CHANGED,
                List.of(new FieldDifference("paidAt", null, String.valueOf(event.getSnapshot().paidAt()))));
    }

    @EventListener
    public void handle(final PaymentRefundRequested event) {
        record(event.getSnapshot(), PaymentAuditLogType.REFUND_REQUESTED, List.of());
    }

    @EventListener
    public void handle(final PaymentRefunded event) {
        record(event.getSnapshot(), PaymentAuditLogType.REFUNDED, List.of());
    }

    @EventListener
    public void handle(final PaymentRefundRejected event) {
        record(event.getSnapshot(), PaymentAuditLogType.REFUND_REJECTED,
                List.of(new FieldDifference("failureReason", null, event.getFailureReason())));
    }

    @EventListener
    public void handle(final LateChargeRefundRejected event) {
        record(event.getSnapshot(), PaymentAuditLogType.LATE_CHARGE_REFUND_REJECTED,
                List.of(new FieldDifference("failureReason", null, event.getFailureReason())));
    }

    private void record(final PaymentSnapshot snapshot, final PaymentAuditLogType type,
                        final List<FieldDifference> details) {
        final List<FieldDifference> changes = new ArrayList<>(List.of(
                new FieldDifference("status", null, String.valueOf(snapshot.status())),
                new FieldDifference("channel", null, String.valueOf(snapshot.channel())),
                new FieldDifference("method", null, String.valueOf(snapshot.method())),
                new FieldDifference("priceQuoteId", null, snapshot.priceQuoteId() == null
                        ? null : String.valueOf(snapshot.priceQuoteId().value()))));
        changes.addAll(details);
        this.paymentAuditLogServicePort.record(new PaymentAuditLog(snapshot.paymentId(), type, changes));
    }
}
