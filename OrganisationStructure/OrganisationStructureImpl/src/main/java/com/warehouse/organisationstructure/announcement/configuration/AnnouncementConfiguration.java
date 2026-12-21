package com.warehouse.organisationstructure.announcement.configuration;

import com.warehouse.auth.CurrentUserApiService;
import com.warehouse.auth.PlatformActorService;
import com.warehouse.organisationstructure.announcement.application.port.primary.AnnouncementPort;
import com.warehouse.organisationstructure.announcement.application.port.primary.AnnouncementPortImpl;
import com.warehouse.organisationstructure.announcement.application.port.secondary.AnnouncementAudienceServicePort;
import com.warehouse.organisationstructure.announcement.application.port.secondary.AnnouncementRepository;
import com.warehouse.organisationstructure.announcement.application.service.AnnouncementResultAssembler;
import com.warehouse.organisationstructure.announcement.application.service.AnnouncementService;
import com.warehouse.organisationstructure.announcement.application.service.AnnouncementServiceImpl;
import com.warehouse.organisationstructure.announcement.domain.model.AnnouncementFactory;
import com.warehouse.organisationstructure.announcement.infrastructure.adapter.primary.AnnouncementIdPathConverter;
import com.warehouse.organisationstructure.announcement.infrastructure.adapter.secondary.AnnouncementAudienceServiceAdapter;
import com.warehouse.organisationstructure.announcement.infrastructure.adapter.secondary.AnnouncementReadRepository;
import com.warehouse.organisationstructure.announcement.infrastructure.adapter.secondary.AnnouncementRepositoryImpl;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.format.FormatterRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

import java.time.Clock;

@Configuration
public class AnnouncementConfiguration {

    @Bean
    public AnnouncementRepository announcementRepository(final AnnouncementReadRepository announcementReadRepository) {
        return new AnnouncementRepositoryImpl(announcementReadRepository);
    }

    @Bean("organisationstructure.announcementAudienceServicePort")
    public AnnouncementAudienceServicePort announcementAudienceServicePort(
            final PlatformActorService platformActorService,
            final CurrentUserApiService currentUserApiService) {
        return new AnnouncementAudienceServiceAdapter(platformActorService, currentUserApiService);
    }

    @Bean
    public AnnouncementService announcementService(final AnnouncementRepository announcementRepository) {
        return new AnnouncementServiceImpl(announcementRepository, Clock.systemUTC());
    }

    @Bean
    public AnnouncementPort announcementPort(final AnnouncementService announcementService,
                                             final AnnouncementAudienceServicePort announcementAudienceServicePort) {
        return new AnnouncementPortImpl(announcementService, new AnnouncementFactory(Clock.systemUTC()),
                announcementAudienceServicePort, new AnnouncementResultAssembler(Clock.systemUTC()));
    }

    @Bean
    public WebMvcConfigurer announcementWebMvcConfigurer() {
        return new WebMvcConfigurer() {
            @Override
            public void addFormatters(final FormatterRegistry registry) {
                registry.addConverter(new AnnouncementIdPathConverter());
            }
        };
    }
}
