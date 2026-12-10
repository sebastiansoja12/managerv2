package com.warehouse.process.application.port.primary;

import com.warehouse.process.domain.vo.ProcessLogSnapshot;

public interface ProcessReadModelSyncPort {

    void syncReadModel(final ProcessLogSnapshot snapshot);
}
