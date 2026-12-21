package com.warehouse.organisationstructure.announcement.infrastructure.adapter.primary.mapper;

import com.warehouse.commonassets.identificator.AnnouncementId;
import com.warehouse.commonassets.identificator.OperatorId;
import com.warehouse.organisationstructure.announcement.application.port.primary.command.PublishAnnouncementCommand;
import com.warehouse.organisationstructure.announcement.application.port.primary.command.ReviseAnnouncementCommand;
import com.warehouse.organisationstructure.announcement.application.port.primary.result.AnnouncementResult;
import com.warehouse.organisationstructure.announcement.domain.enumeration.AnnouncementSeverity;
import com.warehouse.organisationstructure.announcement.domain.vo.AnnouncementDraft;
import com.warehouse.organisationstructure.announcement.infrastructure.adapter.primary.api.AnnouncementRequest;
import com.warehouse.organisationstructure.announcement.infrastructure.adapter.primary.api.PlatformAnnouncementResponse;
import com.warehouse.organisationstructure.announcement.infrastructure.adapter.primary.api.VisibleAnnouncementResponse;
import com.warehouse.organisationstructure.api.dto.AnnouncementDto;

import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;
import java.util.stream.Collectors;

public final class AnnouncementResponseMapper {

    private AnnouncementResponseMapper() {
    }

    public static AnnouncementDto toDto(final AnnouncementResult announcement) {
        return new AnnouncementDto(announcement.announcementId(), announcement.message(),
                announcement.createdAt(), announcement.updatedAt());
    }

    public static VisibleAnnouncementResponse toVisibleResponse(final AnnouncementResult announcement) {
        return new VisibleAnnouncementResponse(idValue(announcement.announcementId()), announcement.title(),
                announcement.message(), announcement.severity().name(), announcement.validFrom(),
                announcement.validTo(), announcement.updatedAt());
    }

    public static PlatformAnnouncementResponse toPlatformResponse(final AnnouncementResult announcement) {
        return new PlatformAnnouncementResponse(idValue(announcement.announcementId()), announcement.title(),
                announcement.message(), announcement.severity().name(), announcement.status().name(),
                announcement.validFrom(), announcement.validTo(),
                announcement.targetOperatorIds().stream().map(OperatorId::value).toList(),
                List.copyOf(announcement.targetRoles()),
                announcement.createdBy(), announcement.createdAt(), announcement.updatedAt());
    }

    public static PublishAnnouncementCommand toPublishCommand(final AnnouncementRequest request) {
        return new PublishAnnouncementCommand(toDraft(request));
    }

    public static ReviseAnnouncementCommand toReviseCommand(final AnnouncementId announcementId,
                                                            final AnnouncementRequest request) {
        return new ReviseAnnouncementCommand(announcementId, toDraft(request));
    }

    public static AnnouncementDraft toDraft(final AnnouncementRequest request) {
        return new AnnouncementDraft(request.title(), request.message(), severity(request.severity()),
                request.validFrom(), request.validTo(), operatorIds(request.targetOperatorIds()),
                request.targetRoles() != null ? new LinkedHashSet<>(request.targetRoles()) : null);
    }

    private static Long idValue(final AnnouncementId announcementId) {
        return announcementId != null ? announcementId.getValue() : null;
    }

    private static Set<OperatorId> operatorIds(final List<Long> operatorIds) {
        if (operatorIds == null) {
            return null;
        }
        return operatorIds.stream()
                .map(OperatorId::of)
                .collect(Collectors.toCollection(LinkedHashSet::new));
    }

    private static AnnouncementSeverity severity(final String value) {
        if (value == null || value.isBlank()) {
            return AnnouncementSeverity.INFO;
        }
        return AnnouncementSeverity.valueOf(value.trim().toUpperCase(Locale.ROOT));
    }
}
