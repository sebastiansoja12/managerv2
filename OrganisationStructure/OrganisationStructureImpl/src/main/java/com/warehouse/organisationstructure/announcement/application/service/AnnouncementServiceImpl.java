package com.warehouse.organisationstructure.announcement.application.service;

import com.warehouse.commonassets.identificator.AnnouncementId;
import com.warehouse.organisationstructure.announcement.application.port.secondary.AnnouncementRepository;
import com.warehouse.organisationstructure.announcement.domain.exception.AnnouncementNotFoundException;
import com.warehouse.organisationstructure.announcement.domain.model.Announcement;
import com.warehouse.organisationstructure.announcement.domain.vo.AnnouncementAudience;
import com.warehouse.organisationstructure.announcement.domain.vo.AnnouncementDraft;
import org.springframework.transaction.annotation.Transactional;

import java.time.Clock;
import java.time.Instant;
import java.util.List;

public class AnnouncementServiceImpl implements AnnouncementService {

    private final AnnouncementRepository announcementRepository;

    private final Clock clock;

    public AnnouncementServiceImpl(final AnnouncementRepository announcementRepository, final Clock clock) {
        this.announcementRepository = announcementRepository;
        this.clock = clock;
    }

    @Override
    public List<Announcement> findAll() {
        return announcementRepository.findAll()
                .stream()
                .sorted(Announcement.NEWEST_FIRST)
                .toList();
    }

    @Override
    public List<Announcement> findVisibleTo(final AnnouncementAudience audience) {
        final Instant now = Instant.now(clock);
        return announcementRepository.findAll()
                .stream()
                .filter(announcement -> announcement.isVisibleTo(audience, now))
                .sorted(Announcement.MOST_URGENT_FIRST)
                .toList();
    }

    @Override
    @Transactional
    public Announcement publish(final Announcement announcement) {
        return announcementRepository.save(announcement);
    }

    @Override
    @Transactional
    public Announcement revise(final AnnouncementId announcementId, final AnnouncementDraft draft) {
        final Announcement announcement = announcementRepository.findById(announcementId)
                .orElseThrow(() -> new AnnouncementNotFoundException(announcementId));
        announcement.revise(draft, Instant.now(clock));
        return announcementRepository.save(announcement);
    }

    @Override
    @Transactional
    public void delete(final AnnouncementId announcementId) {
        if (announcementRepository.findById(announcementId).isEmpty()) {
            throw new AnnouncementNotFoundException(announcementId);
        }
        announcementRepository.delete(announcementId);
    }
}
