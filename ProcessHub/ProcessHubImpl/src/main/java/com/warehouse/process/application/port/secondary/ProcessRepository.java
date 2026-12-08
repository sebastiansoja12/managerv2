package com.warehouse.process.application.port.secondary;

import java.util.Optional;

import com.warehouse.commonassets.identificator.ProcessId;
import com.warehouse.commonassets.identificator.UserId;
import com.warehouse.process.domain.model.ProcessLog;

public interface ProcessRepository {

    void save(final ProcessLog processLog);

    Optional<ProcessLog> findById(final ProcessId processId);

    Optional<ProcessLog> findByIdForUpdate(final ProcessId processId);

    Optional<ProcessLog> findByIdForUser(final ProcessId processId, final UserId userId);
}
