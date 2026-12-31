package com.warehouse.organisationstructure.news.domain.model;

import com.warehouse.commonassets.identificator.NewsId;
import com.warehouse.organisationstructure.news.domain.enumeration.NewsStatus;
import com.warehouse.organisationstructure.news.domain.exception.NewsIncompleteException;
import com.warehouse.organisationstructure.news.domain.vo.NewsTranslations;

import java.time.Instant;

public final class News {

    private final NewsId newsId;

    private final Instant createdAt;

    private NewsStatus status;

    private NewsTranslations translations;

    private Instant publishedAt;

    private Instant updatedAt;

    private News(final NewsId newsId, final NewsStatus status, final NewsTranslations translations,
                 final Instant publishedAt, final Instant createdAt, final Instant updatedAt) {
        this.newsId = newsId;
        this.status = status;
        this.translations = translations;
        this.publishedAt = publishedAt;
        this.createdAt = createdAt;
        this.updatedAt = updatedAt;
    }

    static News issue(final NewsId newsId, final NewsTranslations translations, final Instant now) {
        return new News(newsId, NewsStatus.DRAFT, translations, null, now, now);
    }

    public static News rehydrate(final NewsId newsId, final NewsStatus status, final NewsTranslations translations,
                                 final Instant publishedAt, final Instant createdAt, final Instant updatedAt) {
        return new News(newsId, status, translations, publishedAt, createdAt, updatedAt);
    }

    public void revise(final NewsTranslations translations, final Instant now) {
        if (isPublished()) {
            requireComplete(translations);
        }
        this.translations = translations;
        this.updatedAt = now;
    }

    public void publish(final Instant now) {
        if (isPublished()) {
            return;
        }
        requireComplete(this.translations);
        this.status = NewsStatus.PUBLISHED;
        this.publishedAt = now;
        this.updatedAt = now;
    }

    public void withdraw(final Instant now) {
        if (!isPublished()) {
            return;
        }
        this.status = NewsStatus.DRAFT;
        this.publishedAt = null;
        this.updatedAt = now;
    }

    public boolean isPublished() {
        return NewsStatus.PUBLISHED.equals(this.status);
    }

    public NewsId newsId() {
        return newsId;
    }

    public NewsStatus status() {
        return status;
    }

    public NewsTranslations translations() {
        return translations;
    }

    public Instant publishedAt() {
        return publishedAt;
    }

    public Instant createdAt() {
        return createdAt;
    }

    public Instant updatedAt() {
        return updatedAt;
    }

    private static void requireComplete(final NewsTranslations translations) {
        if (!translations.isComplete()) {
            throw new NewsIncompleteException();
        }
    }
}
