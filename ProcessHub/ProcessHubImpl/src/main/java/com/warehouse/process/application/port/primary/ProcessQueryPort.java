package com.warehouse.process.application.port.primary;

import com.warehouse.commonassets.identificator.ProcessId;
import com.warehouse.commonassets.identificator.UserId;
import com.warehouse.process.application.port.primary.query.FindProcessLogsQuery;
import com.warehouse.process.application.port.primary.result.ProcessLogPage;
import com.warehouse.process.domain.vo.ProcessLogSnapshot;

public interface ProcessQueryPort {

    ProcessLogSnapshot findById(final ProcessId processId);

    ProcessLogPage findAll(final FindProcessLogsQuery query);

    String findUsername(final UserId userId);
}
