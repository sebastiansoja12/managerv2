package com.warehouse.process.infrastructure.adapter.secondary;

import static com.warehouse.process.ProcessHubTestFixtures.CREATED_AT;
import static com.warehouse.process.ProcessHubTestFixtures.USER_ID;
import static com.warehouse.process.ProcessHubTestFixtures.processLog;
import static com.warehouse.process.ProcessHubTestFixtures.shipmentRejected;
import static org.assertj.core.api.Assertions.assertThat;

import java.time.Clock;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.Callable;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.concurrent.TimeUnit;
import java.util.stream.IntStream;

import org.junit.jupiter.api.RepeatedTest;
import org.junit.jupiter.api.extension.ExtendWith;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.boot.jdbc.test.autoconfigure.AutoConfigureTestDatabase;
import org.springframework.test.context.ContextConfiguration;
import org.springframework.test.context.junit.jupiter.SpringExtension;
import org.springframework.transaction.PlatformTransactionManager;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.transaction.support.TransactionTemplate;

import com.warehouse.commonassets.context.OperatorContext;
import com.warehouse.commonassets.enumeration.ProcessStatus;
import com.warehouse.commonassets.identificator.ProcessId;
import com.warehouse.commonassets.repository.OperatorContextProvider;
import com.warehouse.process.application.port.secondary.ProcessRepository;
import com.warehouse.process.application.service.InFlightProcessService;
import com.warehouse.process.application.service.ProcessLogStoreService;
import com.warehouse.process.domain.event.ProcessFinished;
import com.warehouse.process.domain.event.ProcessShipmentRejected;
import com.warehouse.process.domain.model.ProcessLog;
import com.warehouse.process.domain.vo.CommunicationLogState;
import com.warehouse.process.domain.vo.ProcessLogSnapshot;
import com.warehouse.process.domain.vo.ShipmentRejected;

@ExtendWith(SpringExtension.class)
@DataJpaTest(properties = {
        "spring.jpa.hibernate.ddl-auto=create-drop",
        "spring.liquibase.enabled=false"
})
@AutoConfigureTestDatabase(replace = AutoConfigureTestDatabase.Replace.ANY)
@ContextConfiguration(classes = ProcessHubPersistenceIntegrationTest.Config.class)
@Transactional(propagation = Propagation.NOT_SUPPORTED)
class InFlightProcessConcurrencyIntegrationTest {

    private static final int THREADS = 8;
    private static final int CHANGES_PER_THREAD = 25;

    @Autowired
    private InFlightProcessService instance;

    @Autowired
    private ProcessLogStoreService processLogStoreService;

    @Autowired
    private OperatorContextProvider operatorContextProvider;

    @Autowired
    private ProcessRepository processRepository;

    @Autowired
    private PlatformTransactionManager transactionManager;

    @RepeatedTest(5)
    void shouldStoreEveryChangeRegisteredByManyThreadsBeforeFinish() throws Exception {
        final ProcessId processId = openProcess();

        runConcurrently(registrations(instance, processId, "log"));
        finish(instance, processId);

        assertStored(processId, expectedRequests("log"));
    }

    @RepeatedTest(5)
    void shouldStoreEveryChangeWhenProcessFinishesWhileThreadsAreStillRegistering() throws Exception {
        final ProcessId processId = openProcess();
        final CountDownLatch halfRegistered = new CountDownLatch(THREADS * CHANGES_PER_THREAD / 2);
        final List<Callable<Void>> tasks = new ArrayList<>(IntStream.range(0, THREADS)
                .<Callable<Void>>mapToObj(thread -> () -> {
                    for (int change = 0; change < CHANGES_PER_THREAD; change++) {
                        register(instance, processId, request("log", thread, change));
                        halfRegistered.countDown();
                    }
                    return null;
                })
                .toList());
        tasks.add(() -> {
            halfRegistered.await();
            finish(instance, processId);
            return null;
        });

        runConcurrently(tasks);

        assertStored(processId, expectedRequests("log"));
    }

    @RepeatedTest(5)
    void shouldStoreEveryChangeWhenInFlightProcessesAreStoredMeanwhile() throws Exception {
        final ProcessId processId = openProcess();
        final List<Callable<Void>> tasks = new ArrayList<>(registrations(instance, processId, "log"));
        tasks.add(() -> {
            instance.storeAll();
            return null;
        });

        runConcurrently(tasks);
        finish(instance, processId);

        assertStored(processId, expectedRequests("log"));
    }

