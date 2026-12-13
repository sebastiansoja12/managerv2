package com.warehouse.handovertoken.configuration;

import java.time.Clock;
import java.time.Duration;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import com.warehouse.eventoutbox.infrastructure.adapter.secondary.SpringDomainEventPublisher;
import com.warehouse.handovertoken.application.port.primary.HandoverTokenPort;
import com.warehouse.handovertoken.application.port.primary.HandoverTokenPortImpl;
import com.warehouse.handovertoken.application.port.secondary.HandoverTokenRepository;
import com.warehouse.handovertoken.application.service.HandoverTokenService;
import com.warehouse.handovertoken.domain.model.HandoverTokenFactory;
import com.warehouse.handovertoken.domain.service.HandoverTokenCodeGenerator;
import com.warehouse.handovertoken.domain.service.HandoverTokenCodeHasher;
import com.warehouse.handovertoken.infrastructure.adapter.secondary.HandoverTokenReadRepository;
import com.warehouse.handovertoken.infrastructure.adapter.secondary.HandoverTokenRepositoryImpl;
import com.warehouse.handovertoken.infrastructure.adapter.secondary.mapper.HandoverTokenPersistenceMapper;
import com.warehouse.handovertoken.infrastructure.adapter.secondary.security.HmacHandoverTokenCodeHasher;

@Configuration
public class HandoverTokenConfiguration {

    private static final Clock HANDOVER_TOKEN_CLOCK = Clock.systemUTC();

    @Bean
    public HandoverTokenCodeHasher handoverTokenCodeHasher(
            @Value("${handovertoken.code-secret}") final String codeSecret) {
        return new HmacHandoverTokenCodeHasher(codeSecret);
    }

    @Bean
    public HandoverTokenService handoverTokenService(final HandoverTokenRepository handoverTokenRepository,
                                                     final HandoverTokenCodeHasher handoverTokenCodeHasher,
                                                     final ApplicationEventPublisher applicationEventPublisher,
                                                     @Value("${handovertoken.lifetime:PT24H}") final Duration lifetime,
                                                     @Value("${handovertoken.max-failed-attempts:5}")
                                                     final int maxFailedAttempts) {
        final HandoverTokenFactory handoverTokenFactory = new HandoverTokenFactory(HANDOVER_TOKEN_CLOCK, lifetime,
                new HandoverTokenCodeGenerator(), handoverTokenCodeHasher);
        return new HandoverTokenService(handoverTokenRepository, handoverTokenFactory,
                new SpringDomainEventPublisher(applicationEventPublisher), HANDOVER_TOKEN_CLOCK,
                handoverTokenCodeHasher, maxFailedAttempts);
    }

    @Bean
    public HandoverTokenPort handoverTokenPort(final HandoverTokenService handoverTokenService) {
        return new HandoverTokenPortImpl(handoverTokenService);
    }

    @Bean
    public HandoverTokenPersistenceMapper handoverTokenPersistenceMapper() {
        return new HandoverTokenPersistenceMapper();
    }

    @Bean
    public HandoverTokenRepository handoverTokenRepository(final HandoverTokenReadRepository repository,
                                                           final HandoverTokenPersistenceMapper mapper) {
        return new HandoverTokenRepositoryImpl(repository, mapper);
    }
}
