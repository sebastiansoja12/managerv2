package com.warehouse.organisationstructure.news.domain.vo;

import com.warehouse.organisationstructure.news.domain.enumeration.NewsLanguage;

import java.util.Arrays;
import java.util.Map;

public record NewsTranslations(Map<NewsLanguage, NewsTranslation> values) {

    public NewsTranslations {
        values = Map.copyOf(values);
    }

    public NewsTranslation in(final NewsLanguage language) {
        return values.getOrDefault(language, NewsTranslation.EMPTY);
    }

    public boolean isComplete() {
        return Arrays.stream(NewsLanguage.values()).allMatch(language -> in(language).isComplete());
    }
}
