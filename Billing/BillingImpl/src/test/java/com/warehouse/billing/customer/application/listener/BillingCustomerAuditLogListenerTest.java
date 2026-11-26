package com.warehouse.billing.customer.application.listener;

import com.warehouse.auditlog.api.dto.AuditLogChangeDto;
import com.warehouse.auditlog.api.dto.AuditLogResourceIdDto;
import com.warehouse.auditlog.api.dto.AuditLogResourceTypeDto;
import com.warehouse.auditlog.api.event.AuditLogEntryIntegrationEvent;
import com.warehouse.auditlog.api.event.snapshot.AuditLogEntryData;
import com.warehouse.billing.customer.domain.event.BillingCustomerApiKeyRegenerated;
import com.warehouse.billing.customer.domain.event.BillingCustomerBlocked;
import com.warehouse.billing.customer.domain.event.BillingCustomerCreated;
import com.warehouse.billing.customer.domain.event.BillingCustomerUnblocked;
import com.warehouse.billing.customer.domain.model.BillingCustomer;
import com.warehouse.billing.customer.domain.service.BillingCustomerFactory;
import com.warehouse.billing.customer.domain.vo.BillingCustomerAccount;
import com.warehouse.billing.customer.domain.vo.BillingCustomerAddress;
import com.warehouse.billing.customer.domain.vo.BillingCustomerDetails;
import com.warehouse.billing.customer.infrastructure.adapter.secondary.BillingCustomerAuditLogServiceAdapter;
import com.warehouse.commonassets.identificator.OperatorId;
import com.warehouse.commonassets.identificator.TaxId;
import com.warehouse.commonassets.identificator.UserId;
import com.warehouse.eventoutbox.application.port.secondary.IntegrationEventPublisher;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;

import java.time.Instant;
import java.util.List;
import java.util.stream.Stream;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;

class BillingCustomerAuditLogListenerTest {

    private static final Instant NOW = Instant.parse("2026-11-24T12:00:00Z");

    private static final String TAX_ID = "5260250995";

    private static final String COMPANY_NAME = "Sklep ABC sp. z o.o.";

    private static final String INVOICE_EMAIL = "faktury@sklep.pl";

    private final IntegrationEventPublisher integrationEventPublisher = mock(IntegrationEventPublisher.class);

    private final BillingCustomerAuditLogListener listener = new BillingCustomerAuditLogListener(
            new BillingCustomerAuditLogServiceAdapter(this.integrationEventPublisher));

    @Test
    void shouldRecordCreatedCustomerWithIdsAndStatusOnly() {
        final BillingCustomer customer = customer();

        this.listener.handle(new BillingCustomerCreated(customer.snapshot(), NOW));

        final AuditLogEntryData entry = recordedEntries(1).getFirst();
        assertThat(entry.resourceType()).isEqualTo(AuditLogResourceTypeDto.BILLING_CUSTOMER);
        assertThat(entry.resourceId()).isEqualTo(new AuditLogResourceIdDto(String.valueOf(customer.id().value())));
        assertThat(entry.action()).isEqualTo("CREATED");
        assertThat(entry.changes()).containsExactly(
                new AuditLogChangeDto("status", null, "ACTIVE"),
                new AuditLogChangeDto("userId", null, "70"));
    }

    @Test
    void shouldRecordBlockUnblockAndApiKeyRegenerationWithoutSensitiveData() {
        final BillingCustomer customer = customer();
        customer.block(NOW);
        this.listener.handle(new BillingCustomerBlocked(customer.snapshot(), NOW));
        customer.unblock(NOW);
        this.listener.handle(new BillingCustomerUnblocked(customer.snapshot(), NOW));
        this.listener.handle(new BillingCustomerApiKeyRegenerated(customer.snapshot(), NOW));

        final List<AuditLogEntryData> entries = recordedEntries(3);
        assertThat(entries).extracting(AuditLogEntryData::resourceType)
                .containsOnly(AuditLogResourceTypeDto.BILLING_CUSTOMER);
        assertThat(entries).extracting(AuditLogEntryData::action)
                .containsExactly("BLOCKED", "UNBLOCKED", "API_KEY_REGENERATED");
        assertThat(entries.get(0).changes()).containsExactly(new AuditLogChangeDto("status", "ACTIVE", "BLOCKED"));
        assertThat(entries.get(1).changes()).containsExactly(new AuditLogChangeDto("status", "BLOCKED", "ACTIVE"));
        assertThat(entries.get(2).changes()).containsExactly(new AuditLogChangeDto("userId", null, "70"));
        assertThat(entries.stream().flatMap(entry -> entry.changes().stream())
                .flatMap(change -> Stream.of(change.field(), change.previousValue(), change.currentValue())))
                .doesNotContain(TAX_ID, COMPANY_NAME, INVOICE_EMAIL, "apiKey", "taxId");
    }

    private List<AuditLogEntryData> recordedEntries(final int count) {
        final ArgumentCaptor<AuditLogEntryIntegrationEvent> event =
                ArgumentCaptor.forClass(AuditLogEntryIntegrationEvent.class);
        verify(this.integrationEventPublisher, times(count)).publish(event.capture());
        return event.getAllValues().stream().map(AuditLogEntryIntegrationEvent::payload).toList();
    }

    private BillingCustomer customer() {
        return new BillingCustomerFactory().create(new TaxId(TAX_ID), new BillingCustomerDetails(COMPANY_NAME,
                        new BillingCustomerAddress("Długa 1", "31-147", "Kraków", "PL"), INVOICE_EMAIL),
                new BillingCustomerAccount(new UserId(70L), OperatorId.of(7L)), NOW);
    }
}
