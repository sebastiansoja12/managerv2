package com.warehouse.logisticsdelivery.configuration;

import com.warehouse.commonassets.context.TenantContext;
import com.warehouse.commonassets.repository.BaseRepository;
import com.warehouse.commonassets.repository.TenantContextProvider;
import com.warehouse.eventoutbox.application.port.secondary.DomainEventPublisher;
import com.warehouse.logisticsdelivery.api.DeliveryApiService;
import com.warehouse.logisticsdelivery.api.DeliveryManagementApiService;
import com.warehouse.logisticsdelivery.api.DeliveryReadModelRebuildApiService;
import com.warehouse.logisticsdelivery.application.port.primary.*;
import com.warehouse.logisticsdelivery.application.port.secondary.*;
import com.warehouse.logisticsdelivery.application.service.*;
import com.warehouse.logisticsdelivery.application.service.status.*;
import com.warehouse.logisticsdelivery.domain.service.DepartmentCapacityBalancer;
import com.warehouse.logisticsdelivery.infrastructure.adapter.primary.DeliveryApiServiceAdapter;
import com.warehouse.logisticsdelivery.infrastructure.adapter.primary.DeliveryDepartmentLifecycleParticipant;
import com.warehouse.logisticsdelivery.infrastructure.adapter.primary.DeliveryManagementApiServiceAdapter;
import com.warehouse.logisticsdelivery.infrastructure.adapter.primary.DeliveryReadModelRebuildApiServiceAdapter;
import com.warehouse.logisticsdelivery.infrastructure.adapter.primary.mapper.CourierWorkApiMapper;
import com.warehouse.logisticsdelivery.infrastructure.adapter.primary.mapper.DeliveryApiMapper;
import com.warehouse.logisticsdelivery.infrastructure.adapter.primary.mapper.DeliveryReadModelResponseMapper;
import com.warehouse.logisticsdelivery.infrastructure.adapter.primary.mapper.DeliveryRequestMapper;
import com.warehouse.logisticsdelivery.infrastructure.adapter.primary.mapper.DeliveryResponseMapper;
import com.warehouse.logisticsdelivery.infrastructure.adapter.primary.validator.CourierWorkRequestValidator;
import com.warehouse.logisticsdelivery.infrastructure.adapter.secondary.*;
import com.warehouse.logisticsdelivery.infrastructure.adapter.secondary.entity.DeliveryEntity;
import com.warehouse.logisticsdelivery.infrastructure.adapter.secondary.entity.DeliveryHistoryEntity;
import com.warehouse.logisticsdelivery.infrastructure.adapter.secondary.entity.DeliveryReadEntity;
import com.warehouse.logisticsdelivery.infrastructure.adapter.secondary.mapper.DeliveryEventDataMapper;
import com.warehouse.logisticsdelivery.infrastructure.adapter.secondary.mapper.DeliveryHistoryEntityMapper;
import com.warehouse.logisticsdelivery.infrastructure.adapter.secondary.mapper.DeliveryReadModelMapper;
import com.warehouse.organisationstructure.api.TenantConfigurationApiService;
import com.warehouse.organisationstructure.department.api.DepartmentApiService;
import com.warehouse.organisationstructure.department.api.DepartmentLifecycleParticipant;
import com.warehouse.shipment.infrastructure.ShipmentLogisticsApiService;
import jakarta.persistence.EntityManager;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.time.Clock;
import java.util.List;

@Configuration
public class DeliveryConfiguration {

    @Bean
    public BaseRepository<DeliveryEntity> deliveryEntityRepository(
            final EntityManager entityManager,
            final TenantContextProvider tenantContextProvider) {
        return new BaseRepository<>(entityManager, tenantContextProvider);
    }

    @Bean
    public DeliveryRepository deliveryRepository(
            @Qualifier("deliveryEntityRepository")
            final BaseRepository<DeliveryEntity> repository) {
        return new DeliveryRepositoryImpl(repository);
    }

    @Bean
    public BaseRepository<DeliveryReadEntity> deliveryReadEntityRepository(
            final EntityManager entityManager,
            final TenantContextProvider tenantContextProvider) {
        return new BaseRepository<>(entityManager, tenantContextProvider);
    }

    @Bean
    public DeliveryReadModelRepository deliveryReadModelRepository(
            @Qualifier("deliveryReadEntityRepository")
            final BaseRepository<DeliveryReadEntity> repository) {
        return new DeliveryReadModelRepositoryImpl(repository, new DeliveryReadModelMapper());
    }

    @Bean
    public DeliveryReadModelPort deliveryReadModelPort(final DeliveryRepository deliveryRepository,
                                                       final DeliveryReadModelRepository deliveryReadModelRepository,
                                                       final DomainEventPublisher domainEventPublisher) {
        return new DeliveryReadModelPortImpl(deliveryRepository, deliveryReadModelRepository, domainEventPublisher);
    }

