package com.warehouse.organisationstructure.announcement.application.port.primary.command;

import com.warehouse.commonassets.identificator.AnnouncementId;
import com.warehouse.organisationstructure.announcement.domain.vo.AnnouncementDraft;

public record ReviseAnnouncementCommand(AnnouncementId announcementId, AnnouncementDraft draft) {
}
