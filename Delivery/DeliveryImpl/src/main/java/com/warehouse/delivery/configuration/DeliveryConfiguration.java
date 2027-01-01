package com.warehouse.delivery.configuration;

import com.warehouse.delivery.application.port.primary.DeliverySignaturePort;
import com.warehouse.delivery.application.port.primary.DeliverySignaturePortImpl;
import com.warehouse.delivery.infrastructure.adapter.primary.mapper.DeliveryHistoryEventMapper;
import com.warehouse.delivery.infrastructure.adapter.primary.mapper.DeliveryReadModelEventMapper;
import com.warehouse.delivery.infrastructure.adapter.primary.mapper.DeliveryTargetEventMapper;
import com.warehouse.delivery.infrastructure.adapter.primary.kafka.DeliveryHistoryEventListener;
import com.warehouse.delivery.infrastructure.adapter.primary.kafka.DeliveryReadModelEventListener;
import com.warehouse.delivery.infrastructure.adapter.primary.kafka.DeliveryTargetEventListener;
import jakarta.persistence.EntityManager;
import com.warehouse.delivery.application.listener.DeliveryRelationListener;
import com.warehouse.delivery.application.port.primary.DeliveryHistoryPort;
import com.warehouse.delivery.application.port.primary.DeliveryHistoryPortImpl;
import com.warehouse.delivery.application.port.primary.DeliveryReadModelPort;
import com.warehouse.delivery.application.port.primary.DeliveryReadModelPortImpl;
import com.warehouse.delivery.infrastructure.adapter.secondary.DeliveryHistoryRepositoryImpl;
import com.warehouse.delivery.infrastructure.adapter.secondary.DeliveryReadModelRepositoryImpl;
import com.warehouse.delivery.infrastructure.adapter.secondary.DeliverySignatureReadRepository;
import com.warehouse.delivery.infrastructure.adapter.secondary.SignatureRepositoryImpl;
import com.warehouse.delivery.infrastructure.adapter.secondary.entity.DeliveryHistoryEntity;
import com.warehouse.delivery.infrastructure.adapter.secondary.entity.DeliveryReadEntity;
import com.warehouse.delivery.infrastructure.adapter.secondary.mapper.DeliveryHistoryEntityMapper;
import com.warehouse.delivery.infrastructure.adapter.secondary.mapper.DeliveryReadModelMapper;
import java.time.Clock;
import com.warehouse.commonassets.context.TenantContext;

import com.warehouse.commonassets.repository.BaseRepository;
import com.warehouse.commonassets.repository.TenantContextProvider;
import com.warehouse.delivery.api.DeliveryApiService;
import com.warehouse.delivery.api.DeliveryReadModelRebuildApiService;
import com.warehouse.delivery.api.McpDeliveryApiService;
import com.warehouse.delivery.application.port.primary.DeliveryConsolidationPort;
import com.warehouse.delivery.application.port.primary.DeliveryConsolidationPortImpl;
import com.warehouse.delivery.application.port.primary.DeliveryPort;
import com.warehouse.delivery.application.port.primary.DeliveryPortImpl;
import com.warehouse.delivery.application.port.secondary.DeliveryEventDataMapperPort;
import com.warehouse.delivery.application.port.secondary.DeliveryRepository;
import com.warehouse.delivery.application.service.DeliveryChangeService;
import com.warehouse.delivery.application.service.DeliveryFinder;
import com.warehouse.delivery.application.service.DeliveryRelationService;
import com.warehouse.delivery.domain.model.DeliveryFactory;
import com.warehouse.delivery.infrastructure.adapter.primary.DeliveryApiServiceAdapter;
import com.warehouse.delivery.infrastructure.adapter.primary.DeliveryReadModelRebuildApiServiceAdapter;
import com.warehouse.delivery.infrastructure.adapter.primary.McpDeliveryApiServiceAdapter;
import com.warehouse.delivery.infrastructure.adapter.primary.mapper.DeliveryApiDtoMapper;
import com.warehouse.delivery.infrastructure.adapter.primary.mapper.DeliveryApiRequestMapper;
import com.warehouse.delivery.infrastructure.adapter.primary.mapper.DeliveryApiResponseMapper;
import com.warehouse.delivery.infrastructure.adapter.secondary.DeliveryRelationRepositoryImpl;
import com.warehouse.delivery.infrastructure.adapter.secondary.DeliveryRepositoryImpl;
import com.warehouse.delivery.infrastructure.adapter.secondary.entity.DeliveryRelationEntity;
import com.warehouse.delivery.infrastructure.adapter.secondary.entity.DeliveryEntity;
import com.warehouse.delivery.infrastructure.adapter.secondary.mapper.DeliveryRelationEntityMapper;
import com.warehouse.delivery.infrastructure.adapter.secondary.mapper.DeliveryEntityMapper;
import com.warehouse.delivery.infrastructure.adapter.secondary.mapper.DeliveryEventDataMapper;
import com.warehouse.eventoutbox.application.port.secondary.DomainEventPublisher;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration("delivery.deliveryConfiguration")
public class DeliveryConfiguration {

