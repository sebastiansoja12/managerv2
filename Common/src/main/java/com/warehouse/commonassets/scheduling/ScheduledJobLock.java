package com.warehouse.commonassets.scheduling;

import java.time.Duration;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.jdbc.core.JdbcTemplate;

public class ScheduledJobLock {

    private static final Logger log = LoggerFactory.getLogger(ScheduledJobLock.class);

    private static final String ACQUIRE = """
            INSERT INTO scheduled_job_lock (name, locked_at, locked_until, locked_by)
            VALUES (?, now(), now() + make_interval(secs => ?), ?)
            ON CONFLICT (name) DO UPDATE
               SET locked_at = now(),
                   locked_until = EXCLUDED.locked_until,
                   locked_by = EXCLUDED.locked_by
             WHERE scheduled_job_lock.locked_until <= now()
            """;

    private static final String RELEASE = """
            UPDATE scheduled_job_lock
               SET locked_until = GREATEST(now(), locked_at + make_interval(secs => ?))
             WHERE name = ?
               AND locked_by = ?
            """;

    private final JdbcTemplate jdbcTemplate;
    private final String instanceId;

    public ScheduledJobLock(final JdbcTemplate jdbcTemplate, final String instanceId) {
        this.jdbcTemplate = jdbcTemplate;
        this.instanceId = instanceId;
    }

    public boolean executeExclusively(final String jobName,
                                      final Duration lockAtMostFor,
                                      final Duration lockAtLeastFor,
                                      final Runnable job) {
        if (lockAtLeastFor.compareTo(lockAtMostFor) > 0) {
            throw new IllegalArgumentException("lockAtLeastFor must not exceed lockAtMostFor for job " + jobName);
        }
        final int acquired = this.jdbcTemplate.update(ACQUIRE, jobName, lockAtMostFor.toMillis() / 1000.0,
                this.instanceId);
        if (acquired == 0) {
            log.debug("Scheduled job {} skipped, another instance holds the lock", jobName);
            return false;
        }
        try {
            job.run();
            return true;
        } finally {
            this.jdbcTemplate.update(RELEASE, lockAtLeastFor.toMillis() / 1000.0, jobName, this.instanceId);
        }
    }
}
