package com.warehouse.deliveryprotection.identificator;

import java.time.Clock;
import java.util.Objects;

final class TimeOrderedIdGenerator {

    private static final long EPOCH_MILLIS = 1704067200000L;
    private static final int NODE_BITS = 10;
    private static final int SEQUENCE_BITS = 12;
    private static final long MAX_NODE_ID = (1L << NODE_BITS) - 1;
    private static final long MAX_SEQUENCE = (1L << SEQUENCE_BITS) - 1;

    private static final TimeOrderedIdGenerator INSTANCE = new TimeOrderedIdGenerator(Clock.systemUTC(),
            Long.parseLong(System.getProperty("manager.node-id",
                    Objects.requireNonNullElse(System.getenv("MANAGER_NODE_ID"), "0"))));

    private final Clock clock;
    private final long nodeId;
    private long lastTimestamp = -1L;
    private long sequence;

    private TimeOrderedIdGenerator(final Clock clock, final long nodeId) {
        if (nodeId < 0 || nodeId > MAX_NODE_ID) {
            throw new IllegalArgumentException("Node id must be between 0 and " + MAX_NODE_ID);
        }
        this.clock = clock;
        this.nodeId = nodeId;
    }

    static long nextValue() {
        return INSTANCE.next();
    }

    private synchronized long next() {
        final long now = this.clock.millis() - EPOCH_MILLIS;
        if (now > this.lastTimestamp) {
            this.lastTimestamp = now;
            this.sequence = 0L;
        } else {
            this.sequence = (this.sequence + 1) & MAX_SEQUENCE;
            if (this.sequence == 0L) {
                this.lastTimestamp++;
            }
        }
        return (this.lastTimestamp << (NODE_BITS + SEQUENCE_BITS)) | (this.nodeId << SEQUENCE_BITS) | this.sequence;
    }
}
