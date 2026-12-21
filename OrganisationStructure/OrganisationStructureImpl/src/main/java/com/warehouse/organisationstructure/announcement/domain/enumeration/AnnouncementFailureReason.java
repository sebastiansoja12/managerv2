package com.warehouse.organisationstructure.announcement.domain.enumeration;

import com.warehouse.commonassets.enumeration.EnumValue;

public enum AnnouncementFailureReason implements EnumValue {
    TITLE_TOO_LONG("Announcement title cannot be longer than 200"),
    MESSAGE_REQUIRED("Announcement message must not be blank"),
    MESSAGE_TOO_LONG("Announcement message cannot be longer than 2000"),
    INVALID_VALIDITY_WINDOW("Announcement validTo must be after validFrom"),
    INVALID_TARGET_OPERATOR("Announcement target operators must be positive identifiers"),
    UNSUPPORTED_TARGET_ROLE("Announcement target roles must be one of USER, SUPPLIER, WAREHOUSE, MANAGER, ADMIN, SUPERADMIN"),
    CREATED_AT_REQUIRED("Created at must not be null"),
    UPDATED_AT_REQUIRED("Updated at must not be null");

    private final String message;

    AnnouncementFailureReason(final String message) {
        this.message = message;
    }

    public String message() {
        return message;
    }
}
