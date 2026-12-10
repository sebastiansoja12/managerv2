package com.warehouse.process.application.port.secondary;

import java.time.Instant;
import java.util.Optional;

import com.warehouse.commonassets.identificator.ProcessId;
import com.warehouse.commonassets.identificator.UserId;
import com.warehouse.process.application.port.primary.query.FindProcessLogsQuery;
import com.warehouse.process.application.port.primary.result.ProcessLogPage;
import com.warehouse.process.domain.vo.ProcessLogSnapshot;

public interface ProcessReadModelRepository {

    void sync(final ProcessLogSnapshot snapshot);

    Optional<Instant> findModifiedAt(final ProcessId processId);

    ProcessLogPage findPage(final FindProcessLogsQuery query);

    ProcessLogPage findPageForUser(final FindProcessLogsQuery query, final UserId userId);
}
