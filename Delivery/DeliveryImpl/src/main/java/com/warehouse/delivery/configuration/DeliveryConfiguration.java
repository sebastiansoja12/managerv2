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
import com.warehouse.delivery.application.listener.CourierIntakeListener;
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
import com.warehouse.delivery.api.CourierAssignmentApiService;
import com.warehouse.delivery.api.CourierWorkApiService;
import com.warehouse.delivery.api.DeliveryApiService;
import com.warehouse.delivery.api.DeliveryReadModelRebuildApiService;
import com.warehouse.delivery.api.DepartmentWorkloadApiService;
import com.warehouse.delivery.api.McpDeliveryApiService;
import com.warehouse.delivery.application.port.primary.CourierAssignmentPort;
import com.warehouse.delivery.application.port.primary.CourierAssignmentPortImpl;
import com.warehouse.delivery.application.port.primary.CourierIntakePort;
import com.warehouse.delivery.application.port.primary.CourierIntakePortImpl;
import com.warehouse.delivery.application.port.primary.CourierWorkPort;
import com.warehouse.delivery.application.port.primary.CourierWorkPortImpl;
import com.warehouse.delivery.application.port.primary.DeliveryConsolidationPort;
import com.warehouse.delivery.application.port.primary.DeliveryConsolidationPortImpl;
import com.warehouse.delivery.application.port.primary.DeliveryPort;
import com.warehouse.delivery.application.port.primary.DeliveryPortImpl;
import com.warehouse.delivery.application.port.primary.DepartmentWorkloadPort;
import com.warehouse.delivery.application.port.primary.DepartmentWorkloadPortImpl;
import com.warehouse.delivery.application.port.secondary.DeliveryEventDataMapperPort;
import com.warehouse.delivery.application.port.secondary.DeliveryReadModelRepository;
import com.warehouse.delivery.application.port.secondary.DeliveryRepository;
import com.warehouse.delivery.application.service.CourierWorkCalculator;
import com.warehouse.delivery.application.service.DeliveryChangeService;
import com.warehouse.delivery.application.service.DeliveryFinder;
import com.warehouse.delivery.application.service.DeliveryRelationService;
import com.warehouse.delivery.domain.model.DeliveryFactory;
import com.warehouse.delivery.infrastructure.adapter.primary.CourierAssignmentApiServiceAdapter;
import com.warehouse.delivery.infrastructure.adapter.primary.CourierWorkApiServiceAdapter;
import com.warehouse.delivery.infrastructure.adapter.primary.DeliveryApiServiceAdapter;
import com.warehouse.delivery.infrastructure.adapter.primary.DeliveryReadModelRebuildApiServiceAdapter;
import com.warehouse.delivery.infrastructure.adapter.primary.DepartmentWorkloadApiServiceAdapter;
import com.warehouse.delivery.infrastructure.adapter.primary.McpDeliveryApiServiceAdapter;
import com.warehouse.delivery.infrastructure.adapter.primary.mapper.CourierAssignmentDtoMapper;
import com.warehouse.delivery.infrastructure.adapter.primary.mapper.CourierWorkDtoMapper;
import com.warehouse.delivery.infrastructure.adapter.primary.mapper.DeliveryApiDtoMapper;
import com.warehouse.delivery.infrastructure.adapter.primary.mapper.DeliveryApiRequestMapper;
import com.warehouse.delivery.infrastructure.adapter.primary.mapper.DeliveryApiResponseMapper;
import com.warehouse.delivery.infrastructure.adapter.secondary.CourierIntakeRepositoryImpl;
import com.warehouse.delivery.infrastructure.adapter.secondary.DeliveryRelationRepositoryImpl;
import com.warehouse.delivery.infrastructure.adapter.secondary.DeliveryRepositoryImpl;
import com.warehouse.delivery.infrastructure.adapter.secondary.entity.CourierIntakeEntity;
import com.warehouse.delivery.infrastructure.adapter.secondary.entity.DeliveryRelationEntity;
import com.warehouse.delivery.infrastructure.adapter.secondary.entity.DeliveryEntity;
import com.warehouse.delivery.infrastructure.adapter.secondary.mapper.CourierIntakeEntityMapper;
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
        return new DeliveryConsolidationPortImpl(new DeliveryFactory(Clock.systemDefaultZone()), deliveryFinder,
                deliveryChangeService, domainEventPublisher);
    }

    @Bean
    public CourierIntakeListener courierIntakeListener(final CourierIntakePort courierIntakePort) {
        return new CourierIntakeListener(courierIntakePort);
    }

    @Bean
    public CourierIntakePort courierIntakePort(final BaseRepository<CourierIntakeEntity> repository) {
        return new CourierIntakePortImpl(new CourierIntakeRepositoryImpl(repository,
                new CourierIntakeEntityMapper()));
    }

    @Bean
    public BaseRepository<CourierIntakeEntity> courierIntakeEntityRepository(final EntityManager entityManager,
                                   final TenantContextProvider tenantContextProvider) {
        return new BaseRepository<>(entityManager, tenantContextProvider);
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
    public DeliveryHistoryPort deliveryHistoryPort(final BaseRepository<DeliveryHistoryEntity> repository) {
        return new DeliveryHistoryPortImpl(new DeliveryHistoryRepositoryImpl(repository,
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

    @Bean("delivery.courierAssignmentPort")
    public CourierAssignmentPort courierAssignmentPort(final DeliveryFinder deliveryFinder,
                                                       final DeliveryRepository deliveryRepository,
                                                       final DomainEventPublisher domainEventPublisher) {
        return new CourierAssignmentPortImpl(deliveryFinder, deliveryRepository, domainEventPublisher,
                Clock.systemDefaultZone());
    }

    @Bean("delivery.courierWorkPort")
    public CourierWorkPort courierWorkPort(final BaseRepository<DeliveryReadEntity> repository,
                                           final DeliveryFinder deliveryFinder,
                                           final DeliveryChangeService deliveryChangeService) {
        final DeliveryReadModelRepository deliveryReadModelRepository = new DeliveryReadModelRepositoryImpl(
                repository, new DeliveryReadModelMapper());
        return new CourierWorkPortImpl(deliveryReadModelRepository,
                new CourierWorkCalculator(deliveryReadModelRepository), deliveryFinder, deliveryChangeService);
    }

    @Bean("delivery.departmentWorkloadPort")
    public DepartmentWorkloadPort departmentWorkloadPort(final DeliveryRepository deliveryRepository,
                                                         final DeliveryChangeService deliveryChangeService) {
        return new DepartmentWorkloadPortImpl(deliveryRepository, deliveryChangeService, Clock.systemDefaultZone());
    }

    @Bean("delivery.courierAssignmentApiService")
    public CourierAssignmentApiService courierAssignmentApiService(
            final CourierAssignmentPort courierAssignmentPort) {
        return new CourierAssignmentApiServiceAdapter(courierAssignmentPort, new CourierAssignmentDtoMapper());
    }

    @Bean("delivery.courierWorkApiService")
    public CourierWorkApiService courierWorkApiService(final CourierWorkPort courierWorkPort) {
        return new CourierWorkApiServiceAdapter(courierWorkPort, new CourierWorkDtoMapper(),
                new DeliveryApiDtoMapper());
    }

    @Bean("delivery.departmentWorkloadApiService")
    public DepartmentWorkloadApiService departmentWorkloadApiService(
            final DepartmentWorkloadPort departmentWorkloadPort) {
        return new DepartmentWorkloadApiServiceAdapter(departmentWorkloadPort);
    }
}
