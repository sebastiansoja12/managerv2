package com.warehouse.process.infrastructure.adapter.secondary.entity.read;

import java.util.HashSet;
import java.util.Set;

import com.warehouse.process.infrastructure.adapter.secondary.entity.ProcessLogBaseEntity;

import jakarta.persistence.*;

@Entity
@Table(name = "process_logs_rd")
@Access(AccessType.FIELD)
public class ProcessLogReadEntity extends ProcessLogBaseEntity {

    @OneToMany(
            mappedBy = "processLog",
            fetch = FetchType.LAZY,
            cascade = CascadeType.ALL,
            orphanRemoval = true
    )
    private Set<CommunicationLogReadEntity> communicationLogs = new HashSet<>();

    protected ProcessLogReadEntity() {

    }

    private ProcessLogReadEntity(final ProcessLogReadEntityBuilder builder) {
        super(builder);
        this.communicationLogs = builder.communicationLogs;
    }

    public static ProcessLogReadEntityBuilder builder() {
        return new ProcessLogReadEntityBuilder();
    }

    public Set<CommunicationLogReadEntity> getCommunicationLogs() {
        if (communicationLogs == null) {
            communicationLogs = new HashSet<>();
        }
        return communicationLogs;
    }

    public void addCommunicationLog(final CommunicationLogReadEntity child) {
        getCommunicationLogs().add(child);
    }

    public static class ProcessLogReadEntityBuilder extends ProcessLogBaseEntity.ProcessLogBaseEntityBuilder<ProcessLogReadEntity, ProcessLogReadEntityBuilder> {

        private Set<CommunicationLogReadEntity> communicationLogs = new HashSet<>();

        ProcessLogReadEntityBuilder() {
        }

        public ProcessLogReadEntityBuilder communicationLogs(final Set<CommunicationLogReadEntity> communicationLogs) {
            this.communicationLogs = communicationLogs;
            return this;
        }

        @Override
        protected ProcessLogReadEntityBuilder self() {
            return this;
        }

        @Override
        public ProcessLogReadEntity build() {
            return new ProcessLogReadEntity(this);
        }
    }
}
