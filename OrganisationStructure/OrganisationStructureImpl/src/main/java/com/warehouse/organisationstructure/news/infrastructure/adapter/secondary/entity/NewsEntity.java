package com.warehouse.organisationstructure.news.infrastructure.adapter.secondary.entity;

import com.warehouse.commonassets.identificator.NewsId;
import com.warehouse.organisationstructure.news.domain.enumeration.NewsLanguage;
import com.warehouse.organisationstructure.news.domain.enumeration.NewsStatus;
import com.warehouse.organisationstructure.news.domain.model.News;
import com.warehouse.organisationstructure.news.domain.vo.NewsTranslations;
import jakarta.persistence.AttributeOverride;
import jakarta.persistence.CollectionTable;
import jakarta.persistence.Column;
import jakarta.persistence.ElementCollection;
import jakarta.persistence.EmbeddedId;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.MapKeyColumn;
import jakarta.persistence.MapKeyEnumerated;
import jakarta.persistence.Table;

import java.time.Instant;
import java.util.EnumMap;
import java.util.Map;
import java.util.stream.Collectors;

@Entity(name = "organisationstructure.NewsEntity")
@Table(name = "news")
public class NewsEntity {

    @EmbeddedId
    @AttributeOverride(name = "value", column = @Column(name = "news_id", nullable = false))
    private NewsId newsId;

    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false, length = 20)
    private NewsStatus status;

    @ElementCollection(fetch = FetchType.EAGER)
    @CollectionTable(name = "news_translations", joinColumns = @JoinColumn(name = "news_id"))
    @MapKeyEnumerated(EnumType.STRING)
    @MapKeyColumn(name = "language", length = 2)
    private Map<NewsLanguage, NewsTranslationEmbeddable> translations = new EnumMap<>(NewsLanguage.class);

    @Column(name = "published_at")
    private Instant publishedAt;

    @Column(name = "created_at", nullable = false)
    private Instant createdAt;

    @Column(name = "updated_at", nullable = false)
    private Instant updatedAt;

    protected NewsEntity() {
    }

    public NewsEntity(final News news) {
        this.newsId = news.newsId();
        this.status = news.status();
        news.translations().values().forEach((language, translation) ->
                this.translations.put(language, new NewsTranslationEmbeddable(translation)));
        this.publishedAt = news.publishedAt();
        this.createdAt = news.createdAt();
        this.updatedAt = news.updatedAt();
    }

    public News toNews() {
        final NewsTranslations newsTranslations = new NewsTranslations(translations.entrySet()
                .stream()
                .collect(Collectors.toMap(Map.Entry::getKey, entry -> entry.getValue().toTranslation())));
        return News.rehydrate(newsId, status, newsTranslations, publishedAt, createdAt, updatedAt);
    }
}
