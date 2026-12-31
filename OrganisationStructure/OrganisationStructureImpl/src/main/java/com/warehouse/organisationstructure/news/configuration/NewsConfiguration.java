package com.warehouse.organisationstructure.news.configuration;

import com.warehouse.organisationstructure.news.application.port.primary.NewsPort;
import com.warehouse.organisationstructure.news.application.port.primary.NewsPortImpl;
import com.warehouse.organisationstructure.news.application.port.secondary.NewsRepository;
import com.warehouse.organisationstructure.news.application.service.NewsFinder;
import com.warehouse.organisationstructure.news.application.service.NewsResultAssembler;
import com.warehouse.organisationstructure.news.domain.model.NewsFactory;
import com.warehouse.organisationstructure.news.infrastructure.adapter.primary.NewsIdPathConverter;
import com.warehouse.organisationstructure.news.infrastructure.adapter.secondary.NewsReadRepository;
import com.warehouse.organisationstructure.news.infrastructure.adapter.secondary.NewsRepositoryImpl;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.format.FormatterRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

import java.time.Clock;

@Configuration
public class NewsConfiguration {

    @Bean
    public NewsRepository newsRepository(final NewsReadRepository newsReadRepository) {
        return new NewsRepositoryImpl(newsReadRepository);
    }

    @Bean
    public NewsPort newsPort(final NewsRepository newsRepository) {
        return new NewsPortImpl(newsRepository, new NewsFinder(newsRepository), new NewsFactory(Clock.systemUTC()),
                new NewsResultAssembler(), Clock.systemUTC());
    }

    @Bean
    public WebMvcConfigurer newsWebMvcConfigurer() {
        return new WebMvcConfigurer() {
            @Override
            public void addFormatters(final FormatterRegistry registry) {
                registry.addConverter(new NewsIdPathConverter());
            }
        };
    }
}
