package com.warehouse.organisationstructure.announcement.application.service;

import com.warehouse.commonassets.identificator.AnnouncementId;
import com.warehouse.organisationstructure.announcement.domain.model.Announcement;
import com.warehouse.organisationstructure.announcement.domain.vo.AnnouncementAudience;
import com.warehouse.organisationstructure.announcement.domain.vo.AnnouncementDraft;

import java.util.List;

public interface AnnouncementService {

    List<Announcement> findAll();

    List<Announcement> findVisibleTo(final AnnouncementAudience audience);

    Announcement publish(final Announcement announcement);

    Announcement revise(final AnnouncementId announcementId, final AnnouncementDraft draft);

    void delete(final AnnouncementId announcementId);
}
