package com.warehouse.pallet.infrastructure.adapter.secondary.mapper;

import java.util.Locale;

import com.warehouse.pallet.domain.model.PalletHistoryEntry;
import com.warehouse.pallet.infrastructure.adapter.secondary.event.PalletChangedIntegrationEvent;
import com.warehouse.pallet.infrastructure.adapter.secondary.event.PalletEventData;
import com.warehouse.pallet.infrastructure.adapter.secondary.event.UserId;

public class PalletTrackerRequestMapper {

    private static final int EVENT_VERSION = 1;

    private static final String EVENT_TYPE_PREFIX = "pallet.";

    public PalletChangedIntegrationEvent map(final PalletHistoryEntry entry) {
        return new PalletChangedIntegrationEvent(
                entry.eventId().value(),
                EVENT_TYPE_PREFIX + entry.eventType().name().toLowerCase(Locale.ROOT).replace('_', '-'),
                EVENT_VERSION,
                entry.occurredAt(),
                entry.tenantId(),
                entry.departmentId(),
                entry.userId() == null ? null : new UserId(entry.userId().value()),
                new PalletEventData(entry.palletId(), entry.palletStatus(), entry.details()));
    }
}
