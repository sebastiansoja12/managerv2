package com.warehouse.organisationstructure.announcement.application.port.primary;

import com.warehouse.commonassets.identificator.AnnouncementId;
import com.warehouse.organisationstructure.announcement.application.port.primary.command.PublishAnnouncementCommand;
import com.warehouse.organisationstructure.announcement.application.port.primary.command.ReviseAnnouncementCommand;
import com.warehouse.organisationstructure.announcement.application.port.primary.result.AnnouncementResult;
import com.warehouse.organisationstructure.announcement.application.port.secondary.AnnouncementAudienceServicePort;
import com.warehouse.organisationstructure.announcement.application.service.AnnouncementResultAssembler;
import com.warehouse.organisationstructure.announcement.application.service.AnnouncementService;
import com.warehouse.organisationstructure.announcement.domain.model.AnnouncementFactory;

import java.util.List;
import java.util.Optional;

public class AnnouncementPortImpl implements AnnouncementPort {

    private final AnnouncementService announcementService;

    private final AnnouncementFactory announcementFactory;

    private final AnnouncementAudienceServicePort announcementAudienceServicePort;

    private final AnnouncementResultAssembler announcementResultAssembler;

    public AnnouncementPortImpl(final AnnouncementService announcementService,
                                final AnnouncementFactory announcementFactory,
                                final AnnouncementAudienceServicePort announcementAudienceServicePort,
                                final AnnouncementResultAssembler announcementResultAssembler) {
        this.announcementService = announcementService;
        this.announcementFactory = announcementFactory;
        this.announcementAudienceServicePort = announcementAudienceServicePort;
        this.announcementResultAssembler = announcementResultAssembler;
    }

    @Override
    public List<AnnouncementResult> findAll() {
        return announcementService.findAll()
                .stream()
                .map(announcementResultAssembler::assemble)
                .toList();
    }

    @Override
    public List<AnnouncementResult> findVisible() {
        return announcementService.findVisibleTo(announcementAudienceServicePort.currentAudience().orElse(null))
                .stream()
                .map(announcementResultAssembler::assemble)
                .toList();
    }

    @Override
    public Optional<AnnouncementResult> findActive() {
        return findVisible().stream().findFirst();
    }

    @Override
    public AnnouncementResult publish(final PublishAnnouncementCommand command) {
        return announcementResultAssembler.assemble(announcementService.publish(
                announcementFactory.create(command.draft(), announcementAudienceServicePort.currentAuthor())));
    }

    @Override
    public AnnouncementResult revise(final ReviseAnnouncementCommand command) {
        return announcementResultAssembler.assemble(
                announcementService.revise(command.announcementId(), command.draft()));
    }

    @Override
    public void delete(final AnnouncementId announcementId) {
        announcementService.delete(announcementId);
    }
}
