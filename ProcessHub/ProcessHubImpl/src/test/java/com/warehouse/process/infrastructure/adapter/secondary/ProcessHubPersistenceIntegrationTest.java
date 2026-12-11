package com.warehouse.process.infrastructure.adapter.secondary;

import static com.warehouse.process.ProcessHubTestFixtures.CREATED_AT;
import static com.warehouse.process.ProcessHubTestFixtures.USER_ID;
import static com.warehouse.process.ProcessHubTestFixtures.deviceInformation;
import static com.warehouse.process.ProcessHubTestFixtures.processLog;
import static com.warehouse.process.ProcessHubTestFixtures.randomProcessId;
import static com.warehouse.process.ProcessHubTestFixtures.shipmentRejected;
import static com.warehouse.process.ProcessHubTestFixtures.shipmentUpdated;
import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.mock;

import java.time.Clock;
import java.time.Instant;
import java.time.ZoneOffset;
import java.util.List;
import java.util.Optional;
import java.util.concurrent.CyclicBarrier;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.concurrent.TimeUnit;
import java.util.function.Supplier;
import java.util.stream.IntStream;

import org.hibernate.SessionFactory;
import org.hibernate.stat.Statistics;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.boot.jdbc.test.autoconfigure.AutoConfigureTestDatabase;
import org.springframework.boot.persistence.autoconfigure.EntityScan;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.data.jpa.repository.config.EnableJpaRepositories;
import org.springframework.test.context.ContextConfiguration;
import org.springframework.test.context.junit.jupiter.SpringExtension;
import org.springframework.transaction.PlatformTransactionManager;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.transaction.support.TransactionTemplate;

import com.warehouse.commonassets.context.OperatorContext;
import com.warehouse.commonassets.enumeration.ProcessStatus;
import com.warehouse.commonassets.identificator.DepartmentId;
import com.warehouse.commonassets.identificator.OperatorId;
import com.warehouse.commonassets.identificator.UserId;
import com.warehouse.commonassets.repository.BaseRepository;
import com.warehouse.commonassets.repository.OperatorContextProvider;
import com.warehouse.commonassets.repository.OperatorDetails;
import com.warehouse.eventoutbox.application.port.secondary.DomainEventPublisher;
import com.warehouse.process.application.port.primary.query.FindProcessLogsQuery;
import com.warehouse.process.application.port.primary.query.ProcessLogSortField;
import com.warehouse.process.application.port.primary.result.ProcessLogPage;
import com.warehouse.process.application.port.secondary.ProcessReadModelRepository;
import com.warehouse.process.application.port.secondary.ProcessRepository;
import com.warehouse.process.application.service.InFlightProcessService;
import com.warehouse.process.application.service.ProcessLogStoreService;
import com.warehouse.process.domain.event.ProcessFinished;
import com.warehouse.process.domain.event.ProcessInterrupted;
import com.warehouse.process.domain.model.ProcessLog;
import com.warehouse.process.domain.model.ProcessLogFactory;
import com.warehouse.process.domain.vo.CommunicationLogState;
import com.warehouse.process.domain.vo.ProcessLogSnapshot;
import com.warehouse.process.infrastructure.adapter.secondary.entity.read.CommunicationLogReadEntity;
import com.warehouse.process.infrastructure.adapter.secondary.entity.read.ProcessLogReadEntity;
import com.warehouse.process.infrastructure.adapter.secondary.entity.write.CommunicationLogWriteEntity;
import com.warehouse.process.infrastructure.adapter.secondary.entity.write.ProcessLogWriteEntity;
import com.warehouse.process.infrastructure.adapter.secondary.mapper.ProcessLogEntityMapper;

import jakarta.persistence.EntityManager;

@ExtendWith(SpringExtension.class)
@DataJpaTest(properties = {
        "spring.jpa.hibernate.ddl-auto=create-drop",
        "spring.liquibase.enabled=false"
})
@AutoConfigureTestDatabase(replace = AutoConfigureTestDatabase.Replace.ANY)
@ContextConfiguration(classes = ProcessHubPersistenceIntegrationTest.Config.class)
@Transactional(propagation = Propagation.NOT_SUPPORTED)
class ProcessHubPersistenceIntegrationTest {

