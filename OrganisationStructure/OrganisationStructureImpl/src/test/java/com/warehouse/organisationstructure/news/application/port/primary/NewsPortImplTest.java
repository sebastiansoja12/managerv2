package com.warehouse.organisationstructure.news.application.port.primary;

import com.warehouse.commonassets.identificator.NewsId;
import com.warehouse.organisationstructure.news.application.port.primary.command.CreateNewsCommand;
import com.warehouse.organisationstructure.news.application.port.primary.command.ReviseNewsCommand;
import com.warehouse.organisationstructure.news.application.port.primary.result.PublishedNewsPage;
import com.warehouse.organisationstructure.news.application.port.primary.result.PublishedNewsResult;
import com.warehouse.organisationstructure.news.application.port.secondary.NewsRepository;
import com.warehouse.organisationstructure.news.application.service.NewsFinder;
import com.warehouse.organisationstructure.news.application.service.NewsResultAssembler;
import com.warehouse.organisationstructure.news.domain.NewsFixture;
import com.warehouse.organisationstructure.news.domain.enumeration.NewsLanguage;
import com.warehouse.organisationstructure.news.domain.exception.NewsNotFoundException;
import com.warehouse.organisationstructure.news.domain.model.News;
import com.warehouse.organisationstructure.news.domain.model.NewsFactory;
import com.warehouse.organisationstructure.news.domain.vo.NewsPage;
import org.junit.jupiter.api.Test;

import java.time.Clock;
import java.time.Instant;
import java.time.ZoneOffset;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertThrows;

class NewsPortImplTest {

    private static final Clock CLOCK = Clock.fixed(Instant.parse("2026-12-31T10:00:00Z"), ZoneOffset.UTC);

    private static final NewsPage FIRST_PAGE = new NewsPage(0, 10);

    private final InMemoryNewsRepository repository = new InMemoryNewsRepository();

    private final NewsPort port = new NewsPortImpl(repository, new NewsFinder(repository), new NewsFactory(CLOCK),
            new NewsResultAssembler(), CLOCK);

    @Test
    void shouldShowOnlyPublishedNewsToVisitors() {
        final NewsId published = create("Opublikowana");
        create("Szkic");
        port.publish(published);

        final PublishedNewsPage page = port.findPublished(NewsLanguage.EN, FIRST_PAGE);

        assertThat(page.items()).extracting(PublishedNewsResult::title).containsExactly("Opublikowana EN");
        assertThat(page.totalElements()).isEqualTo(1);
        assertThat(port.findAll()).hasSize(2);
    }

    @Test
    void shouldTreatDraftAsMissingForVisitors() {
        final NewsId draft = create("Szkic");

        assertThrows(NewsNotFoundException.class, () -> port.findPublished(draft, NewsLanguage.PL));

        assertThat(port.find(draft).newsId()).isEqualTo(draft);
    }

    @Test
    void shouldHideWithdrawnNews() {
        final NewsId newsId = create("Aktualność");
        port.publish(newsId);

        port.withdraw(newsId);

        assertThat(port.findPublished(NewsLanguage.PL, FIRST_PAGE).items()).isEmpty();
    }

    @Test
    void shouldShowRevisedTextOfPublishedNews() {
        final NewsId newsId = create("Stary tytuł");
        port.publish(newsId);

        port.revise(new ReviseNewsCommand(newsId, NewsFixture.complete("Nowy tytuł")));

        assertThat(port.findPublished(newsId, NewsLanguage.DE).title()).isEqualTo("Nowy tytuł DE");
    }

    @Test
    void shouldDeleteNews() {
        final NewsId newsId = create("Aktualność");

        port.delete(newsId);

        assertThat(port.findAll()).isEmpty();
    }

    @Test
    void shouldFailForUnknownNews() {
        final NewsId unknown = NewsId.of(5L);
        final ReviseNewsCommand command = new ReviseNewsCommand(unknown, NewsFixture.complete("x"));

        assertThrows(NewsNotFoundException.class, () -> port.revise(command));
        assertThrows(NewsNotFoundException.class, () -> port.publish(unknown));
        assertThrows(NewsNotFoundException.class, () -> port.delete(unknown));
    }

    @Test
    void shouldRejectInvalidPage() {
        assertThrows(IllegalArgumentException.class, () -> new NewsPage(-1, 10));
        assertThrows(IllegalArgumentException.class, () -> new NewsPage(0, 0));
        assertThrows(IllegalArgumentException.class, () -> new NewsPage(0, 51));
    }

    private NewsId create(final String title) {
        return port.create(new CreateNewsCommand(NewsFixture.complete(title)));
    }

    private static final class InMemoryNewsRepository implements NewsRepository {

        private final Map<NewsId, News> news = new LinkedHashMap<>();

        @Override
        public void save(final News saved) {
            news.put(saved.newsId(), saved);
        }

        @Override
        public void delete(final NewsId newsId) {
            news.remove(newsId);
        }

        @Override
        public Optional<News> findById(final NewsId newsId) {
            return Optional.ofNullable(news.get(newsId));
        }

        @Override
        public List<News> findAllNewestFirst() {
            return news.values().stream().sorted(Comparator.comparing(News::createdAt).reversed()).toList();
        }

        @Override
        public List<News> findPublishedNewestFirst(final NewsPage page) {
            return news.values()
                    .stream()
                    .filter(News::isPublished)
                    .sorted(Comparator.comparing(News::publishedAt).reversed())
                    .skip((long) page.number() * page.size())
                    .limit(page.size())
                    .toList();
        }

        @Override
        public long countPublished() {
            return news.values().stream().filter(News::isPublished).count();
        }
    }
}
