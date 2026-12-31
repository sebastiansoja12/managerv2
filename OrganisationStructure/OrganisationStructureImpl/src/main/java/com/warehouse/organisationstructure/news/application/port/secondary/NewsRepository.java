package com.warehouse.organisationstructure.news.application.port.secondary;

import com.warehouse.commonassets.identificator.NewsId;
import com.warehouse.organisationstructure.news.domain.model.News;
import com.warehouse.organisationstructure.news.domain.vo.NewsPage;

import java.util.List;
import java.util.Optional;

public interface NewsRepository {

    void save(final News news);

    void delete(final NewsId newsId);

    Optional<News> findById(final NewsId newsId);

    List<News> findAllNewestFirst();

    List<News> findPublishedNewestFirst(final NewsPage page);

    long countPublished();
}
