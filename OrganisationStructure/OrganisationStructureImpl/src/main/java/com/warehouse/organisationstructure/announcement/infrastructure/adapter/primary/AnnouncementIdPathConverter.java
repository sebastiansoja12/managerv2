package com.warehouse.organisationstructure.announcement.infrastructure.adapter.primary;

import com.warehouse.commonassets.identificator.AnnouncementId;
import org.springframework.core.convert.converter.Converter;

import java.util.Objects;

public class AnnouncementIdPathConverter implements Converter<String, AnnouncementId> {

    @Override
    public AnnouncementId convert(final String source) {
        Objects.requireNonNull(source, "source is marked non-null but is null");
        final long announcementId = Long.parseLong(source.trim());
        if (announcementId <= 0) {
            throw new IllegalArgumentException("Announcement id must be positive");
        }
        return AnnouncementId.of(announcementId);
    }
}