    private static final OperatorId OPERATOR_ID = OperatorId.of(10L);

    @Autowired
    private ProcessRepository processRepository;

    @Autowired
    private ProcessReadModelRepository readModelRepository;

    @Autowired
    private InFlightProcessService inFlightProcessService;

    @Autowired
    private EntityManager entityManager;

    @Autowired
    private PlatformTransactionManager transactionManager;

    @BeforeEach
    void cleanTables() {
        inTransaction(() -> List.of(CommunicationLogReadEntity.class, ProcessLogReadEntity.class,
                        CommunicationLogWriteEntity.class, ProcessLogWriteEntity.class)
                .forEach(type -> entityManager.createQuery("delete from " + type.getSimpleName()).executeUpdate()));
    }

    @Test
    void shouldPersistEveryChangeOfWriteModelAndReadItBack() {
        final ProcessLog processLog = processLog();
        inTransaction(() -> processRepository.save(processLog));

        inTransaction(() -> {
            final ProcessLog loaded = processRepository.findById(processLog.processId()).orElseThrow();
            loaded.registerShipmentRejection(shipmentRejected("reject-request", "reject-response", null), new UserId(7L),
                    CREATED_AT.plusSeconds(1));
            processRepository.save(loaded);
        });
        inTransaction(() -> {
            final ProcessLog loaded = processRepository.findById(processLog.processId()).orElseThrow();
            loaded.registerShipmentUpdate(shipmentUpdated("update-request", "update-response"), CREATED_AT.plusSeconds(2));
            loaded.finish(ProcessStatus.SUCCESS, null, CREATED_AT.plusSeconds(3));
            processRepository.save(loaded);
        });

        final ProcessLog stored = inTransaction(() -> processRepository.findById(processLog.processId())).orElseThrow();
        assertThat(stored.snapshot().status()).isEqualTo(ProcessStatus.SUCCESS);
        assertThat(stored.snapshot().communicationLogs())
                .extracting(CommunicationLogState::request)
                .containsExactly("reject-request", "update-request");
        assertThat(stored.state().version()).isEqualTo(2L);
        final ProcessLogWriteEntity entity = inTransaction(() ->
                entityManager.find(ProcessLogWriteEntity.class, processLog.processId()));
        assertThat(entity.operatorId()).isEqualTo(OPERATOR_ID);
    }

    @Test
    void shouldKeepCommunicationLogsOfConcurrentCommandsOnSameProcess() throws Exception {
        final ProcessLog processLog = processLog();
        inTransaction(() -> processRepository.save(processLog));
        final CyclicBarrier start = new CyclicBarrier(2);
        final ExecutorService executor = Executors.newFixedThreadPool(2);

        try {
            final List<Future<?>> commands = List.of("first", "second").stream()
                    .<Future<?>>map(request -> executor.submit(() -> {
                        start.await();
                        inTransaction(() -> {
                            final ProcessLog loaded = processRepository.findByIdForUpdate(processLog.processId())
                                    .orElseThrow();
                            loaded.registerShipmentRejection(shipmentRejected(request, "response", null), new UserId(7L), Instant.now());
                            processRepository.save(loaded);
                        });
                        return null;
                    }))
                    .toList();
            for (final Future<?> command : commands) {
                command.get(30, TimeUnit.SECONDS);
            }
        } finally {
            executor.shutdownNow();
        }

        final ProcessLog stored = inTransaction(() -> processRepository.findById(processLog.processId())).orElseThrow();
        assertThat(stored.snapshot().communicationLogs())
                .extracting(CommunicationLogState::request)
                .containsExactlyInAnyOrder("first", "second");
        assertThat(stored.state().version()).isEqualTo(2L);
    }

