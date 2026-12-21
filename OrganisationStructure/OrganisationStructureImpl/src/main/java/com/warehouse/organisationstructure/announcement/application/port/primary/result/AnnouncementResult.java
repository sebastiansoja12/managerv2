package com.warehouse.organisationstructure.announcement.application.port.primary.result;

import com.warehouse.commonassets.identificator.AnnouncementId;
import com.warehouse.commonassets.identificator.OperatorId;
import com.warehouse.organisationstructure.announcement.domain.enumeration.AnnouncementSeverity;
import com.warehouse.organisationstructure.announcement.domain.enumeration.AnnouncementStatus;

import java.time.Instant;
import java.util.Set;

public record AnnouncementResult(AnnouncementId announcementId,
                                 String title,
                                 String message,
                                 AnnouncementSeverity severity,
                                 AnnouncementStatus status,
                                 Instant validFrom,
                                 Instant validTo,
                                 Set<OperatorId> targetOperatorIds,
                                 Set<String> targetRoles,
                                 String createdBy,
                                 Instant createdAt,
                                 Instant updatedAt) {
}
