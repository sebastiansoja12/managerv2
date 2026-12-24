package com.warehouse.process.application.service;

import java.time.Instant;
import java.util.concurrent.locks.ReentrantLock;
import java.util.function.Consumer;

import com.warehouse.commonassets.identificator.TenantId;
import com.warehouse.commonassets.identificator.ProcessId;
import com.warehouse.process.domain.model.ProcessLog;

final class InFlightProcess {

    private final ReentrantLock lock = new ReentrantLock();
    private final ProcessLog processLog;
    private final TenantId tenantId;
    private boolean stored;

    InFlightProcess(final ProcessLog processLog, final TenantId tenantId) {
        this.processLog = processLog;
        this.tenantId = tenantId;
    }

    boolean change(final Consumer<ProcessLog> change) {
        this.lock.lock();
        try {
            if (this.stored) {
                return false;
            }
            change.accept(this.processLog);
            return true;
        } finally {
            this.lock.unlock();
        }
    }

    boolean store(final Consumer<ProcessLog> store) {
        this.lock.lock();
        try {
            if (this.stored) {
                return false;
            }
            store.accept(this.processLog);
            this.stored = true;
            return true;
        } finally {
            this.lock.unlock();
        }
    }

    boolean isUnchangedSince(final Instant threshold) {
        this.lock.lock();
        try {
            return !this.processLog.modifiedAt().isAfter(threshold);
        } finally {
            this.lock.unlock();
        }
    }

    boolean belongsTo(final TenantId tenantId) {
        return this.tenantId.equals(tenantId);
    }

    ProcessId processId() {
        return this.processLog.processId();
    }

    TenantId tenantId() {
        return this.tenantId;
    }
}
