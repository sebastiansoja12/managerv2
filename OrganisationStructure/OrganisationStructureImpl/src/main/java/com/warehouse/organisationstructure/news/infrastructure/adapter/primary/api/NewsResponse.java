package com.warehouse.organisationstructure.news.infrastructure.adapter.primary.api;

import com.warehouse.organisationstructure.news.domain.enumeration.NewsStatus;

import java.time.Instant;
import java.util.List;

public record NewsResponse(NewsIdDto newsId,
                           NewsStatus status,
                           List<NewsTranslationDto> translations,
                           Instant publishedAt,
                           Instant createdAt,
                           Instant updatedAt) {
}