    @Bean("delivery.deliveryPort")
    public DeliveryPort deliveryPort(final DeliveryFinder deliveryFinder,
                                     final DeliveryChangeService deliveryChangeService,
                                     final DeliveryRelationService deliveryRelationService) {
        return new DeliveryPortImpl(new DeliveryFactory(Clock.systemDefaultZone()), deliveryFinder,
                deliveryChangeService, deliveryRelationService);
    }

    @Bean
    public DeliveryConsolidationPort deliveryConsolidationPort(final DeliveryFinder deliveryFinder,
                                                               final DeliveryChangeService deliveryChangeService,
                                                               final DomainEventPublisher domainEventPublisher) {
        final Clock clock = Clock.systemDefaultZone();
        return new DeliveryConsolidationPortImpl(new DeliveryFactory(clock), deliveryFinder, deliveryChangeService,
                domainEventPublisher, clock);
    }

    @Bean
    public DeliveryRelationListener deliveryRelationListener(final DeliveryRelationService deliveryRelationService) {
        return new DeliveryRelationListener(deliveryRelationService);
    }

    @Bean
    public DeliveryRelationService deliveryRelationService(final BaseRepository<DeliveryRelationEntity> repository) {
        return new DeliveryRelationService(new DeliveryRelationRepositoryImpl(repository,
                new DeliveryRelationEntityMapper()));
    }

    @Bean
    public BaseRepository<DeliveryRelationEntity> deliveryRelationEntityRepository(final EntityManager entityManager,
                                   final TenantContextProvider tenantContextProvider) {
        return new BaseRepository<>(entityManager, tenantContextProvider);
    }

    @Bean("delivery.deliveryFinder")
    public DeliveryFinder deliveryFinder(final DeliveryRepository deliveryRepository) {
        return new DeliveryFinder(deliveryRepository);
    }

    @Bean("delivery.deliveryChangeService")
    public DeliveryChangeService deliveryChangeService(final DeliveryFinder deliveryFinder,
                                                       final DeliveryRepository deliveryRepository,
                                                       final DomainEventPublisher domainEventPublisher) {
        return new DeliveryChangeService(deliveryFinder, deliveryRepository, domainEventPublisher);
    }

    @Bean("delivery.deliveryEntityRepository")
    public BaseRepository<DeliveryEntity> deliveryEntityRepository(final EntityManager entityManager,
                                   final TenantContextProvider tenantContextProvider) {
        return new BaseRepository<>(entityManager, tenantContextProvider);
    }

    @Bean("delivery.deliveryHistoryEntityRepository")
    public BaseRepository<DeliveryHistoryEntity> deliveryHistoryEntityRepository(final EntityManager entityManager,
                                   final TenantContextProvider tenantContextProvider) {
        return new BaseRepository<>(entityManager, tenantContextProvider);
    }

    @Bean("delivery.deliveryReadEntityRepository")
    public BaseRepository<DeliveryReadEntity> deliveryReadEntityRepository(final EntityManager entityManager,
                                   final TenantContextProvider tenantContextProvider) {
        return new BaseRepository<>(entityManager, tenantContextProvider);
    }