    @Test
    void shouldStoreInFlightChangesTogetherWithRemoteOnesWhenProcessFinishes() {
        final ProcessLog processLog = processLog();
        inFlightProcessService.open(processLog);
        final Statistics statistics = entityManager.getEntityManagerFactory().unwrap(SessionFactory.class)
                .getStatistics();
        statistics.setStatisticsEnabled(true);
        statistics.clear();

        IntStream.range(0, 12).forEach(index -> inFlightProcessService.change(processLog.processId(),
                log -> log.registerShipmentRejection(shipmentRejected("local-" + index, "response", null), USER_ID,
                        CREATED_AT.plusSeconds(index)),
                log -> new ProcessInterrupted(log.snapshot(), CREATED_AT)));
        assertThat(statistics.getPrepareStatementCount()).isZero();
        assertThat(statistics.getTransactionCount()).isZero();
        inTransaction(() -> {
            final ProcessLog remote = processRepository.findByIdForUpdate(processLog.processId()).orElseThrow();
            remote.registerShipmentRejection(shipmentRejected("remote", "response", null), USER_ID, CREATED_AT);
            processRepository.save(remote);
        });
        statistics.clear();
        inFlightProcessService.finish(processLog.processId(),
                log -> log.finish(ProcessStatus.SUCCESS, null, CREATED_AT.plusSeconds(60)),
                log -> new ProcessFinished(log.snapshot(), CREATED_AT.plusSeconds(60)));

        final ProcessLog stored = inTransaction(() -> processRepository.findById(processLog.processId())).orElseThrow();
        assertThat(stored.snapshot().status()).isEqualTo(ProcessStatus.SUCCESS);
        assertThat(stored.snapshot().communicationLogs()).hasSize(13)
                .extracting(CommunicationLogState::request)
                .contains("remote", "local-0", "local-11");
    }

    @Test
    void shouldFindProcessForUserOnlyWhenUserStartedIt() {
        final ProcessLog processLog = processLog();
        inTransaction(() -> processRepository.save(processLog));

        assertThat(inTransaction(() -> processRepository.findByIdForUser(processLog.processId(), USER_ID)))
                .isPresent();
        assertThat(inTransaction(() -> processRepository.findByIdForUser(processLog.processId(), new UserId(999L))))
                .isEmpty();
    }

    @Test
    void shouldReplaceReadModelWithLatestSnapshot() {
        final ProcessLog processLog = processLog();
        inTransaction(() -> readModelRepository.sync(processLog.snapshot()));
        processLog.registerShipmentRejection(shipmentRejected("reject-request", "reject-response", null), new UserId(7L), CREATED_AT);
        processLog.finish(ProcessStatus.FAILURE, "fault", CREATED_AT.plusSeconds(1));

        inTransaction(() -> readModelRepository.sync(processLog.snapshot()));

        final ProcessLogReadEntity entity = inTransaction(() -> {
            final ProcessLogReadEntity found = entityManager.find(ProcessLogReadEntity.class, processLog.processId());
            found.getCommunicationLogs().size();
            return found;
        });
        assertThat(entity.getStatus()).isEqualTo(ProcessStatus.FAILURE);
        assertThat(entity.operatorId()).isEqualTo(OPERATOR_ID);
        assertThat(entity.getCommunicationLogs()).hasSize(1)
                .allSatisfy(log -> assertThat(log.operatorId()).isEqualTo(OPERATOR_ID));
        assertThat(inTransaction(() -> readModelRepository.findModifiedAt(processLog.processId())))
                .contains(CREATED_AT.plusSeconds(1));
        assertThat(inTransaction(() -> readModelRepository.findModifiedAt(randomProcessId()))).isEmpty();
    }

