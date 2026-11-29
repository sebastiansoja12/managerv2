package com.warehouse.process.infrastructure.adapter.secondary.entity.write;


import com.warehouse.process.infrastructure.adapter.secondary.entity.CommunicationLogBaseEntity;

import jakarta.persistence.*;

@Entity
@Table(name = "communication_log_details")
@Access(AccessType.FIELD)
public class CommunicationLogWriteEntity extends CommunicationLogBaseEntity {

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "process_id", columnDefinition = "UUID")
    private ProcessLogWriteEntity processLog;

    protected CommunicationLogWriteEntity() {

    }

    private CommunicationLogWriteEntity(final CommunicationLogWriteEntityBuilder builder) {
        super(builder);
        this.processLog = builder.processLog;
    }

    public static CommunicationLogWriteEntityBuilder builder() {
        return new CommunicationLogWriteEntityBuilder();
    }

    public ProcessLogWriteEntity getProcessLog() {
        return processLog;
    }

    public static class CommunicationLogWriteEntityBuilder extends CommunicationLogBaseEntity.CommunicationLogBaseEntityBuilder<CommunicationLogWriteEntity, CommunicationLogWriteEntityBuilder> {

        private ProcessLogWriteEntity processLog;

        CommunicationLogWriteEntityBuilder() {
        }

        public CommunicationLogWriteEntityBuilder processLog(final ProcessLogWriteEntity processLog) {
            this.processLog = processLog;
            return this;
        }

        @Override
        protected CommunicationLogWriteEntityBuilder self() {
            return this;
        }

        @Override
        public CommunicationLogWriteEntity build() {
            return new CommunicationLogWriteEntity(this);
        }
    }
}
