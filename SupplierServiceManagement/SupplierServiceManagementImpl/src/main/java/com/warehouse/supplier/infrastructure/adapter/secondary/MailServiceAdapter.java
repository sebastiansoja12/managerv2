package com.warehouse.supplier.infrastructure.adapter.secondary;

import com.warehouse.eventoutbox.application.port.secondary.IntegrationEventPublisher;
import com.warehouse.mail.api.event.SupplierDriverLicenseInvalidatedIntegrationEvent;
import com.warehouse.supplier.domain.model.Supplier;
import com.warehouse.supplier.infrastructure.adapter.secondary.mapper.OutputRequestMapper;
import com.warehouse.supplier.application.port.secondary.MailServicePort;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.apache.commons.lang3.StringUtils;

import java.time.Instant;

public class MailServiceAdapter implements MailServicePort {

    private static final Logger log = LoggerFactory.getLogger(MailServiceAdapter.class);

    private final IntegrationEventPublisher integrationEventPublisher;

    public MailServiceAdapter(final IntegrationEventPublisher integrationEventPublisher) {
        this.integrationEventPublisher = integrationEventPublisher;
    }

    @Override
    public void notifyDriverLicenseInvalidated(final Supplier supplier) {
        if (StringUtils.isBlank(supplier.getEmail())) {
            log.warn("Supplier {} has no email, skipping driver license notification", supplier.supplierCode().value());
            return;
        }
        final SupplierDriverLicenseInvalidatedIntegrationEvent event =
                OutputRequestMapper.map(supplier, Instant.now());
        this.integrationEventPublisher.publish(event);
    }
}
