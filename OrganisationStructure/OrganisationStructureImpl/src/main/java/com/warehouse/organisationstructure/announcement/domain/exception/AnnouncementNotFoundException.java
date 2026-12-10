package com.warehouse.organisationstructure.announcement.domain.exception;

import com.warehouse.commonassets.exception.ProblemCode;
import com.warehouse.commonassets.exception.ProblemDetailsException;
import com.warehouse.commonassets.identificator.AnnouncementId;

public class AnnouncementNotFoundException extends ProblemDetailsException {

    public AnnouncementNotFoundException(final AnnouncementId announcementId) {
        super(ProblemCode.ANNOUNCEMENT_NOT_FOUND, 404, "Announcement " + announcementId.getValue() + " was not found");
    }
}
