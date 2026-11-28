package com.warehouse.commonassets.identificator;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.time.Clock;
import java.time.Instant;
import java.time.ZoneOffset;
import java.util.HashSet;
import java.util.Set;

import org.junit.jupiter.api.Test;

class TimeOrderedIdGeneratorTest {

    private static final Instant NOW = Instant.parse("2026-11-28T10:00:00Z");

    @Test
    void shouldGenerateUniqueIncreasingPositiveValuesWithinOneMillisecond() {
        final TimeOrderedIdGenerator generator = new TimeOrderedIdGenerator(Clock.fixed(NOW, ZoneOffset.UTC), 3L);
        final Set<Long> values = new HashSet<>();
        long previous = 0L;

        for (int index = 0; index < 20_000; index++) {
            final long value = generator.next();
            assertTrue(value > previous);
            assertTrue(values.add(value));
            previous = value;
        }
    }

    @Test
    void shouldEncodeTimestampAndNode() {
        final TimeOrderedIdGenerator generator = new TimeOrderedIdGenerator(Clock.fixed(NOW, ZoneOffset.UTC), 5L);

        final long value = generator.next();

        assertEquals(NOW.toEpochMilli() - TimeOrderedIdGenerator.EPOCH_MILLIS,
                value >>> (TimeOrderedIdGenerator.NODE_BITS + TimeOrderedIdGenerator.SEQUENCE_BITS));
        assertEquals(5L, (value >>> TimeOrderedIdGenerator.SEQUENCE_BITS) & TimeOrderedIdGenerator.MAX_NODE_ID);
    }

    @Test
    void shouldStayMonotonicWhenClockMovesBackwards() {
        final MutableClock clock = new MutableClock(NOW);
        final TimeOrderedIdGenerator generator = new TimeOrderedIdGenerator(clock, 0L);
        final long beforeClockMovedBack = generator.next();
        clock.set(NOW.minusSeconds(5));

        assertTrue(generator.next() > beforeClockMovedBack);
    }

    @Test
    void shouldRejectNodeIdOutOfRange() {
        assertThrows(IllegalArgumentException.class,
                () -> new TimeOrderedIdGenerator(Clock.systemUTC(), TimeOrderedIdGenerator.MAX_NODE_ID + 1));
    }

    @Test
    void shouldGenerateShipmentIdThroughGenerator() {
        assertTrue(ShipmentId.nextId().getValue() > 0L);
    }

    private static final class MutableClock extends Clock {

        private Instant instant;

        private MutableClock(final Instant instant) {
            this.instant = instant;
        }

        private void set(final Instant instant) {
            this.instant = instant;
        }

        @Override
        public ZoneOffset getZone() {
            return ZoneOffset.UTC;
        }

        @Override
        public Clock withZone(final java.time.ZoneId zone) {
            return this;
        }

        @Override
        public Instant instant() {
            return this.instant;
        }
    }
}
