package com.warehouse.organisationstructure.announcement.domain.vo;

import com.warehouse.commonassets.identificator.OperatorId;
import com.warehouse.organisationstructure.announcement.domain.enumeration.AnnouncementSeverity;

import java.time.Instant;
import java.util.Set;

public record AnnouncementDraft(String title,
                                String message,
                                AnnouncementSeverity severity,
                                Instant validFrom,
                                Instant validTo,
                                Set<OperatorId> targetOperatorIds,
                                Set<String> targetRoles) {
}
