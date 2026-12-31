package com.warehouse.organisationstructure.news.domain.model;

import com.warehouse.commonassets.identificator.NewsId;
import com.warehouse.organisationstructure.news.domain.vo.NewsTranslations;

import java.time.Clock;

public class NewsFactory {

    private final Clock clock;

    public NewsFactory(final Clock clock) {
        this.clock = clock;
    }

    public News create(final NewsTranslations translations) {
        return News.issue(NewsId.nextId(), translations, clock.instant());
    }
}
