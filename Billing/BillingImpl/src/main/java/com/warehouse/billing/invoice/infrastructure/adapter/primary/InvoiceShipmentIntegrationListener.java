package com.warehouse.billing.invoice.infrastructure.adapter.primary;

import com.warehouse.billing.invoice.application.port.primary.InvoicePort;
import com.warehouse.billing.invoice.infrastructure.adapter.primary.mapper.InvoiceIntegrationEventMapper;
import com.warehouse.eventoutbox.integration.annotation.IntegrationEventListener;
import com.warehouse.shipment.api.event.ShipmentCanceledIntegrationEvent;
import com.warehouse.shipment.api.event.ShipmentCreatedIntegrationEvent;
import org.springframework.stereotype.Component;

@Component
public class InvoiceShipmentIntegrationListener {

    private final InvoicePort invoicePort;

    private final InvoiceIntegrationEventMapper invoiceIntegrationEventMapper;

    public InvoiceShipmentIntegrationListener(final InvoicePort invoicePort,
                                              final InvoiceIntegrationEventMapper invoiceIntegrationEventMapper) {
        this.invoicePort = invoicePort;
        this.invoiceIntegrationEventMapper = invoiceIntegrationEventMapper;
    }

    @IntegrationEventListener(group = "manager-billing-invoice-shipment")
    public void handle(final ShipmentCreatedIntegrationEvent event) {
        this.invoiceIntegrationEventMapper.toCommand(event).ifPresent(this.invoicePort::issue);
    }

    @IntegrationEventListener(group = "manager-billing-invoice-shipment")
    public void handle(final ShipmentCanceledIntegrationEvent event) {
        this.invoiceIntegrationEventMapper.toCommand(event).ifPresent(this.invoicePort::cancelUnpaid);
    }
}
