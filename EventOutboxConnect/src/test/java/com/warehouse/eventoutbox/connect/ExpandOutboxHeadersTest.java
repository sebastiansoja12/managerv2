package com.warehouse.eventoutbox.connect;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.util.Map;
import java.util.stream.StreamSupport;

import org.apache.kafka.connect.data.Schema;
import org.apache.kafka.connect.errors.DataException;
import org.apache.kafka.connect.header.ConnectHeaders;
import org.apache.kafka.connect.header.Header;
import org.apache.kafka.connect.source.SourceRecord;
import org.junit.jupiter.api.Test;

class ExpandOutboxHeadersTest {

    private final ExpandOutboxHeaders<SourceRecord> transformation = new ExpandOutboxHeaders<>();

    @Test
    void shouldReplaceOutboxHeadersWithOneHeaderPerEntry() {
        this.transformation.configure(Map.of());
        final ConnectHeaders headers = new ConnectHeaders();
        headers.addString("id", "event-1");
        headers.addString("outbox_headers", "{\"ce_type\":\"shipment.created\",\"traceparent\":\"00-a-b-01\",\"note\":\"say \\\"hi\\\"\"}");

        final SourceRecord transformed = this.transformation.apply(record(headers));

        assertThat(transformed.headers().lastWithName("outbox_headers")).isNull();
        assertThat(values(transformed)).containsExactly(
                Map.entry("id", "event-1"),
                Map.entry("ce_type", "shipment.created"),
                Map.entry("traceparent", "00-a-b-01"),
                Map.entry("note", "say \"hi\""));
        assertThat(transformed.value()).isEqualTo("{\"shipmentId\":1}");
        assertThat(transformed.key()).isEqualTo("SH-1");
        assertThat(transformed.topic()).isEqualTo("shipment.created");
    }

    @Test
    void shouldUseConfiguredHeaderName() {
        this.transformation.configure(Map.of(ExpandOutboxHeaders.HEADER_NAME_CONFIG, "custom"));
        final ConnectHeaders headers = new ConnectHeaders();
        headers.addString("custom", "{\"ce_id\":\"1\"}");

        assertThat(values(this.transformation.apply(record(headers)))).containsExactly(Map.entry("ce_id", "1"));
    }

    @Test
    void shouldLeaveRecordWithoutOutboxHeadersUnchanged() {
        this.transformation.configure(Map.of());
        final SourceRecord record = record(new ConnectHeaders());

        assertThat(this.transformation.apply(record)).isSameAs(record);
    }

    @Test
    void shouldRejectHeadersThatAreNotAJsonObjectOfStrings() {
        this.transformation.configure(Map.of());
        final ConnectHeaders headers = new ConnectHeaders();
        headers.addString("outbox_headers", "{\"attempts\":3}");

        assertThatThrownBy(() -> this.transformation.apply(record(headers)))
                .isInstanceOf(DataException.class)
                .hasMessageContaining("attempts");
    }

    private static SourceRecord record(final ConnectHeaders headers) {
        return new SourceRecord(Map.of(), Map.of(), "shipment.created", null,
                Schema.OPTIONAL_STRING_SCHEMA, "SH-1", Schema.STRING_SCHEMA, "{\"shipmentId\":1}", 0L, headers);
    }

    private static Iterable<Map.Entry<String, String>> values(final SourceRecord record) {
        return StreamSupport.stream(record.headers().spliterator(), false)
                .map((Header header) -> Map.entry(header.key(), header.value().toString()))
                .toList();
    }
}
