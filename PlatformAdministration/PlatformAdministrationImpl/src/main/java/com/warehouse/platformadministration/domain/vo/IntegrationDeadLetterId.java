package com.warehouse.platformadministration.domain.vo;

import jakarta.persistence.Embeddable;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

import java.io.Serializable;
import java.util.UUID;

@Embeddable
public record IntegrationDeadLetterId(@JdbcTypeCode(SqlTypes.VARCHAR) UUID value) implements Serializable {

    public static IntegrationDeadLetterId nextId() {
        return new IntegrationDeadLetterId(UUID.randomUUID());
    }
}
