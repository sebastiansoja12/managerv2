package com.warehouse.eventoutbox.connect;

import org.apache.kafka.common.config.ConfigDef;
import org.apache.kafka.connect.connector.ConnectRecord;
import org.apache.kafka.connect.data.Schema;
import org.apache.kafka.connect.errors.DataException;
import org.apache.kafka.connect.header.Header;
import org.apache.kafka.connect.header.Headers;
import org.apache.kafka.connect.transforms.Transformation;
import tools.jackson.core.JacksonException;
import tools.jackson.core.JsonParser;
import tools.jackson.core.JsonToken;
import tools.jackson.core.ObjectReadContext;
import tools.jackson.core.json.JsonFactory;

import java.util.LinkedHashMap;
import java.util.Map;

public class ExpandOutboxHeaders<R extends ConnectRecord<R>> implements Transformation<R> {

    public static final String HEADER_NAME_CONFIG = "header.name";
    public static final String DEFAULT_HEADER_NAME = "outbox_headers";

    private static final ConfigDef CONFIG_DEF = new ConfigDef()
            .define(HEADER_NAME_CONFIG, ConfigDef.Type.STRING, DEFAULT_HEADER_NAME, ConfigDef.Importance.MEDIUM,
                    "Name of the header that holds the outbox headers column as a JSON object");

    private static final JsonFactory JSON_FACTORY = new JsonFactory();

    private String headerName = DEFAULT_HEADER_NAME;

    @Override
    public void configure(final Map<String, ?> configs) {
        final Object configured = configs.get(HEADER_NAME_CONFIG);
        this.headerName = configured == null ? DEFAULT_HEADER_NAME : configured.toString();
    }

    @Override
    public R apply(final R record) {
        final Header outboxHeaders = record.headers().lastWithName(this.headerName);
        if (outboxHeaders == null) {
            return record;
        }
        final Headers headers = record.headers().duplicate().remove(this.headerName);
        if (outboxHeaders.value() != null) {
            parse(outboxHeaders.value().toString()).forEach((name, value) -> headers.add(name, value, Schema.STRING_SCHEMA));
        }
        return record.newRecord(record.topic(), record.kafkaPartition(), record.keySchema(), record.key(),
                record.valueSchema(), record.value(), record.timestamp(), headers);
    }

    private Map<String, String> parse(final String json) {
        final Map<String, String> entries = new LinkedHashMap<>();
        try (JsonParser parser = JSON_FACTORY.createParser(ObjectReadContext.empty(), json)) {
            if (parser.nextToken() != JsonToken.START_OBJECT) {
                throw new DataException("Header " + this.headerName + " is not a JSON object");
            }
            while (parser.nextToken() == JsonToken.PROPERTY_NAME) {
                final String name = parser.currentName();
                final JsonToken value = parser.nextToken();
                if (value == JsonToken.VALUE_STRING) {
                    entries.put(name, parser.getString());
                } else if (value != JsonToken.VALUE_NULL) {
                    throw new DataException("Header " + this.headerName + "." + name + " is not a string");
                }
            }
        } catch (final JacksonException exception) {
            throw new DataException("Header " + this.headerName + " is not valid JSON", exception);
        }
        return entries;
    }

    @Override
    public ConfigDef config() {
        return CONFIG_DEF;
    }

    @Override
    public void close() {
    }
}
