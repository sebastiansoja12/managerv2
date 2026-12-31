package com.warehouse.organisationstructure.news.application.port.primary;

import com.warehouse.commonassets.identificator.NewsId;
import com.warehouse.organisationstructure.news.application.port.primary.command.CreateNewsCommand;
import com.warehouse.organisationstructure.news.application.port.primary.command.ReviseNewsCommand;
import com.warehouse.organisationstructure.news.application.port.primary.result.NewsResult;
import com.warehouse.organisationstructure.news.application.port.primary.result.PublishedNewsPage;
import com.warehouse.organisationstructure.news.application.port.primary.result.PublishedNewsResult;
import com.warehouse.organisationstructure.news.application.port.secondary.NewsRepository;
import com.warehouse.organisationstructure.news.application.service.NewsFinder;
import com.warehouse.organisationstructure.news.application.service.NewsResultAssembler;
import com.warehouse.organisationstructure.news.domain.enumeration.NewsLanguage;
import com.warehouse.organisationstructure.news.domain.model.News;
import com.warehouse.organisationstructure.news.domain.model.NewsFactory;
import com.warehouse.organisationstructure.news.domain.vo.NewsPage;
import org.springframework.transaction.annotation.Transactional;

import java.time.Clock;
import java.util.List;

public class NewsPortImpl implements NewsPort {

    private final NewsRepository newsRepository;

    private final NewsFinder newsFinder;

    private final NewsFactory newsFactory;

    private final NewsResultAssembler newsResultAssembler;

    private final Clock clock;

    public NewsPortImpl(final NewsRepository newsRepository, final NewsFinder newsFinder,
                        final NewsFactory newsFactory, final NewsResultAssembler newsResultAssembler,
                        final Clock clock) {
        this.newsRepository = newsRepository;
        this.newsFinder = newsFinder;
        this.newsFactory = newsFactory;
        this.newsResultAssembler = newsResultAssembler;
        this.clock = clock;
    }

    @Override
    @Transactional
    public NewsId create(final CreateNewsCommand command) {
        final News news = newsFactory.create(command.translations());
        newsRepository.save(news);
        return news.newsId();
    }

    @Override
    @Transactional
    public void revise(final ReviseNewsCommand command) {
        final News news = newsFinder.find(command.newsId());
        news.revise(command.translations(), clock.instant());
        newsRepository.save(news);
    }

    @Override
    @Transactional
    public void publish(final NewsId newsId) {
        final News news = newsFinder.find(newsId);
        news.publish(clock.instant());
        newsRepository.save(news);
    }

    @Override
    @Transactional
    public void withdraw(final NewsId newsId) {
        final News news = newsFinder.find(newsId);
        news.withdraw(clock.instant());
        newsRepository.save(news);
    }

    @Override
    @Transactional
    public void delete(final NewsId newsId) {
        final News news = newsFinder.find(newsId);
        newsRepository.delete(news.newsId());
    }

    @Override
    @Transactional(readOnly = true)
    public List<NewsResult> findAll() {
        return newsRepository.findAllNewestFirst().stream().map(newsResultAssembler::assemble).toList();
    }

    @Override
    @Transactional(readOnly = true)
    public NewsResult find(final NewsId newsId) {
        return newsResultAssembler.assemble(newsFinder.find(newsId));
    }

    @Override
    @Transactional(readOnly = true)
    public PublishedNewsPage findPublished(final NewsLanguage language, final NewsPage page) {
        final List<PublishedNewsResult> items = newsRepository.findPublishedNewestFirst(page)
                .stream()
                .map(news -> newsResultAssembler.assemblePublished(news, language))
                .toList();
        return new PublishedNewsPage(items, page.number(), page.size(), newsRepository.countPublished());
    }

    @Override
    @Transactional(readOnly = true)
    public PublishedNewsResult findPublished(final NewsId newsId, final NewsLanguage language) {
        return newsResultAssembler.assemblePublished(newsFinder.findPublished(newsId), language);
    }
}