    @Bean
    public CourierWorkServicePort courierWorkServicePort(final DeliveryReadModelRepository deliveryReadModelRepository,
                                                         final DeliveryFinder deliveryFinder,
                                                         final DeliveryChangeService deliveryChangeService) {
        return new OldCourierWorkServiceAdapter(deliveryReadModelRepository,
                new CourierWorkCalculator(deliveryReadModelRepository),
                new CourierWorkReassigner(deliveryFinder, deliveryChangeService));
    }

    @Bean
    public CourierWorkPort courierWorkPort(final CourierWorkServicePort courierWorkServicePort) {
        return new CourierWorkPortImpl(courierWorkServicePort, Clock.systemDefaultZone());
    }

    @Bean
    public DeliveryReadModelRebuildApiService deliveryReadModelRebuildApiService(
            final DeliveryReadModelPort deliveryReadModelPort,
            final TenantContext tenantContext) {
        return new DeliveryReadModelRebuildApiServiceAdapter(deliveryReadModelPort, tenantContext);
    }

    @Bean
    public CourierWorkApiMapper courierWorkApiMapper() {
        return new CourierWorkApiMapper();
    }

    @Bean
    public CourierWorkRequestValidator courierWorkRequestValidator() {
        return new CourierWorkRequestValidator();
    }

    @Bean
    public DeliveryReadModelResponseMapper deliveryReadModelResponseMapper() {
        return new DeliveryReadModelResponseMapper();
    }

    @Bean
    public DeliveryFinder deliveryFinder(final DeliveryRepository deliveryRepository) {
        return new DeliveryFinder(deliveryRepository);
    }

    @Bean
    public DeliveryChangeService deliveryChangeService(final DeliveryRepository deliveryRepository,
                                                       final DomainEventPublisher domainEventPublisher) {
        return new DeliveryChangeService(deliveryRepository, domainEventPublisher);
    }


    @Bean
    public DeliveryRelationResolver deliveryRelationResolver(final DeliveryRepository deliveryRepository,
                                                             final ShipmentServicePort shipmentServicePort) {
        return new DeliveryRelationResolver(deliveryRepository, shipmentServicePort);
    }

    @Bean
    public DeliveryCompletionService deliveryCompletionService(final TenantContextProvider tenantContextProvider,
                                                               final ShipmentServicePort shipmentServicePort,
                                                               final SignatureRepository signatureRepository,
                                                               final DeliveryChangeService deliveryChangeService) {
        return new DeliveryCompletionService(tenantContextProvider, shipmentServicePort, signatureRepository,
                deliveryChangeService);
    }

    @Bean
    public PalletDeliveryService palletDeliveryService(final DeliveryRepository deliveryRepository,
                                                       final ShipmentServicePort shipmentServicePort,
                                                       final DeliveryFinder deliveryFinder,
                                                       final DeliveryChangeService deliveryChangeService) {
        return new PalletDeliveryService(deliveryRepository, shipmentServicePort, deliveryFinder,
                deliveryChangeService);
    }

    @Bean
    public DeliveryPort deliveryPort(final DeliveryRepository deliveryRepository,
                                     final ShipmentServicePort shipmentServicePort,
                                     final TenantContextProvider tenantContextProvider,
                                     final SignatureRepository signatureRepository,
                                     final DeliveryFinder deliveryFinder,
                                     final DeliveryChangeService deliveryChangeService,
                                     final DeliveryRelationResolver deliveryRelationResolver,
                                     final DeliveryCompletionService deliveryCompletionService,
                                     final PalletDeliveryService palletDeliveryService) {
        return new DeliveryPortImpl(deliveryRepository, shipmentServicePort, tenantContextProvider,
                signatureRepository, deliveryFinder, deliveryChangeService,
                deliveryRelationResolver, deliveryCompletionService, palletDeliveryService);
    }

    @Bean
    public DepartmentCapacityServicePort departmentCapacityServicePort(
            final TenantConfigurationApiService tenantConfigurationApiService,
            final DepartmentApiService departmentApiService) {
        return new DepartmentCapacityServiceAdapter(tenantConfigurationApiService, departmentApiService);
    }

    @Bean
    public ShipmentStatusDeliveryStrategy shipmentLostDeliveryStrategy(final DeliveryPort deliveryPort) {
        return new ShipmentLostDeliveryStrategy(deliveryPort);
    }

    @Bean
    public ShipmentStatusDeliveryStrategy shipmentDeliveredDeliveryStrategy(final DeliveryPort deliveryPort) {
        return new ShipmentDeliveredDeliveryStrategy(deliveryPort);
    }

    @Bean
    public ShipmentStatusDeliveryStrategy shipmentAcceptedDeliveryStrategy(final DeliveryPort deliveryPort) {
        return new ShipmentAcceptedDeliveryStrategy(deliveryPort);
    }

