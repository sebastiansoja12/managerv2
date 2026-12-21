package com.warehouse.organisationstructure.announcement.application.port.primary.command;

import com.warehouse.organisationstructure.announcement.domain.vo.AnnouncementDraft;

public record PublishAnnouncementCommand(AnnouncementDraft draft) {
}
