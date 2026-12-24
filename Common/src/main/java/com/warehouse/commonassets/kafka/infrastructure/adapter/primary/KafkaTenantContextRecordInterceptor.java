package com.warehouse.commonassets.kafka.infrastructure.adapter.primary;

import com.warehouse.commonassets.context.TenantContext;
import com.warehouse.commonassets.identificator.DepartmentId;
import com.warehouse.commonassets.identificator.TenantId;
import com.warehouse.commonassets.identificator.UserId;
import com.warehouse.eventoutbox.kafka.KafkaEventHeaders;
import org.apache.kafka.clients.consumer.Consumer;
import org.apache.kafka.clients.consumer.ConsumerRecord;
import org.apache.kafka.common.header.Header;
import org.springframework.kafka.listener.RecordInterceptor;

import java.nio.charset.StandardCharsets;
import java.util.Optional;

public class KafkaTenantContextRecordInterceptor implements RecordInterceptor<String, String> {

    private final TenantContext tenantContext;

    public KafkaTenantContextRecordInterceptor(final TenantContext tenantContext) {
        this.tenantContext = tenantContext;
    }

    @Override
    public ConsumerRecord<String, String> intercept(final ConsumerRecord<String, String> record,
                                                   final Consumer<String, String> consumer) {
        final Optional<TenantId> tenantId = tenantId(record);
        final Optional<UserId> userId = userId(record);
        final Optional<DepartmentId> departmentId = departmentId(record);
        if (tenantId.isEmpty()) {
            if (userId.isPresent() || departmentId.isPresent()) {
                throw new IllegalStateException("Kafka record " + coordinates(record)
                        + " has user or department headers without " + KafkaEventHeaders.TENANT_ID);
            }
            this.tenantContext.clear();
            return record;
        }
        this.tenantContext.assignTenantContext(
                tenantId.get(),
                userId.orElse(null),
                departmentId.orElse(null));
        return record;
    }

    @Override
    public void afterRecord(final ConsumerRecord<String, String> record,
                            final Consumer<String, String> consumer) {
        this.tenantContext.clear();
    }

    private Optional<TenantId> tenantId(final ConsumerRecord<String, String> record) {
        return identifier(record, KafkaEventHeaders.TENANT_ID).map(TenantId::of);
    }

    private Optional<UserId> userId(final ConsumerRecord<String, String> record) {
        return identifier(record, KafkaEventHeaders.USER_ID).map(UserId::new);
    }

    private Optional<DepartmentId> departmentId(final ConsumerRecord<String, String> record) {
        return identifier(record, KafkaEventHeaders.DEPARTMENT_ID).map(DepartmentId::new);
    }

    private Optional<Long> identifier(final ConsumerRecord<String, String> record, final String headerName) {
        final Header header = record.headers().lastHeader(headerName);
        if (header == null) {
            return Optional.empty();
        }

        final String value = header.value() == null ? null : new String(header.value(), StandardCharsets.UTF_8);
        try {
            return Optional.of(Long.valueOf(value));
        } catch (final NumberFormatException exception) {
            throw new IllegalStateException("Kafka record " + coordinates(record)
                    + " has invalid " + headerName + " header: " + value, exception);
        }
    }

    private String coordinates(final ConsumerRecord<String, String> record) {
        return record.topic() + "-" + record.partition() + "@" + record.offset();
    }
}
