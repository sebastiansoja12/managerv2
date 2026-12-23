package com.warehouse.organisationstructure.announcement.domain.vo;

import com.warehouse.commonassets.identificator.AnnouncementId;
import com.warehouse.commonassets.identificator.TenantId;
import com.warehouse.organisationstructure.announcement.domain.enumeration.AnnouncementSeverity;

import java.time.Instant;
import java.util.Set;

public record AnnouncementState(AnnouncementId announcementId,
                                String title,
                                String message,
                                AnnouncementSeverity severity,
                                Instant validFrom,
                                Instant validTo,
                                Set<TenantId> targetOperatorIds,
                                Set<String> targetRoles,
                                String createdBy,
                                Instant createdAt,
                                Instant updatedAt) {
}
