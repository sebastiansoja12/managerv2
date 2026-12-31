package com.warehouse.organisationstructure.news.domain.vo;

import com.warehouse.organisationstructure.news.domain.enumeration.NewsFailureReason;

public record NewsPage(int number, int size) {

    public static final int MAX_SIZE = 50;

    public NewsPage {
        if (number < 0) {
            throw new IllegalArgumentException(NewsFailureReason.INVALID_PAGE.message());
        }
        if (size < 1 || size > MAX_SIZE) {
            throw new IllegalArgumentException(NewsFailureReason.INVALID_PAGE_SIZE.message());
        }
    }
}
