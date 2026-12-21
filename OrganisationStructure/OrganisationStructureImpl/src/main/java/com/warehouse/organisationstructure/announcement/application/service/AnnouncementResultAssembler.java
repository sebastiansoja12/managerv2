package com.warehouse.organisationstructure.announcement.application.service;

import com.warehouse.organisationstructure.announcement.application.port.primary.result.AnnouncementResult;
import com.warehouse.organisationstructure.announcement.domain.model.Announcement;
import com.warehouse.organisationstructure.announcement.domain.vo.AnnouncementState;

import java.time.Clock;
import java.time.Instant;

public class AnnouncementResultAssembler {

    private final Clock clock;

    public AnnouncementResultAssembler(final Clock clock) {
        this.clock = clock;
    }

    public AnnouncementResult assemble(final Announcement announcement) {
        final AnnouncementState state = announcement.state();
        return new AnnouncementResult(state.announcementId(), state.title(), state.message(), state.severity(),
                announcement.statusAt(Instant.now(clock)), state.validFrom(), state.validTo(),
                state.targetOperatorIds(), state.targetRoles(), state.createdBy(), state.createdAt(),
                state.updatedAt());
    }
}
