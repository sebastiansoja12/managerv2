package com.warehouse.routetracker.configuration;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.kafka.annotation.EnableKafka;

import com.warehouse.routetracker.application.port.primary.RouteLogPort;
import com.warehouse.routetracker.application.port.primary.RouteLogPortImpl;
import com.warehouse.routetracker.application.port.secondary.CurrentUserServicePort;
import com.warehouse.routetracker.application.port.secondary.RouteLogRepository;
import com.warehouse.routetracker.domain.model.RouteLogFactory;
import com.warehouse.routetracker.infrastructure.adapter.secondary.RouteLogReadRepository;
import com.warehouse.routetracker.infrastructure.adapter.secondary.RouteLogRepositoryImpl;
import com.warehouse.routetracker.infrastructure.adapter.secondary.mapper.RouteLogPersistenceMapper;

@Configuration
@EnableKafka
public class RouteTrackerConfiguration {

    @Bean
    public RouteLogRepository routeLogRepository(final RouteLogReadRepository routeLogReadRepository) {
        return new RouteLogRepositoryImpl(routeLogReadRepository, new RouteLogPersistenceMapper());
    }

    @Bean
    public RouteLogPort routeLogPort(final RouteLogRepository routeLogRepository,
                                     final CurrentUserServicePort currentUserServicePort) {
        return new RouteLogPortImpl(routeLogRepository, currentUserServicePort, new RouteLogFactory());
    }
}
