package com.warehouse.asyncjob.application.port.secondary;

import com.warehouse.asyncjob.domain.enumeration.ReadModelType;
import com.warehouse.commonassets.identificator.TenantId;

import java.time.LocalDate;

public interface ReadModelRebuildServicePort {

    ReadModelType type();

    void rebuild(final TenantId operatorId, final LocalDate dateFrom, final LocalDate dateTo);
}
