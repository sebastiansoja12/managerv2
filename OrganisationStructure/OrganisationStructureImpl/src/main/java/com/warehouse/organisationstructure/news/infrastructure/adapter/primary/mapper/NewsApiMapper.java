package com.warehouse.organisationstructure.news.infrastructure.adapter.primary.mapper;

import com.warehouse.commonassets.identificator.NewsId;
import com.warehouse.organisationstructure.news.application.port.primary.command.CreateNewsCommand;
import com.warehouse.organisationstructure.news.application.port.primary.command.ReviseNewsCommand;
import com.warehouse.organisationstructure.news.application.port.primary.result.NewsResult;
import com.warehouse.organisationstructure.news.application.port.primary.result.PublishedNewsPage;
import com.warehouse.organisationstructure.news.application.port.primary.result.PublishedNewsResult;
import com.warehouse.organisationstructure.news.domain.enumeration.NewsLanguage;
import com.warehouse.organisationstructure.news.domain.vo.NewsTranslation;
import com.warehouse.organisationstructure.news.domain.vo.NewsTranslations;
import com.warehouse.organisationstructure.news.infrastructure.adapter.primary.api.NewsIdDto;
import com.warehouse.organisationstructure.news.infrastructure.adapter.primary.api.NewsRequest;
import com.warehouse.organisationstructure.news.infrastructure.adapter.primary.api.NewsResponse;
import com.warehouse.organisationstructure.news.infrastructure.adapter.primary.api.NewsTranslationDto;
import com.warehouse.organisationstructure.news.infrastructure.adapter.primary.api.PublishedNewsPageResponse;
import com.warehouse.organisationstructure.news.infrastructure.adapter.primary.api.PublishedNewsResponse;

import java.util.Arrays;
import java.util.stream.Collectors;

public final class NewsApiMapper {

    private NewsApiMapper() {
    }

    public static CreateNewsCommand toCreateCommand(final NewsRequest request) {
        return new CreateNewsCommand(toTranslations(request));
    }

    public static ReviseNewsCommand toReviseCommand(final NewsId newsId, final NewsRequest request) {
        return new ReviseNewsCommand(newsId, toTranslations(request));
    }

    public static NewsIdDto toDto(final NewsId newsId) {
        return new NewsIdDto(newsId.value().toString());
    }

    public static NewsResponse toResponse(final NewsResult news) {
        return new NewsResponse(toDto(news.newsId()), news.status(), Arrays.stream(NewsLanguage.values())
                .map(language -> toDto(language, news.translations().in(language)))
                .toList(), news.publishedAt(), news.createdAt(), news.updatedAt());
    }

    public static PublishedNewsResponse toResponse(final PublishedNewsResult news) {
        return new PublishedNewsResponse(toDto(news.newsId()), news.title(), news.body(), news.publishedAt());
    }

    public static PublishedNewsPageResponse toResponse(final PublishedNewsPage page) {
        return new PublishedNewsPageResponse(page.items().stream().map(NewsApiMapper::toResponse).toList(),
                page.page(), page.size(), page.totalElements(),
                Math.ceilDiv(page.totalElements(), page.size()));
    }

    private static NewsTranslations toTranslations(final NewsRequest request) {
        return new NewsTranslations(request.translations()
                .stream()
                .collect(Collectors.toMap(NewsTranslationDto::language,
                        translation -> new NewsTranslation(translation.title(), translation.body()),
                        (first, last) -> last)));
    }

    private static NewsTranslationDto toDto(final NewsLanguage language, final NewsTranslation translation) {
        return new NewsTranslationDto(language, translation.title(), translation.body());
    }
}
