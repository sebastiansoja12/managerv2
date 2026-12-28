package com.warehouse.delivery.configuration;

import jakarta.persistence.EntityManager;
import java.time.Clock;

import com.warehouse.commonassets.repository.BaseRepository;
import com.warehouse.commonassets.repository.TenantContextProvider;
import com.warehouse.delivery.application.port.primary.DeliveryPort;
import com.warehouse.delivery.application.port.primary.DeliveryPortImpl;
import com.warehouse.delivery.application.port.secondary.DeliveryRepository;
import com.warehouse.delivery.application.service.DeliveryChangeService;
import com.warehouse.delivery.application.service.DeliveryFinder;
import com.warehouse.delivery.domain.model.DeliveryFactory;
import com.warehouse.delivery.infrastructure.adapter.DeliveryApiService;
import com.warehouse.delivery.infrastructure.adapter.primary.DeliveryApiServiceAdapter;
import com.warehouse.delivery.infrastructure.adapter.secondary.DeliveryRepositoryImpl;
import com.warehouse.delivery.infrastructure.adapter.secondary.entity.DeliveryEntity;
import com.warehouse.delivery.infrastructure.adapter.secondary.mapper.DeliveryEntityMapper;
import com.warehouse.eventoutbox.application.port.secondary.DomainEventPublisher;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class DeliveryConfiguration {

    @Bean
    public DeliveryPort deliveryPort(final DeliveryFinder deliveryFinder,
                                     final DeliveryChangeService deliveryChangeService) {
        return new DeliveryPortImpl(new DeliveryFactory(Clock.systemDefaultZone()), deliveryFinder,
                deliveryChangeService);
    }

    @Bean
    public DeliveryFinder deliveryFinder(final DeliveryRepository deliveryRepository) {
        return new DeliveryFinder(deliveryRepository);
    }

    @Bean
    public DeliveryChangeService deliveryChangeService(final DeliveryFinder deliveryFinder,
                                                       final DeliveryRepository deliveryRepository,
                                                       final DomainEventPublisher domainEventPublisher) {
        return new DeliveryChangeService(deliveryFinder, deliveryRepository, domainEventPublisher);
    }

    @Bean
    public BaseRepository<DeliveryEntity> deliveryEntityRepository(final EntityManager entityManager,
                                   final TenantContextProvider tenantContextProvider) {
        return new BaseRepository<>(entityManager, tenantContextProvider);
    }

    @Bean
    public DeliveryRepository deliveryRepository(final BaseRepository<DeliveryEntity> repository) {
        return new DeliveryRepositoryImpl(repository, new DeliveryEntityMapper());
    }

    @Bean
    public DeliveryApiService deliveryApiService(final DeliveryPort deliveryPort) {
        return new DeliveryApiServiceAdapter(deliveryPort);
    }
}
