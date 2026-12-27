package com.warehouse.pallet.infrastructure.adapter.secondary.document;

import com.warehouse.pallet.configuration.identificator.DepartmentId;
import com.warehouse.pallet.configuration.identificator.PalletId;
import com.warehouse.pallet.configuration.identificator.TenantId;
import com.warehouse.pallet.domain.enumeration.PalletHistoryEventType;
import com.warehouse.pallet.domain.enumeration.PalletStatus;
import com.warehouse.pallet.domain.model.PalletHistoryEntry;
import com.warehouse.pallet.domain.vo.PalletHistoryEventId;
import com.warehouse.pallet.domain.vo.UserId;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

import java.time.Instant;
import java.util.UUID;

@Document(collection = "PalletHistoryDocument")
public class PalletHistoryDocument {

    @Id
    private final String id;
    private final String eventId;
    private final PalletId palletId;
    private final TenantId tenantId;
    private final PalletHistoryEventType eventType;
    private final PalletStatus palletStatus;
    private final Instant occurredAt;
    private final Long userId;
    private final String username;
    private final DepartmentId departmentId;
    private final String details;
    private final Boolean published;

    public PalletHistoryDocument(final String id,
                                 final String eventId,
                                 final PalletId palletId,
                                 final TenantId tenantId,
                                 final PalletHistoryEventType eventType,
                                 final PalletStatus palletStatus,
                                 final Instant occurredAt,
                                 final Long userId,
                                 final String username,
                                 final DepartmentId departmentId,
                                 final String details,
                                 final Boolean published) {
        this.id = id;
        this.eventId = eventId;
        this.palletId = palletId;
        this.tenantId = tenantId;
        this.eventType = eventType;
        this.palletStatus = palletStatus;
        this.occurredAt = occurredAt;
        this.userId = userId;
        this.username = username;
        this.departmentId = departmentId;
        this.details = details;
        this.published = published;
    }

    public static PalletHistoryDocument from(final PalletHistoryEntry entry) {
        return new PalletHistoryDocument(null, entry.eventId().value().toString(), entry.palletId(),
                entry.tenantId(), entry.eventType(), entry.palletStatus(),
                entry.occurredAt(),
                entry.userId() == null ? null : entry.userId().value(),
                entry.userId() == null ? null : entry.userId().username(),
                entry.departmentId(), entry.details(), false);
    }

    public PalletHistoryEntry toEntry() {
        return new PalletHistoryEntry(
                eventId == null ? null : new PalletHistoryEventId(UUID.fromString(eventId)),
                palletId, tenantId, eventType, palletStatus, occurredAt,
                userId == null ? null : new UserId(userId, username), departmentId, details);
    }

    public String getId() {
        return id;
    }
}
