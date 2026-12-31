package com.warehouse.organisationstructure.news.application.service;

import com.warehouse.commonassets.identificator.NewsId;
import com.warehouse.organisationstructure.news.application.port.secondary.NewsRepository;
import com.warehouse.organisationstructure.news.domain.exception.NewsNotFoundException;
import com.warehouse.organisationstructure.news.domain.model.News;

public class NewsFinder {

    private final NewsRepository newsRepository;

    public NewsFinder(final NewsRepository newsRepository) {
        this.newsRepository = newsRepository;
    }

    public News find(final NewsId newsId) {
        return newsRepository.findById(newsId).orElseThrow(() -> new NewsNotFoundException(newsId));
    }

    public News findPublished(final NewsId newsId) {
        return newsRepository.findById(newsId)
                .filter(News::isPublished)
                .orElseThrow(() -> new NewsNotFoundException(newsId));
    }
}
