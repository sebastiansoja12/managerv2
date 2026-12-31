package com.warehouse.organisationstructure.news.application.port.primary.result;

import com.warehouse.commonassets.identificator.NewsId;

import java.time.Instant;

public record PublishedNewsResult(NewsId newsId, String title, String body, Instant publishedAt) {
}
