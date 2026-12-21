package com.warehouse.organisationstructure.announcement.domain.enumeration;

import com.warehouse.commonassets.enumeration.EnumValue;

public enum AnnouncementSeverity implements EnumValue {
    INFO(0),
    WARNING(1),
    CRITICAL(2);

    private final int priority;

    AnnouncementSeverity(final int priority) {
        this.priority = priority;
    }

    public int priority() {
        return priority;
    }
}
