package com.warehouse.organisationstructure.news.infrastructure.adapter.secondary.entity;

import com.warehouse.organisationstructure.news.domain.vo.NewsTranslation;
import jakarta.persistence.Column;
import jakarta.persistence.Embeddable;

@Embeddable
public class NewsTranslationEmbeddable {

    @Column(name = "title", nullable = false, length = 200)
    private String title;

    @Column(name = "body", nullable = false, columnDefinition = "TEXT")
    private String body;

    protected NewsTranslationEmbeddable() {
    }

    public NewsTranslationEmbeddable(final NewsTranslation translation) {
        this.title = translation.title();
        this.body = translation.body();
    }

    public NewsTranslation toTranslation() {
        return new NewsTranslation(title, body);
    }
}
