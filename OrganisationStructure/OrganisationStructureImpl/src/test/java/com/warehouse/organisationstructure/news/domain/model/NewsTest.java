package com.warehouse.organisationstructure.news.domain.model;

import com.warehouse.organisationstructure.news.domain.NewsFixture;
import com.warehouse.organisationstructure.news.domain.enumeration.NewsLanguage;
import com.warehouse.organisationstructure.news.domain.enumeration.NewsStatus;
import com.warehouse.organisationstructure.news.domain.exception.NewsIncompleteException;
import com.warehouse.organisationstructure.news.domain.vo.NewsTranslation;
import org.junit.jupiter.api.Test;

import java.time.Clock;
import java.time.Instant;
import java.time.ZoneOffset;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertThrows;

class NewsTest {

    private static final Instant NOW = Instant.parse("2026-12-31T10:00:00Z");

    private static final Instant LATER = NOW.plusSeconds(60);

    private final NewsFactory factory = new NewsFactory(Clock.fixed(NOW, ZoneOffset.UTC));

    @Test
    void shouldStartAsDraft() {
        final News news = factory.create(NewsFixture.withoutGerman("Start"));

        assertThat(news.status()).isEqualTo(NewsStatus.DRAFT);
        assertThat(news.publishedAt()).isNull();
    }

    @Test
    void shouldPublishWhenEveryLanguageIsComplete() {
        final News news = factory.create(NewsFixture.complete("Start"));

        news.publish(LATER);

        assertThat(news.isPublished()).isTrue();
        assertThat(news.publishedAt()).isEqualTo(LATER);
    }

    @Test
    void shouldRefuseToPublishWhenLanguageIsMissing() {
        final News news = factory.create(NewsFixture.withoutGerman("Start"));

        assertThrows(NewsIncompleteException.class, () -> news.publish(LATER));

        assertThat(news.isPublished()).isFalse();
    }

    @Test
    void shouldKeepPublicationDateWhenPublishedAgain() {
        final News news = factory.create(NewsFixture.complete("Start"));
        news.publish(NOW);

        news.publish(LATER);

        assertThat(news.publishedAt()).isEqualTo(NOW);
    }

    @Test
    void shouldReturnToDraftWhenWithdrawn() {
        final News news = factory.create(NewsFixture.complete("Start"));
        news.publish(NOW);

        news.withdraw(LATER);

        assertThat(news.status()).isEqualTo(NewsStatus.DRAFT);
        assertThat(news.publishedAt()).isNull();
    }

    @Test
    void shouldKeepPublishedTextWhenRevisionIsIncomplete() {
        final News news = factory.create(NewsFixture.complete("Start"));
        news.publish(NOW);

        assertThrows(NewsIncompleteException.class, () -> news.revise(NewsFixture.withoutGerman("Zmiana"), LATER));

        assertThat(news.translations().in(NewsLanguage.PL).title()).isEqualTo("Start PL");
    }

    @Test
    void shouldRejectTooLongTexts() {
        final String longTitle = "x".repeat(201);
        final String longBody = "x".repeat(5001);

        assertThrows(IllegalArgumentException.class, () -> new NewsTranslation(longTitle, "Treść"));
        assertThrows(IllegalArgumentException.class, () -> new NewsTranslation("Tytuł", longBody));
    }
}
