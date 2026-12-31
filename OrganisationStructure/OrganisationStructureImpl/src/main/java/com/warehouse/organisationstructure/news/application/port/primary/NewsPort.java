package com.warehouse.organisationstructure.news.application.port.primary;

import com.warehouse.commonassets.identificator.NewsId;
import com.warehouse.organisationstructure.news.application.port.primary.command.CreateNewsCommand;
import com.warehouse.organisationstructure.news.application.port.primary.command.ReviseNewsCommand;
import com.warehouse.organisationstructure.news.application.port.primary.result.NewsResult;
import com.warehouse.organisationstructure.news.application.port.primary.result.PublishedNewsPage;
import com.warehouse.organisationstructure.news.application.port.primary.result.PublishedNewsResult;
import com.warehouse.organisationstructure.news.domain.enumeration.NewsLanguage;
import com.warehouse.organisationstructure.news.domain.vo.NewsPage;

import java.util.List;

public interface NewsPort {

    NewsId create(final CreateNewsCommand command);

    void revise(final ReviseNewsCommand command);

    void publish(final NewsId newsId);

    void withdraw(final NewsId newsId);

    void delete(final NewsId newsId);

    List<NewsResult> findAll();

    NewsResult find(final NewsId newsId);

    PublishedNewsPage findPublished(final NewsLanguage language, final NewsPage page);

    PublishedNewsResult findPublished(final NewsId newsId, final NewsLanguage language);
}
