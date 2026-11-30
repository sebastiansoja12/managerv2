package com.warehouse.eventoutbox.outbox.application.service;

import java.time.Clock;
import java.time.Duration;
import java.time.Instant;
import java.util.function.IntUnaryOperator;

import com.warehouse.eventoutbox.outbox.application.port.secondary.OutboxEventRepository;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class OutboxCleanup {

    private static final Logger log = LoggerFactory.getLogger(OutboxCleanup.class);

    private final OutboxEventRepository repository;
    private final Clock clock;
    private final Duration retention;
    private final int batchSize;

    public OutboxCleanup(final OutboxEventRepository repository,
                         final Clock clock,
                         final Duration retention,
                         final int batchSize) {
        this.repository = repository;
        this.clock = clock;
        this.retention = retention;
        this.batchSize = batchSize;
    }

    public void deleteExpired() {
        final Instant expiredBefore = this.clock.instant().minus(this.retention);
        final long published = deleteAll(limit -> this.repository.deletePublishedBefore(expiredBefore, limit));
        final long captured = deleteAll(limit -> this.repository.deleteCapturedBefore(expiredBefore, limit));
        if (published + captured > 0) {
            log.info("[outbox] deleted {} published and {} captured events older than {}",
                    published, captured, expiredBefore);
        }
    }

    private long deleteAll(final IntUnaryOperator deleteBatch) {
        long deletedTotal = 0;
        int deleted;
        do {
            deleted = deleteBatch.applyAsInt(this.batchSize);
            deletedTotal += deleted;
        } while (deleted == this.batchSize);
        return deletedTotal;
    }
}
