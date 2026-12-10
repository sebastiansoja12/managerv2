package com.warehouse.process.infrastructure.adapter.secondary.entity.read;

import java.util.HashSet;
import java.util.Set;

import com.warehouse.commonassets.identificator.OperatorId;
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
    }

    public static ProcessLogReadEntityBuilder builder() {
        return new ProcessLogReadEntityBuilder();
    }

    public Set<CommunicationLogReadEntity> getCommunicationLogs() {
        return communicationLogs;
    }

    public void addCommunicationLog(final CommunicationLogReadEntity child) {
        this.communicationLogs.add(child);
    }

    @Override
    public void assignOperator(final OperatorId operatorId) {
        super.assignOperator(operatorId);
        this.communicationLogs.forEach(child -> child.assignOperator(operatorId));
    }

    public static class ProcessLogReadEntityBuilder extends ProcessLogBaseEntity.ProcessLogBaseEntityBuilder<ProcessLogReadEntity, ProcessLogReadEntityBuilder> {

        ProcessLogReadEntityBuilder() {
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
