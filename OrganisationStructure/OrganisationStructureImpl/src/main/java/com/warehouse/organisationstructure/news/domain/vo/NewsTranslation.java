package com.warehouse.organisationstructure.news.domain.vo;

import com.warehouse.organisationstructure.news.domain.enumeration.NewsFailureReason;

public record NewsTranslation(String title, String body) {

    public static final int MAX_TITLE_LENGTH = 200;

    public static final int MAX_BODY_LENGTH = 5000;

    public static final NewsTranslation EMPTY = new NewsTranslation("", "");

    public NewsTranslation {
        title = normalize(title);
        body = normalize(body);
        if (title.length() > MAX_TITLE_LENGTH) {
            throw new IllegalArgumentException(NewsFailureReason.TITLE_TOO_LONG.message());
        }
        if (body.length() > MAX_BODY_LENGTH) {
            throw new IllegalArgumentException(NewsFailureReason.BODY_TOO_LONG.message());
        }
    }

    public boolean isComplete() {
        return !title.isEmpty() && !body.isEmpty();
    }

    private static String normalize(final String value) {
        return value == null ? "" : value.trim();
    }
}
