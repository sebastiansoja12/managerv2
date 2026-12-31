package com.warehouse.organisationstructure.news.domain.enumeration;

import com.warehouse.commonassets.enumeration.EnumValue;

public enum NewsFailureReason implements EnumValue {
    TITLE_TOO_LONG("News title cannot be longer than 200"),
    BODY_TOO_LONG("News body cannot be longer than 5000"),
    TRANSLATION_MISSING("Published news must have a title and a body in every language"),
    INVALID_PAGE("Page must not be negative"),
    INVALID_PAGE_SIZE("Page size must be between 1 and 50");

    private final String message;

    NewsFailureReason(final String message) {
        this.message = message;
    }

    public String message() {
        return message;
    }
}
