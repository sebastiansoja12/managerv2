package com.warehouse.organisationstructure.news.domain;

import com.warehouse.organisationstructure.news.domain.enumeration.NewsLanguage;
import com.warehouse.organisationstructure.news.domain.vo.NewsTranslation;
import com.warehouse.organisationstructure.news.domain.vo.NewsTranslations;

import java.util.Map;

public final class NewsFixture {

    private NewsFixture() {
    }

    public static NewsTranslations complete(final String title) {
        return new NewsTranslations(Map.of(
                NewsLanguage.PL, new NewsTranslation(title + " PL", "Treść"),
                NewsLanguage.EN, new NewsTranslation(title + " EN", "Body"),
                NewsLanguage.DE, new NewsTranslation(title + " DE", "Inhalt")));
    }

    public static NewsTranslations withoutGerman(final String title) {
        return new NewsTranslations(Map.of(
                NewsLanguage.PL, new NewsTranslation(title + " PL", "Treść"),
                NewsLanguage.EN, new NewsTranslation(title + " EN", "Body"),
                NewsLanguage.DE, new NewsTranslation(title + " DE", " ")));
    }
}
