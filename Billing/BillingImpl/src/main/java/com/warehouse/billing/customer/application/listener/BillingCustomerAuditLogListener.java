package com.warehouse.billing.customer.application.listener;

import com.warehouse.billing.customer.application.port.secondary.BillingCustomerAuditLogServicePort;
import com.warehouse.billing.customer.domain.enumeration.BillingCustomerAuditLogType;
import com.warehouse.billing.customer.domain.enumeration.BillingCustomerStatus;
import com.warehouse.billing.customer.domain.event.BillingCustomerApiKeyRegenerated;
import com.warehouse.billing.customer.domain.event.BillingCustomerBlocked;
import com.warehouse.billing.customer.domain.event.BillingCustomerChanged;
import com.warehouse.billing.customer.domain.event.BillingCustomerCreated;
import com.warehouse.billing.customer.domain.event.BillingCustomerUnblocked;
import com.warehouse.billing.customer.domain.vo.BillingCustomerAuditLog;
import com.warehouse.billing.customer.domain.vo.BillingCustomerSnapshot;
import com.warehouse.commonassets.helper.FieldDifference;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
@ConditionalOnProperty(
        name = "manager.events.outbox.enabled",
        havingValue = "true")
public class BillingCustomerAuditLogListener {

    private final BillingCustomerAuditLogServicePort billingCustomerAuditLogServicePort;

    public BillingCustomerAuditLogListener(
            final BillingCustomerAuditLogServicePort billingCustomerAuditLogServicePort) {
        this.billingCustomerAuditLogServicePort = billingCustomerAuditLogServicePort;
    }

    @EventListener
    public void handle(final BillingCustomerChanged event) {
        final BillingCustomerSnapshot snapshot = event.getSnapshot();
        final BillingCustomerAuditLog auditLog = switch (event) {
            case final BillingCustomerCreated ignored -> new BillingCustomerAuditLog(snapshot.billingCustomerId(),
                    BillingCustomerAuditLogType.CREATED, List.of(
                    new FieldDifference("status", null, snapshot.status().name()),
                    new FieldDifference("userId", null, String.valueOf(snapshot.userId().value()))));
            case final BillingCustomerBlocked ignored -> new BillingCustomerAuditLog(snapshot.billingCustomerId(),
                    BillingCustomerAuditLogType.BLOCKED, List.of(new FieldDifference("status",
                    BillingCustomerStatus.ACTIVE.name(), snapshot.status().name())));
            case final BillingCustomerUnblocked ignored -> new BillingCustomerAuditLog(snapshot.billingCustomerId(),
                    BillingCustomerAuditLogType.UNBLOCKED, List.of(new FieldDifference("status",
                    BillingCustomerStatus.BLOCKED.name(), snapshot.status().name())));
            case final BillingCustomerApiKeyRegenerated ignored -> new BillingCustomerAuditLog(
                    snapshot.billingCustomerId(), BillingCustomerAuditLogType.API_KEY_REGENERATED,
                    List.of(new FieldDifference("userId", null, String.valueOf(snapshot.userId().value()))));
            default -> throw new IllegalArgumentException("Unsupported business customer event " + event.getClass());
        };
        this.billingCustomerAuditLogServicePort.record(auditLog);
    }
}
