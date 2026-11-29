package com.warehouse.process.infrastructure.adapter.secondary.entity.write;

import java.util.HashSet;
import java.util.Set;

import com.warehouse.process.infrastructure.adapter.secondary.entity.ProcessLogBaseEntity;

import jakarta.persistence.*;

@Entity
@Table(name = "process_logs")
@Access(AccessType.FIELD)
public class ProcessLogWriteEntity extends ProcessLogBaseEntity {

    @OneToMany(
            mappedBy = "processLog",
            fetch = FetchType.LAZY,
            cascade = CascadeType.ALL,
            orphanRemoval = true
    )
    private Set<CommunicationLogWriteEntity> communicationLogs;

    protected ProcessLogWriteEntity() {

    }

    private ProcessLogWriteEntity(final ProcessLogWriteEntityBuilder builder) {
        super(builder);
        this.communicationLogs = builder.communicationLogs;
    }

    public static ProcessLogWriteEntityBuilder builder() {
        return new ProcessLogWriteEntityBuilder();
    }

    public Set<CommunicationLogWriteEntity> getCommunicationLogs() {
        if (communicationLogs == null) {
            this.communicationLogs = new HashSet<>();
        }
        return this.communicationLogs;
    }

    public void addCommunicationLog(final CommunicationLogWriteEntity child) {
        this.communicationLogs.add(child);
    }

    public static class ProcessLogWriteEntityBuilder extends ProcessLogBaseEntity.ProcessLogBaseEntityBuilder<ProcessLogWriteEntity, ProcessLogWriteEntityBuilder> {

        private Set<CommunicationLogWriteEntity> communicationLogs;

        ProcessLogWriteEntityBuilder() {
        }

        public ProcessLogWriteEntityBuilder communicationLogs(final Set<CommunicationLogWriteEntity> communicationLogs) {
            this.communicationLogs = communicationLogs;
            return this;
        }

        @Override
        protected ProcessLogWriteEntityBuilder self() {
            return this;
        }

        @Override
        public ProcessLogWriteEntity build() {
            return new ProcessLogWriteEntity(this);
        }
    }
}
