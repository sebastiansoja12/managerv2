package com.warehouse.organisationstructure.subscription.infrastructure.adapter.primary;

import java.util.Objects;

import com.warehouse.commonassets.identificator.OperatorId;
import org.springframework.core.convert.converter.Converter;

public class OperatorIdPathConverter implements Converter<String, OperatorId> {

    @Override
    public OperatorId convert(final String source) {
        Objects.requireNonNull(source, "source is marked non-null but is null");
        final long operatorId = Long.parseLong(source.trim());
        if (operatorId <= 0) {
            throw new IllegalArgumentException("Operator id must be positive");
        }
        return OperatorId.of(operatorId);
    }
}
