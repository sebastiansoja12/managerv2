package com.warehouse.organisationstructure.announcement.domain.model;

import com.warehouse.organisationstructure.announcement.domain.vo.AnnouncementDraft;

import java.time.Clock;

public class AnnouncementFactory {

    private final Clock clock;

    public AnnouncementFactory(final Clock clock) {
        this.clock = clock;
    }

    public Announcement create(final AnnouncementDraft draft, final String author) {
        return Announcement.publish(draft, author, clock.instant());
    }
}
