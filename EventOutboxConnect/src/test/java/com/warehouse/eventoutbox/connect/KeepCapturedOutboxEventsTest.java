package com.warehouse.eventoutbox.connect;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.Map;

import org.apache.kafka.connect.data.Schema;
import org.apache.kafka.connect.header.ConnectHeaders;
import org.apache.kafka.connect.source.SourceRecord;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class KeepCapturedOutboxEventsTest {

    private final KeepCapturedOutboxEvents<SourceRecord> transformation = new KeepCapturedOutboxEvents<>();

    @BeforeEach
    void setUp() {
        this.transformation.configure(Map.of());
    }

    @Test
    void shouldKeepCapturedEventWithoutStatusHeader() {
        final SourceRecord transformed = this.transformation.apply(record("CAPTURED"));

        assertThat(transformed).isNotNull();
        assertThat(transformed.headers().lastWithName("outbox_status")).isNull();
        assertThat(transformed.headers().lastWithName("id").value()).isEqualTo("event-1");
        assertThat(transformed.value()).isEqualTo("{}");
    }

    @Test
    void shouldDropEventOwnedByRelay() {
        assertThat(this.transformation.apply(record("PENDING"))).isNull();
    }

    @Test
    void shouldDropEventWithoutStatus() {
        assertThat(this.transformation.apply(record(null))).isNull();
    }

    private static SourceRecord record(final String status) {
        final ConnectHeaders headers = new ConnectHeaders();
        headers.addString("id", "event-1");
        if (status != null) {
            headers.addString("outbox_status", status);
        }
        return new SourceRecord(Map.of(), Map.of(), "shipment.created", null,
                Schema.OPTIONAL_STRING_SCHEMA, "SH-1", Schema.STRING_SCHEMA, "{}", 0L, headers);
    }
}
