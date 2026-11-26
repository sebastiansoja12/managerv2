package com.warehouse.billing.invoice.application.listener;

import com.warehouse.billing.invoice.application.port.secondary.InvoiceAuditLogServicePort;
import com.warehouse.billing.invoice.domain.enumeration.InvoiceAuditLogType;
import com.warehouse.billing.invoice.domain.enumeration.InvoiceType;
import com.warehouse.billing.invoice.domain.event.InvoiceIssued;
import com.warehouse.billing.invoice.domain.vo.InvoiceAuditLog;
import com.warehouse.billing.invoice.domain.vo.InvoiceSnapshot;
import com.warehouse.commonassets.helper.FieldDifference;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Component;

import java.util.Optional;
import java.util.stream.Stream;

@Component
@ConditionalOnProperty(
        name = "manager.events.outbox.enabled",
        havingValue = "true")
public class InvoiceAuditLogListener {

    private final InvoiceAuditLogServicePort invoiceAuditLogServicePort;

    public InvoiceAuditLogListener(final InvoiceAuditLogServicePort invoiceAuditLogServicePort) {
        this.invoiceAuditLogServicePort = invoiceAuditLogServicePort;
    }

    @EventListener
    public void handle(final InvoiceIssued event) {
        final InvoiceSnapshot snapshot = event.getSnapshot();
        final InvoiceAuditLogType type = InvoiceType.CORRECTION.equals(snapshot.type())
                ? InvoiceAuditLogType.CORRECTION_ISSUED
                : InvoiceAuditLogType.ISSUED;
        this.invoiceAuditLogServicePort.record(new InvoiceAuditLog(snapshot.invoiceId(), type, Stream.of(
                        Optional.of(new FieldDifference("number", null, snapshot.number())),
                        Optional.of(new FieldDifference("type", null, snapshot.type().name())),
                        Optional.ofNullable(snapshot.correctedInvoiceId()).map(correctedInvoiceId ->
                                new FieldDifference("correctedInvoiceId", null,
                                        String.valueOf(correctedInvoiceId.value()))),
                        Optional.ofNullable(snapshot.paymentId()).map(paymentId ->
                                new FieldDifference("paymentId", null, String.valueOf(paymentId.value()))))
                .flatMap(Optional::stream)
                .toList()));
    }
}
