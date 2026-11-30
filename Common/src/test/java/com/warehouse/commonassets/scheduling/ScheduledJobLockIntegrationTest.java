package com.warehouse.commonassets.scheduling;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.time.Duration;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicInteger;

import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.datasource.DriverManagerDataSource;
import org.testcontainers.containers.PostgreSQLContainer;

class ScheduledJobLockIntegrationTest {

    private static final PostgreSQLContainer<?> POSTGRESQL = new PostgreSQLContainer<>("postgres:16-alpine");
    private static final String JOB = "test-job";

    private static JdbcTemplate jdbcTemplate;

    @BeforeAll
    static void startDatabase() {
        POSTGRESQL.start();
        jdbcTemplate = new JdbcTemplate(new DriverManagerDataSource(POSTGRESQL.getJdbcUrl(),
                POSTGRESQL.getUsername(), POSTGRESQL.getPassword()));
        jdbcTemplate.execute("""
                CREATE TABLE scheduled_job_lock (
                    name VARCHAR(128) PRIMARY KEY,
                    locked_at TIMESTAMP WITH TIME ZONE NOT NULL,
                    locked_until TIMESTAMP WITH TIME ZONE NOT NULL,
                    locked_by VARCHAR(255) NOT NULL)
                """);
    }

    @AfterAll
    static void stopDatabase() {
        POSTGRESQL.stop();
    }

    @BeforeEach
    void cleanLocks() {
        jdbcTemplate.update("DELETE FROM scheduled_job_lock");
    }

    @Test
    void shouldRunJobOnlyOnceWhenTwoInstancesFireAtTheSameTime() throws Exception {
        final ScheduledJobLock first = new ScheduledJobLock(jdbcTemplate, "instance-1");
        final ScheduledJobLock second = new ScheduledJobLock(jdbcTemplate, "instance-2");
        final AtomicInteger executions = new AtomicInteger();
        final CountDownLatch start = new CountDownLatch(1);
        final ExecutorService executor = Executors.newFixedThreadPool(2);
        try {
            final Future<Boolean> firstRun = executor.submit(() -> {
                start.await();
                return first.executeExclusively(JOB, Duration.ofMinutes(5), Duration.ofMinutes(1),
                        executions::incrementAndGet);
            });
            final Future<Boolean> secondRun = executor.submit(() -> {
                start.await();
                return second.executeExclusively(JOB, Duration.ofMinutes(5), Duration.ofMinutes(1),
                        executions::incrementAndGet);
            });
            start.countDown();

            assertThat(firstRun.get(10, TimeUnit.SECONDS) ^ secondRun.get(10, TimeUnit.SECONDS)).isTrue();
            assertThat(executions).hasValue(1);
        } finally {
            executor.shutdownNow();
        }
    }

    @Test
    void shouldKeepLockForMinimumDurationAfterShortJob() {
        final ScheduledJobLock first = new ScheduledJobLock(jdbcTemplate, "instance-1");
        final ScheduledJobLock second = new ScheduledJobLock(jdbcTemplate, "instance-2");
        final AtomicInteger executions = new AtomicInteger();

        first.executeExclusively(JOB, Duration.ofMinutes(5), Duration.ofMinutes(1), executions::incrementAndGet);
        final boolean secondExecuted = second.executeExclusively(JOB, Duration.ofMinutes(5), Duration.ofMinutes(1),
                executions::incrementAndGet);

        assertThat(secondExecuted).isFalse();
        assertThat(executions).hasValue(1);
    }

    @Test
    void shouldAllowNextRunWhenMinimumLockDurationIsZero() {
        final ScheduledJobLock first = new ScheduledJobLock(jdbcTemplate, "instance-1");
        final ScheduledJobLock second = new ScheduledJobLock(jdbcTemplate, "instance-2");
        final AtomicInteger executions = new AtomicInteger();

        first.executeExclusively(JOB, Duration.ofMinutes(5), Duration.ZERO, executions::incrementAndGet);
        second.executeExclusively(JOB, Duration.ofMinutes(5), Duration.ZERO, executions::incrementAndGet);

        assertThat(executions).hasValue(2);
    }

    @Test
    void shouldTakeOverLockAbandonedByCrashedInstance() {
        jdbcTemplate.update("""
                INSERT INTO scheduled_job_lock (name, locked_at, locked_until, locked_by)
                VALUES (?, now() - interval '10 minutes', now() - interval '1 minute', 'crashed-instance')
                """, JOB);
        final AtomicInteger executions = new AtomicInteger();

        final boolean executed = new ScheduledJobLock(jdbcTemplate, "instance-2")
                .executeExclusively(JOB, Duration.ofMinutes(5), Duration.ZERO, executions::incrementAndGet);

        assertThat(executed).isTrue();
        assertThat(executions).hasValue(1);
    }

    @Test
    void shouldReleaseLockWhenJobFails() {
        final ScheduledJobLock lock = new ScheduledJobLock(jdbcTemplate, "instance-1");

        assertThatThrownBy(() -> lock.executeExclusively(JOB, Duration.ofMinutes(5), Duration.ZERO, () -> {
            throw new IllegalStateException("job failed");
        })).isInstanceOf(IllegalStateException.class);

        assertThat(lock.executeExclusively(JOB, Duration.ofMinutes(5), Duration.ZERO, () -> {
        })).isTrue();
    }
}
