package com.warehouse.organisationstructure.subscription.infrastructure.adapter.primary;

import java.util.Objects;

import com.warehouse.commonassets.identificator.TenantId;
import org.springframework.core.convert.converter.Converter;

public class OperatorIdPathConverter implements Converter<String, TenantId> {

    @Override
    public TenantId convert(final String source) {
        Objects.requireNonNull(source, "source is marked non-null but is null");
        final long operatorId = Long.parseLong(source.trim());
        if (operatorId <= 0) {
            throw new IllegalArgumentException("Operator id must be positive");
        }
        return TenantId.of(operatorId);
    }
}
