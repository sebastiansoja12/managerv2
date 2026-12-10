package com.warehouse.process.infrastructure.adapter.secondary.entity.write;

import java.util.HashSet;
import java.util.Set;

import com.warehouse.commonassets.identificator.OperatorId;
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
    private Set<CommunicationLogWriteEntity> communicationLogs = new HashSet<>();

    @Version
    @Column(name = "version")
    private Long version;

    protected ProcessLogWriteEntity() {
    }

    private ProcessLogWriteEntity(final ProcessLogWriteEntityBuilder builder) {
        super(builder);
        this.version = builder.version;
    }

    public static ProcessLogWriteEntityBuilder builder() {
        return new ProcessLogWriteEntityBuilder();
    }

    public Set<CommunicationLogWriteEntity> getCommunicationLogs() {
        return this.communicationLogs;
    }

    public void addCommunicationLog(final CommunicationLogWriteEntity child) {
        this.communicationLogs.add(child);
    }

    public Long getVersion() {
        return version;
    }

    @Override
    public void assignOperator(final OperatorId operatorId) {
        super.assignOperator(operatorId);
        this.communicationLogs.forEach(child -> child.assignOperator(operatorId));
    }

    public static class ProcessLogWriteEntityBuilder extends ProcessLogBaseEntity.ProcessLogBaseEntityBuilder<ProcessLogWriteEntity, ProcessLogWriteEntityBuilder> {

        private Long version;

        ProcessLogWriteEntityBuilder() {
        }

        public ProcessLogWriteEntityBuilder version(final Long version) {
            this.version = version;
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
