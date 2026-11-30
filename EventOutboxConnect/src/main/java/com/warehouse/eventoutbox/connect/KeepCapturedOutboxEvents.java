package com.warehouse.eventoutbox.connect;

import org.apache.kafka.common.config.ConfigDef;
import org.apache.kafka.connect.connector.ConnectRecord;
import org.apache.kafka.connect.header.Header;
import org.apache.kafka.connect.transforms.Transformation;

import java.util.Map;

public class KeepCapturedOutboxEvents<R extends ConnectRecord<R>> implements Transformation<R> {

    public static final String HEADER_NAME_CONFIG = "header.name";
    public static final String DEFAULT_HEADER_NAME = "outbox_status";
    public static final String CAPTURED = "CAPTURED";

    private static final ConfigDef CONFIG_DEF = new ConfigDef()
            .define(HEADER_NAME_CONFIG, ConfigDef.Type.STRING, DEFAULT_HEADER_NAME, ConfigDef.Importance.MEDIUM,
                    "Name of the header that holds the outbox status column");

    private String headerName = DEFAULT_HEADER_NAME;

    @Override
    public void configure(final Map<String, ?> configs) {
        final Object configured = configs.get(HEADER_NAME_CONFIG);
        this.headerName = configured == null ? DEFAULT_HEADER_NAME : configured.toString();
    }

    @Override
    public R apply(final R record) {
        final Header status = record.headers().lastWithName(this.headerName);
        if (status == null || status.value() == null || !CAPTURED.equals(status.value().toString())) {
            return null;
        }
        return record.newRecord(record.topic(), record.kafkaPartition(), record.keySchema(), record.key(),
                record.valueSchema(), record.value(), record.timestamp(),
                record.headers().duplicate().remove(this.headerName));
    }

    @Override
    public ConfigDef config() {
        return CONFIG_DEF;
    }

    @Override
    public void close() {
    }
}