    @Bean
    public ShipmentStatusDeliveryStrategy shipmentOutForDeliveryDeliveryStrategy(final DeliveryPort deliveryPort) {
        return new ShipmentOutForDeliveryDeliveryStrategy(deliveryPort);
    }

    @Bean
    public ShipmentStatusDeliveryStrategy shipmentReturnedDeliveryStrategy(final DeliveryPort deliveryPort) {
        return new ShipmentReturnedDeliveryStrategy(deliveryPort);
    }

    @Bean
    public ShipmentStatusDeliveryStrategyResolver shipmentStatusDeliveryStrategyResolver(
            final List<ShipmentStatusDeliveryStrategy> strategies) {
        return new ShipmentStatusDeliveryStrategyResolver(strategies);
    }

    @Bean
    public DepartmentWorkloadServicePort departmentWorkloadServicePort(
            final DeliveryRepository deliveryRepository,
            final DomainEventPublisher domainEventPublisher) {
        return new OldDepartmentWorkloadServiceAdapter(deliveryRepository,
                new DepartmentDeliveryTransferrer(deliveryRepository, domainEventPublisher));
    }

    @Bean
    public DepartmentLoadCalculator departmentLoadCalculator(
            final DepartmentWorkloadServicePort departmentWorkloadServicePort,
            final DepartmentCapacityServicePort departmentCapacityServicePort) {
        return new DepartmentLoadCalculator(departmentWorkloadServicePort, departmentCapacityServicePort,
                new DepartmentCapacityBalancer(), Clock.systemDefaultZone());
    }

    @Bean
    public DepartmentWorkloadPort departmentWorkloadPort(
            final DepartmentWorkloadServicePort departmentWorkloadServicePort,
            final DepartmentLoadCalculator departmentLoadCalculator) {
        return new DepartmentWorkloadPortImpl(departmentWorkloadServicePort, departmentLoadCalculator);
    }

    @Bean
    public DepartmentLifecycleParticipant deliveryDepartmentLifecycleParticipant(
            final DepartmentWorkloadPort departmentWorkloadPort) {
        return new DeliveryDepartmentLifecycleParticipant(departmentWorkloadPort);
    }


    @Bean
    public SignatureRepository signatureRepository(final SignatureReadRepository signatureReadRepository) {
        return new SignatureRepositoryImpl(signatureReadRepository);
    }

    @Bean("logisticsDelivery.shipmentServicePort")
    public ShipmentServicePort shipmentServicePort(final ShipmentLogisticsApiService shipmentLogisticsApiService) {
        return new ShipmentServiceAdapter(shipmentLogisticsApiService);
    }

    @Bean
    public DeliveryEventDataMapperPort deliveryEventDataMapper() {
        return new DeliveryEventDataMapper();
    }

    @Bean
    public DeliveryResponseMapper deliveryResponseMapper(
            @Value("${logistics.delivery.attempt-limit:3}") final int attemptLimit) {
        return new DeliveryResponseMapper(attemptLimit);
    }

    @Bean
    public BaseRepository<DeliveryHistoryEntity> deliveryHistoryEntityRepository(
            final EntityManager entityManager,
            final TenantContextProvider tenantContextProvider) {
        return new BaseRepository<>(entityManager, tenantContextProvider);
    }

    @Bean
    public DeliveryHistoryRepository deliveryHistoryRepository(
            @Qualifier("deliveryHistoryEntityRepository")
            final BaseRepository<DeliveryHistoryEntity> repository) {
        return new DeliveryHistoryRepositoryImpl(repository, new DeliveryHistoryEntityMapper());
    }

    @Bean
    public DeliveryHistoryPort deliveryHistoryPort(final DeliveryHistoryRepository deliveryHistoryRepository) {
        return new DeliveryHistoryPortImpl(deliveryHistoryRepository);
    }

    @Bean
    public DeliveryRequestMapper deliveryRequestMapper() {
        return new DeliveryRequestMapper();
    }

    @Bean
    public DeliveryApiMapper deliveryApiMapper() {
        return new DeliveryApiMapper();
    }

    @Bean
    public DeliveryApiService deliveryApiService(final DeliveryPort deliveryPort,
                                                 final DeliveryApiMapper deliveryApiMapper) {
        return new DeliveryApiServiceAdapter(deliveryPort, deliveryApiMapper);
    }

    @Bean
    public DeliveryManagementApiService deliveryManagementApiService(
            final DeliveryPort deliveryPort,
            final DeliveryRequestMapper deliveryRequestMapper,
            final DeliveryResponseMapper deliveryResponseMapper) {
        return new DeliveryManagementApiServiceAdapter(deliveryPort, deliveryRequestMapper, deliveryResponseMapper);
    }
}
