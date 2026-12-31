package com.warehouse.organisationstructure.news.infrastructure.adapter.secondary;

import com.warehouse.commonassets.identificator.NewsId;
import com.warehouse.organisationstructure.news.application.port.secondary.NewsRepository;
import com.warehouse.organisationstructure.news.domain.enumeration.NewsStatus;
import com.warehouse.organisationstructure.news.domain.model.News;
import com.warehouse.organisationstructure.news.domain.vo.NewsPage;
import com.warehouse.organisationstructure.news.infrastructure.adapter.secondary.entity.NewsEntity;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;

import java.util.List;
import java.util.Optional;

public class NewsRepositoryImpl implements NewsRepository {

    private static final Sort NEWEST_FIRST = Sort.by(Sort.Order.desc("createdAt"), Sort.Order.desc("newsId.value"));

    private static final Sort LAST_PUBLISHED_FIRST = Sort.by(Sort.Order.desc("publishedAt"),
            Sort.Order.desc("newsId.value"));

    private final NewsReadRepository repository;

    public NewsRepositoryImpl(final NewsReadRepository repository) {
        this.repository = repository;
    }

    @Override
    public void save(final News news) {
        repository.save(new NewsEntity(news));
    }

    @Override
    public void delete(final NewsId newsId) {
        repository.deleteById(newsId);
    }

    @Override
    public Optional<News> findById(final NewsId newsId) {
        return repository.findById(newsId).map(NewsEntity::toNews);
    }

    @Override
    public List<News> findAllNewestFirst() {
        return repository.findAll(NEWEST_FIRST).stream().map(NewsEntity::toNews).toList();
    }

    @Override
    public List<News> findPublishedNewestFirst(final NewsPage page) {
        return repository.findByStatus(NewsStatus.PUBLISHED,
                        PageRequest.of(page.number(), page.size(), LAST_PUBLISHED_FIRST))
                .stream()
                .map(NewsEntity::toNews)
                .toList();
    }

    @Override
    public long countPublished() {
        return repository.countByStatus(NewsStatus.PUBLISHED);
    }
}