    @RepeatedTest(5)
    void shouldStoreChangesOfTwoInstancesRegisteringOnSameProcess() throws Exception {
        final InFlightProcessService otherInstance = new InFlightProcessService(processLogStoreService,
                new OperatorContextAdapter(operatorContextProvider, new OperatorContext()), Clock.systemUTC());
        final ProcessId processId = openProcess();
        final List<Callable<Void>> tasks = new ArrayList<>(registrations(instance, processId, "local"));
        tasks.add(() -> {
            for (int change = 0; change < CHANGES_PER_THREAD; change++) {
                register(otherInstance, processId, "remote-" + change);
            }
            return null;
        });
        tasks.add(() -> {
            finish(instance, processId);
            return null;
        });

        runConcurrently(tasks);

        final List<String> expected = new ArrayList<>(expectedRequests("local"));
        IntStream.range(0, CHANGES_PER_THREAD).forEach(change -> expected.add("remote-" + change));
        assertStored(processId, expected);
    }

    @RepeatedTest(5)
    void shouldNotMixChangesOfProcessesRunningInParallel() throws Exception {
        final List<ProcessId> processIds = IntStream.range(0, THREADS * 3).mapToObj(index -> openProcess()).toList();

        runConcurrently(processIds.stream()
                .<Callable<Void>>map(processId -> () -> {
                    for (int change = 0; change < CHANGES_PER_THREAD; change++) {
                        register(instance, processId, processId.value() + "-" + change);
                    }
                    finish(instance, processId);
                    return null;
                })
                .toList());

        processIds.forEach(processId -> assertStored(processId, IntStream.range(0, CHANGES_PER_THREAD)
                .mapToObj(change -> processId.value() + "-" + change)
                .toList()));
    }

    private ProcessId openProcess() {
        final ProcessLog processLog = processLog();
        instance.open(processLog);
        return processLog.processId();
    }

    private List<Callable<Void>> registrations(final InFlightProcessService service,
                                               final ProcessId processId,
                                               final String prefix) {
        return IntStream.range(0, THREADS)
                .<Callable<Void>>mapToObj(thread -> () -> {
                    for (int change = 0; change < CHANGES_PER_THREAD; change++) {
                        register(service, processId, request(prefix, thread, change));
                    }
                    return null;
                })
                .toList();
    }

    private void register(final InFlightProcessService service, final ProcessId processId, final String request) {
        final ShipmentRejected rejection = shipmentRejected(request, "response", null);
        service.change(processId, log -> log.registerShipmentRejection(rejection, USER_ID, CREATED_AT),
                log -> new ProcessShipmentRejected(log.snapshot(), rejection, CREATED_AT));
    }

    private void finish(final InFlightProcessService service, final ProcessId processId) {
        service.finish(processId, log -> log.finish(ProcessStatus.SUCCESS, null, CREATED_AT.plusSeconds(1)),
                log -> new ProcessFinished(log.snapshot(), CREATED_AT.plusSeconds(1)));
    }

    private void runConcurrently(final List<Callable<Void>> tasks) throws Exception {
        final ExecutorService executor = Executors.newFixedThreadPool(tasks.size());
        final CountDownLatch start = new CountDownLatch(1);
        try {
            final List<Future<Void>> results = tasks.stream()
                    .map(task -> executor.submit(() -> {
                        start.await();
                        return task.call();
                    }))
                    .toList();
            start.countDown();
            for (final Future<Void> result : results) {
                result.get(60, TimeUnit.SECONDS);
            }
        } finally {
            executor.shutdownNow();
        }
    }

    private void assertStored(final ProcessId processId, final List<String> expectedRequests) {
        final ProcessLogSnapshot stored = new TransactionTemplate(transactionManager).execute(status ->
                processRepository.findById(processId).orElseThrow().snapshot());
        assertThat(stored.status()).isEqualTo(ProcessStatus.SUCCESS);
        assertThat(stored.communicationLogs())
                .extracting(CommunicationLogState::request)
                .containsExactlyInAnyOrderElementsOf(expectedRequests);
    }

    private List<String> expectedRequests(final String prefix) {
        return IntStream.range(0, THREADS)
                .boxed()
                .flatMap(thread -> IntStream.range(0, CHANGES_PER_THREAD)
                        .mapToObj(change -> request(prefix, thread, change)))
                .toList();
    }

    private String request(final String prefix, final int thread, final int change) {
        return prefix + "-" + thread + "-" + change;
    }
}
