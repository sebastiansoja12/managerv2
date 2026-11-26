package com.warehouse.billing.pricing.application.listener;

import com.warehouse.billing.pricing.application.port.secondary.PriceListAuditLogServicePort;
import com.warehouse.billing.pricing.domain.enumeration.PriceListAuditLogType;
import com.warehouse.billing.pricing.domain.event.PriceListReplaced;
import com.warehouse.billing.pricing.domain.vo.PriceListAuditLog;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
@ConditionalOnProperty(
        name = "manager.events.outbox.enabled",
        havingValue = "true")
public class PriceListAuditLogListener {

    private final PriceListAuditLogServicePort priceListAuditLogServicePort;

    public PriceListAuditLogListener(final PriceListAuditLogServicePort priceListAuditLogServicePort) {
        this.priceListAuditLogServicePort = priceListAuditLogServicePort;
    }

    @EventListener
    public void handle(final PriceListReplaced event) {
        this.priceListAuditLogServicePort.record(new PriceListAuditLog(event.getSnapshot().priceListId(),
                PriceListAuditLogType.REPLACED, List.of()));
    }
}
