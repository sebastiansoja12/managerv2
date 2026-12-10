package com.warehouse.returntoken.configuration;

import java.time.Clock;
import java.time.Duration;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import com.warehouse.eventoutbox.infrastructure.adapter.secondary.SpringDomainEventPublisher;
import com.warehouse.returntoken.application.port.primary.ReturnTokenPort;
import com.warehouse.returntoken.application.port.primary.ReturnTokenPortImpl;
import com.warehouse.returntoken.application.port.secondary.ReturnTokenLookupFailureRepository;
import com.warehouse.returntoken.application.port.secondary.ReturnTokenRepository;
import com.warehouse.returntoken.application.service.ReturnTokenService;
import com.warehouse.returntoken.domain.service.ReturnTokenCodeGenerator;
import com.warehouse.returntoken.domain.service.ReturnTokenCodeHasher;
import com.warehouse.returntoken.domain.model.ReturnTokenFactory;
import com.warehouse.returntoken.domain.vo.ReturnTokenLookupPolicy;
import com.warehouse.returntoken.infrastructure.adapter.secondary.ReturnTokenLookupFailureReadRepository;
import com.warehouse.returntoken.infrastructure.adapter.secondary.ReturnTokenLookupFailureRepositoryImpl;
import com.warehouse.returntoken.infrastructure.adapter.secondary.ReturnTokenReadRepository;
import com.warehouse.returntoken.infrastructure.adapter.secondary.ReturnTokenRepositoryImpl;
import com.warehouse.returntoken.infrastructure.adapter.secondary.mapper.ReturnTokenPersistenceMapper;
import com.warehouse.returntoken.infrastructure.adapter.secondary.security.HmacReturnTokenCodeHasher;

@Configuration
public class ReturnTokenConfiguration {

    private static final Clock RETURN_TOKEN_CLOCK = Clock.systemUTC();

    @Bean
    public ReturnTokenCodeHasher returnTokenCodeHasher(@Value("${returntoken.code-secret}") final String codeSecret) {
        return new HmacReturnTokenCodeHasher(codeSecret);
    }

    @Bean
    public ReturnTokenService returnTokenService(final ReturnTokenRepository returnTokenRepository,
                                                 final ReturnTokenCodeHasher returnTokenCodeHasher,
                                                 final ApplicationEventPublisher applicationEventPublisher,
                                                 @Value("${returntoken.lifetime:PT200H}") final Duration lifetime,
                                                 @Value("${returntoken.max-failed-attempts:5}") final int maxFailedAttempts,
                                                 final ReturnTokenLookupFailureRepository lookupFailureRepository,
                                                 @Value("${returntoken.lookup.max-failures:5}") final int lookupMaxFailures,
                                                 @Value("${returntoken.lookup.window:PT15M}") final Duration lookupWindow) {
        final ReturnTokenFactory returnTokenFactory = new ReturnTokenFactory(RETURN_TOKEN_CLOCK, lifetime,
                new ReturnTokenCodeGenerator(), returnTokenCodeHasher);
        return new ReturnTokenService(returnTokenRepository, returnTokenFactory, returnTokenCodeHasher,
                new SpringDomainEventPublisher(applicationEventPublisher), RETURN_TOKEN_CLOCK, maxFailedAttempts,
                lookupFailureRepository, new ReturnTokenLookupPolicy(lookupMaxFailures, lookupWindow));
    }

    @Bean
    public ReturnTokenPort returnTokenPort(final ReturnTokenService returnTokenService) {
        return new ReturnTokenPortImpl(returnTokenService);
    }

    @Bean
    public ReturnTokenPersistenceMapper returnTokenPersistenceMapper() {
        return new ReturnTokenPersistenceMapper();
    }

    @Bean
    public ReturnTokenLookupFailureRepository returnTokenLookupFailureRepository(
            final ReturnTokenLookupFailureReadRepository repository) {
        return new ReturnTokenLookupFailureRepositoryImpl(repository);
    }

    @Bean
    public ReturnTokenRepository returnTokenRepository(final ReturnTokenReadRepository repository,
                                                       final ReturnTokenPersistenceMapper returnTokenPersistenceMapper) {
        return new ReturnTokenRepositoryImpl(repository, returnTokenPersistenceMapper);
    }
}
