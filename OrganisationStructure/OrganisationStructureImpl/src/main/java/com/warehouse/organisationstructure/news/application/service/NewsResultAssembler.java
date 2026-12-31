package com.warehouse.organisationstructure.news.application.service;

import com.warehouse.organisationstructure.news.application.port.primary.result.NewsResult;
import com.warehouse.organisationstructure.news.application.port.primary.result.PublishedNewsResult;
import com.warehouse.organisationstructure.news.domain.enumeration.NewsLanguage;
import com.warehouse.organisationstructure.news.domain.model.News;
import com.warehouse.organisationstructure.news.domain.vo.NewsTranslation;

public class NewsResultAssembler {

    public NewsResult assemble(final News news) {
        return new NewsResult(news.newsId(), news.status(), news.translations(), news.publishedAt(),
                news.createdAt(), news.updatedAt());
    }

    public PublishedNewsResult assemblePublished(final News news, final NewsLanguage language) {
        final NewsTranslation translation = news.translations().in(language);
        return new PublishedNewsResult(news.newsId(), translation.title(), translation.body(), news.publishedAt());
    }
}
