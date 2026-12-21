package com.warehouse.organisationstructure.announcement.application.port.primary;

import com.warehouse.commonassets.identificator.AnnouncementId;
import com.warehouse.organisationstructure.announcement.application.port.primary.command.PublishAnnouncementCommand;
import com.warehouse.organisationstructure.announcement.application.port.primary.command.ReviseAnnouncementCommand;
import com.warehouse.organisationstructure.announcement.application.port.primary.result.AnnouncementResult;

import java.util.List;
import java.util.Optional;

public interface AnnouncementPort {

    List<AnnouncementResult> findAll();

    List<AnnouncementResult> findVisible();

    Optional<AnnouncementResult> findActive();

    AnnouncementResult publish(final PublishAnnouncementCommand command);

    AnnouncementResult revise(final ReviseAnnouncementCommand command);

    void delete(final AnnouncementId announcementId);
}
