package com.warehouse.organisationstructure.news.application.port.primary.result;

import com.warehouse.commonassets.identificator.NewsId;
import com.warehouse.organisationstructure.news.domain.enumeration.NewsStatus;
import com.warehouse.organisationstructure.news.domain.vo.NewsTranslations;

import java.time.Instant;

public record NewsResult(NewsId newsId,
                         NewsStatus status,
                         NewsTranslations translations,
                         Instant publishedAt,
                         Instant createdAt,
                         Instant updatedAt) {
}
