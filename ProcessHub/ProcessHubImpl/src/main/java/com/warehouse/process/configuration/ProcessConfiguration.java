package com.warehouse.process.configuration;

import java.time.Clock;
import java.time.Duration;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import com.warehouse.auth.CurrentOperatorService;
import com.warehouse.auth.CurrentUserApiService;
import com.warehouse.auth.UserApiService;
import com.warehouse.commonassets.context.OperatorContext;
import com.warehouse.commonassets.repository.OperatorContextProvider;
import com.warehouse.commonassets.repository.OperatorFilteredRepository;
import com.warehouse.eventoutbox.application.port.secondary.DomainEventPublisher;
import com.warehouse.process.ProcessHubApiService;
import com.warehouse.process.ProcessHubEventPublisher;
import com.warehouse.process.application.port.primary.InFlightProcessPort;
import com.warehouse.process.application.port.primary.InFlightProcessPortImpl;
import com.warehouse.process.application.port.primary.ProcessPort;
import com.warehouse.process.application.port.primary.ProcessPortImpl;
import com.warehouse.process.application.port.primary.ProcessQueryPort;
import com.warehouse.process.application.port.primary.ProcessQueryPortImpl;
import com.warehouse.process.application.port.primary.ProcessReadModelSyncPort;
import com.warehouse.process.application.port.secondary.CurrentUserServicePort;
import com.warehouse.process.application.port.secondary.OperatorContextPort;
import com.warehouse.process.application.port.secondary.ProcessReadModelRepository;
import com.warehouse.process.application.port.secondary.ProcessRepository;
import com.warehouse.process.application.port.secondary.UserServicePort;
import com.warehouse.process.application.service.InFlightProcessService;
import com.warehouse.process.application.service.ProcessLogStoreService;
import com.warehouse.process.application.service.ProcessReadModelSyncServiceImpl;
import com.warehouse.process.domain.model.ProcessLogFactory;
import com.warehouse.process.infrastructure.adapter.primary.InFlightProcessScheduler;
import com.warehouse.process.infrastructure.adapter.primary.ProcessResourceAdapter;
import com.warehouse.process.infrastructure.adapter.secondary.CurrentUserServiceAdapter;
import com.warehouse.process.infrastructure.adapter.secondary.OperatorContextAdapter;
import com.warehouse.process.infrastructure.adapter.secondary.ProcessHubEventPublisherImpl;
import com.warehouse.process.infrastructure.adapter.secondary.ProcessReadModelRepositoryImpl;
import com.warehouse.process.infrastructure.adapter.secondary.ProcessRepositoryImpl;
import com.warehouse.process.infrastructure.adapter.secondary.UserServiceAdapter;
import com.warehouse.process.infrastructure.adapter.secondary.entity.read.CommunicationLogReadEntity;
import com.warehouse.process.infrastructure.adapter.secondary.entity.read.ProcessLogReadEntity;
import com.warehouse.process.infrastructure.adapter.secondary.entity.write.ProcessLogWriteEntity;
import com.warehouse.process.infrastructure.adapter.secondary.mapper.ProcessLogEntityMapper;

@Configuration
public class ProcessConfiguration {

    @Bean
    public ProcessLogEntityMapper processLogEntityMapper() {
        return new ProcessLogEntityMapper();
    }

    @Bean
    public ProcessRepository processRepository(final OperatorFilteredRepository<ProcessLogWriteEntity> repository,
                                               final ProcessLogEntityMapper processLogEntityMapper) {
        return new ProcessRepositoryImpl(repository, processLogEntityMapper);
    }

    @Bean
    public ProcessReadModelRepository processReadModelRepository(
            final OperatorFilteredRepository<ProcessLogReadEntity> processLogs,
            final OperatorFilteredRepository<CommunicationLogReadEntity> communicationLogs,
            final ProcessLogEntityMapper processLogEntityMapper) {
        return new ProcessReadModelRepositoryImpl(processLogs, communicationLogs, processLogEntityMapper);
    }

    @Bean
    public OperatorContextPort processOperatorContextPort(final OperatorContextProvider operatorContextProvider,
                                                          final OperatorContext operatorContext) {
        return new OperatorContextAdapter(operatorContextProvider, operatorContext);
    }

    @Bean
    public ProcessLogStoreService processLogStoreService(final ProcessRepository processRepository,
                                                         final DomainEventPublisher domainEventPublisher) {
        return new ProcessLogStoreService(processRepository, domainEventPublisher);
    }

    @Bean
    public InFlightProcessService inFlightProcessService(final ProcessLogStoreService processLogStoreService,
                                                         final OperatorContextPort processOperatorContextPort) {
        return new InFlightProcessService(processLogStoreService, processOperatorContextPort, Clock.systemUTC());
    }

    @Bean
    public InFlightProcessPort inFlightProcessPort(
            final InFlightProcessService inFlightProcessService,
            @Value("${manager.process.in-flight.idle-timeout:PT15M}") final Duration idleTimeout) {
        return new InFlightProcessPortImpl(inFlightProcessService, Clock.systemUTC(), idleTimeout);
    }

    @Bean
    public InFlightProcessScheduler inFlightProcessScheduler(
            final InFlightProcessPort inFlightProcessPort,
            @Value("${manager.process.in-flight.store-interval:PT5M}") final Duration storeInterval) {
        return new InFlightProcessScheduler(inFlightProcessPort, storeInterval);
    }

    @Bean
    public ProcessPort processPort(final InFlightProcessService inFlightProcessService,
                                   final CurrentUserServicePort currentUserServicePort) {
        return new ProcessPortImpl(new ProcessLogFactory(Clock.systemUTC()), inFlightProcessService,
                currentUserServicePort, Clock.systemUTC());
    }

    @Bean
    public ProcessQueryPort processQueryPort(final ProcessRepository processRepository,
                                             final ProcessReadModelRepository processReadModelRepository,
                                             final CurrentUserServicePort currentUserServicePort,
                                             final UserServicePort processUserServicePort) {
        return new ProcessQueryPortImpl(processRepository, processReadModelRepository, currentUserServicePort,
                processUserServicePort);
    }

    @Bean
    public ProcessReadModelSyncPort processReadModelSyncPort(final ProcessReadModelRepository processReadModelRepository) {
        return new ProcessReadModelSyncServiceImpl(processReadModelRepository);
    }

    @Bean
    public ProcessHubApiService processHubApiService(final ProcessPort processPort,
                                                     final ProcessQueryPort processQueryPort,
                                                     final CurrentOperatorService currentOperatorService) {
        return new ProcessResourceAdapter(processPort, processQueryPort, currentOperatorService);
    }

    @Bean
    public ProcessHubEventPublisher processHubEventPublisherPort(final ApplicationEventPublisher eventPublisher) {
        return new ProcessHubEventPublisherImpl(eventPublisher);
    }

    @Bean
    public CurrentUserServicePort processCurrentUserServicePort(final CurrentUserApiService currentUserApiService) {
        return new CurrentUserServiceAdapter(currentUserApiService);
    }

    @Bean
    public UserServicePort processUserServicePort(final UserApiService userApiService) {
        return new UserServiceAdapter(userApiService);
    }
}