    @Bean("delivery.deliveryRepository")
    public DeliveryRepository deliveryRepository(final BaseRepository<DeliveryEntity> repository) {
        return new DeliveryRepositoryImpl(repository, new DeliveryEntityMapper());
    }

    @Bean("delivery.deliveryHistoryPort")
    public DeliveryHistoryPort deliveryHistoryPort(final DeliveryFinder deliveryFinder,
                                                   final BaseRepository<DeliveryHistoryEntity> repository) {
        return new DeliveryHistoryPortImpl(deliveryFinder, new DeliveryHistoryRepositoryImpl(repository,
                new DeliveryHistoryEntityMapper()));
    }

    @Bean
    public DeliverySignaturePort deliverySignaturePort(final DeliveryFinder deliveryFinder,
                                                       final DeliverySignatureReadRepository repository) {
        return new DeliverySignaturePortImpl(deliveryFinder, new SignatureRepositoryImpl(repository));
    }

    @Bean("delivery.deliveryReadModelPort")
    public DeliveryReadModelPort deliveryReadModelPort(final DeliveryRepository deliveryRepository,
                                                       final BaseRepository<DeliveryReadEntity> repository,
                                                       final DomainEventPublisher domainEventPublisher) {
        return new DeliveryReadModelPortImpl(deliveryRepository, new DeliveryReadModelRepositoryImpl(repository,
                new DeliveryReadModelMapper()), domainEventPublisher, Clock.systemDefaultZone());
    }

    @Bean("delivery.deliveryHistoryEventListener")
    public DeliveryHistoryEventListener deliveryHistoryEventListener(final DeliveryHistoryPort deliveryHistoryPort) {
        return new DeliveryHistoryEventListener(deliveryHistoryPort, new DeliveryHistoryEventMapper());
    }

    @Bean("delivery.deliveryReadModelEventListener")
    public DeliveryReadModelEventListener deliveryReadModelEventListener(
            final DeliveryReadModelPort deliveryReadModelPort) {
        return new DeliveryReadModelEventListener(deliveryReadModelPort, new DeliveryReadModelEventMapper());
    }

    @Bean("delivery.deliveryEventDataMapper")
    public DeliveryEventDataMapperPort deliveryEventDataMapper() {
        return new DeliveryEventDataMapper();
    }

    @Bean
    public DeliveryApiRequestMapper deliveryApiRequestMapper() {
        return new DeliveryApiRequestMapper();
    }

    @Bean
    public DeliveryApiResponseMapper deliveryApiResponseMapper() {
        return new DeliveryApiResponseMapper();
    }

    @Bean
    public DeliveryTargetEventListener deliveryTargetEventListener(
            final DeliveryPort deliveryPort, final DeliveryConsolidationPort deliveryConsolidationPort) {
        return new DeliveryTargetEventListener(deliveryPort, deliveryConsolidationPort,
                new DeliveryTargetEventMapper());
    }

    @Bean("delivery.deliveryApiService")
    public DeliveryApiService deliveryApiService(final DeliveryPort deliveryPort,
                                                 final DeliverySignaturePort deliverySignaturePort) {
        return new DeliveryApiServiceAdapter(deliveryPort, deliverySignaturePort, new DeliveryApiDtoMapper());
    }

    @Bean("delivery.mcpDeliveryApiService")
    public McpDeliveryApiService mcpDeliveryApiService(final DeliveryPort deliveryPort) {
        return new McpDeliveryApiServiceAdapter(deliveryPort, new DeliveryApiDtoMapper());
    }

    @Bean("delivery.deliveryReadModelRebuildApiService")
    public DeliveryReadModelRebuildApiService deliveryReadModelRebuildApiService(
            final DeliveryReadModelPort deliveryReadModelPort, final TenantContext tenantContext) {
        return new DeliveryReadModelRebuildApiServiceAdapter(deliveryReadModelPort, tenantContext);
    }
}
