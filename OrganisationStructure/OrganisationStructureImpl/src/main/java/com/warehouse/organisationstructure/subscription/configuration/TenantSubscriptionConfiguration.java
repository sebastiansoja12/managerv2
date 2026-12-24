package com.warehouse.organisationstructure.subscription.configuration;

import tools.jackson.databind.ObjectMapper;
import com.warehouse.auth.PlatformActorService;
import com.warehouse.commonassets.repository.TenantContextProvider;
import com.warehouse.organisationstructure.subscription.application.port.primary.TenantSubscriptionPort;
import com.warehouse.organisationstructure.subscription.application.port.primary.TenantSubscriptionPortImpl;
import com.warehouse.organisationstructure.subscription.application.port.secondary.CurrentTenantServicePort;
import com.warehouse.organisationstructure.subscription.application.port.secondary.TenantServicePort;
import com.warehouse.organisationstructure.subscription.application.port.secondary.TenantSubscriptionRepository;
import com.warehouse.organisationstructure.subscription.application.port.secondary.PlatformActorServicePort;
import com.warehouse.organisationstructure.subscription.domain.enumeration.SubscriptionPlan;
import com.warehouse.organisationstructure.subscription.domain.vo.StarterSubscription;
import com.warehouse.organisationstructure.subscription.infrastructure.adapter.primary.TenantIdPathConverter;
import com.warehouse.organisationstructure.subscription.infrastructure.adapter.primary.TenantSubscriptionServiceAdapter;
import com.warehouse.organisationstructure.subscription.infrastructure.adapter.primary.SubscriptionAccessInterceptor;
import com.warehouse.organisationstructure.subscription.infrastructure.adapter.secondary.CurrentTenantServiceAdapter;
import com.warehouse.organisationstructure.subscription.infrastructure.adapter.secondary.TenantServiceAdapter;
import com.warehouse.organisationstructure.subscription.infrastructure.adapter.secondary.TenantSubscriptionReadRepository;
import com.warehouse.organisationstructure.subscription.infrastructure.adapter.secondary.TenantSubscriptionRepositoryImpl;
import com.warehouse.organisationstructure.subscription.infrastructure.adapter.secondary.PlatformActorServiceAdapter;
import com.warehouse.organisationstructure.api.TenantApiService;
import com.warehouse.organisationstructure.api.TenantSubscriptionApiService;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.Ordered;
import org.springframework.format.FormatterRegistry;
import org.springframework.web.servlet.config.annotation.InterceptorRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

import java.time.Clock;
import java.time.ZoneId;

@Configuration
public class TenantSubscriptionConfiguration {

    @Bean("tenantSubscription.tenantSubscriptionRepository")
    public TenantSubscriptionRepository tenantSubscriptionRepository(
            final TenantSubscriptionReadRepository tenantSubscriptionReadRepository) {
        return new TenantSubscriptionRepositoryImpl(tenantSubscriptionReadRepository, Clock.systemUTC());
    }

    @Bean("tenantSubscription.tenantServicePort")
    public TenantServicePort tenantServicePort(final TenantApiService tenantApiService) {
        return new TenantServiceAdapter(tenantApiService);
    }

    @Bean("tenantSubscription.platformActorServicePort")
    public PlatformActorServicePort platformActorServicePort(final PlatformActorService platformActorService) {
        return new PlatformActorServiceAdapter(platformActorService);
    }

    @Bean("tenantSubscription.currentTenantServicePort")
    public CurrentTenantServicePort currentTenantServicePort(
            final TenantContextProvider tenantContextProvider) {
        return new CurrentTenantServiceAdapter(tenantContextProvider);
    }

    @Bean
    public TenantSubscriptionPort tenantSubscriptionPort(
            final TenantSubscriptionRepository tenantSubscriptionRepository,
            final TenantServicePort tenantServicePort,
            final PlatformActorServicePort platformActorServicePort,
            final CurrentTenantServicePort currentTenantServicePort,
            @Value("${manager.subscription.starter.plan:MINI}") final SubscriptionPlan starterPlan,
            @Value("${manager.subscription.starter.duration-days:30}") final int starterDurationDays,
            @Value("${manager.subscription.time-zone:Europe/Warsaw}") final String subscriptionTimeZone) {
        return new TenantSubscriptionPortImpl(tenantSubscriptionRepository, tenantServicePort,
                platformActorServicePort, currentTenantServicePort,
                new StarterSubscription(starterPlan, starterDurationDays),
                Clock.system(ZoneId.of(subscriptionTimeZone)));
    }

    @Bean
    public TenantSubscriptionApiService tenantSubscriptionApiService(
            final TenantSubscriptionPort tenantSubscriptionPort) {
        return new TenantSubscriptionServiceAdapter(tenantSubscriptionPort);
    }

    @Bean
    public WebMvcConfigurer subscriptionAccessWebMvcConfigurer(final TenantSubscriptionPort tenantSubscriptionPort,
                                                               final ObjectMapper objectMapper) {
        return new WebMvcConfigurer() {
            @Override
            public void addInterceptors(final InterceptorRegistry registry) {
                registry.addInterceptor(new SubscriptionAccessInterceptor(tenantSubscriptionPort, objectMapper))
                        .order(Ordered.HIGHEST_PRECEDENCE + 1);
            }

            @Override
            public void addFormatters(final FormatterRegistry registry) {
                registry.addConverter(new TenantIdPathConverter());
            }
        };
    }
}
