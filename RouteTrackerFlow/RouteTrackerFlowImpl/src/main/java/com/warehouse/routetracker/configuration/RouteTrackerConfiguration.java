package com.warehouse.routetracker.configuration;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.kafka.annotation.EnableKafka;

import com.warehouse.routetracker.application.port.primary.RouteTrackerLogPort;
import com.warehouse.routetracker.application.port.primary.RouteTrackerLogPortImpl;
import com.warehouse.routetracker.application.port.secondary.CurrentUserServicePort;
import com.warehouse.routetracker.application.port.secondary.RouteLogRepository;
import com.warehouse.routetracker.domain.model.RouteLogRecordFactory;
import com.warehouse.routetracker.infrastructure.adapter.secondary.RouteLogRecordReadRepository;
import com.warehouse.routetracker.infrastructure.adapter.secondary.RouteLogRepositoryImpl;
import com.warehouse.routetracker.infrastructure.adapter.secondary.mapper.RouteLogPersistenceMapper;

@Configuration
@EnableKafka
public class RouteTrackerConfiguration {

    @Bean
    public RouteLogRepository routeLogRepository(final RouteLogRecordReadRepository routeLogRecordReadRepository) {
        return new RouteLogRepositoryImpl(routeLogRecordReadRepository, new RouteLogPersistenceMapper());
    }

    @Bean
    public RouteTrackerLogPort routeTrackerLogPort(final RouteLogRepository routeLogRepository,
                                                   final CurrentUserServicePort currentUserServicePort) {
        return new RouteTrackerLogPortImpl(routeLogRepository, currentUserServicePort, new RouteLogRecordFactory());
    }
}