    @Test
    void shouldPageReadModelWithTotalSortingAndCommunicationLogsOfPageOnly() {
        final List<ProcessLogSnapshot> snapshots = IntStream.range(0, 5)
                .mapToObj(index -> createdAt(CREATED_AT.plusSeconds(index), USER_ID))
                .toList();
        snapshots.forEach(snapshot -> inTransaction(() -> readModelRepository.sync(snapshot)));

        final ProcessLogPage secondPage = inTransaction(() -> readModelRepository.findPage(
                new FindProcessLogsQuery(1, 2, ProcessLogSortField.CREATED_AT, false)));

        assertThat(secondPage.totalElements()).isEqualTo(5);
        assertThat(secondPage.page()).isEqualTo(1);
        assertThat(secondPage.items())
                .extracting(ProcessLogSnapshot::processId)
                .containsExactly(snapshots.get(2).processId(), snapshots.get(1).processId());
        assertThat(secondPage.items())
                .allSatisfy(item -> assertThat(item.communicationLogs())
                        .extracting(CommunicationLogState::request)
                        .containsExactly(item.processId().toString()));
    }

    @Test
    void shouldPageReadModelOfSupplierOnly() {
        final UserId supplier = new UserId(555L);
        inTransaction(() -> readModelRepository.sync(createdAt(CREATED_AT, supplier)));
        inTransaction(() -> readModelRepository.sync(createdAt(CREATED_AT.plusSeconds(1), USER_ID)));

        final ProcessLogPage page = inTransaction(() -> readModelRepository.findPageForUser(
                new FindProcessLogsQuery(0, 10, ProcessLogSortField.CREATED_AT, true), supplier));

        assertThat(page.totalElements()).isEqualTo(1);
        assertThat(page.items()).hasSize(1)
                .allSatisfy(item -> assertThat(item.deviceInformation().userId()).isEqualTo(supplier));
    }

    private ProcessLogSnapshot createdAt(final Instant createdAt, final UserId userId) {
        final ProcessLog processLog = new ProcessLogFactory(Clock.fixed(createdAt, ZoneOffset.UTC))
                .initialize("request", deviceInformation(userId));
        processLog.registerShipmentRejection(shipmentRejected(processLog.processId().toString(), "response", null), new UserId(7L),
                createdAt);
        return processLog.snapshot();
    }

    private void inTransaction(final Runnable action) {
        new TransactionTemplate(transactionManager).executeWithoutResult(status -> action.run());
    }

    private <T> T inTransaction(final Supplier<T> action) {
        return new TransactionTemplate(transactionManager).execute(status -> action.get());
    }

    @Configuration
    @EnableJpaRepositories(basePackageClasses = ProcessLogReadEntity.class)
    @EntityScan(basePackageClasses = {ProcessLogReadEntity.class, ProcessLogWriteEntity.class})
    static class Config {

        @Bean
        OperatorContextProvider operatorContextProvider() {
            return () -> Optional.of(new OperatorDetails(OPERATOR_ID, new UserId(7L), new DepartmentId(1L)));
        }

        @Bean
        ProcessRepository processRepository(final EntityManager entityManager,
                                            final OperatorContextProvider operatorContextProvider) {
            return new ProcessRepositoryImpl(new BaseRepository<ProcessLogWriteEntity>(entityManager,
                    operatorContextProvider), new ProcessLogEntityMapper());
        }

        @Bean
        ProcessLogStoreService processLogStoreService(final ProcessRepository processRepository) {
            return new ProcessLogStoreService(processRepository, mock(DomainEventPublisher.class));
        }

        @Bean
        InFlightProcessService inFlightProcessService(final ProcessLogStoreService processLogStoreService,
                                                      final OperatorContextProvider operatorContextProvider) {
            return new InFlightProcessService(processLogStoreService,
                    new OperatorContextAdapter(operatorContextProvider, new OperatorContext()), Clock.systemUTC());
        }

        @Bean
        ProcessReadModelRepository processReadModelRepository(final EntityManager entityManager,
                                                              final OperatorContextProvider operatorContextProvider) {
            return new ProcessReadModelRepositoryImpl(
                    new BaseRepository<ProcessLogReadEntity>(entityManager, operatorContextProvider),
                    new BaseRepository<CommunicationLogReadEntity>(entityManager, operatorContextProvider),
                    new ProcessLogEntityMapper());
        }
    }
}
