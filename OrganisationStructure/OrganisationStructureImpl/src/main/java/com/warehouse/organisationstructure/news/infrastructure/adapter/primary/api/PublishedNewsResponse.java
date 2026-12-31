package com.warehouse.organisationstructure.news.infrastructure.adapter.primary.api;

import java.time.Instant;

public record PublishedNewsResponse(NewsIdDto newsId, String title, String body, Instant publishedAt) {
}
