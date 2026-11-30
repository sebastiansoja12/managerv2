package com.warehouse.process.infrastructure.adapter.secondary.entity.read;

import com.warehouse.process.infrastructure.adapter.secondary.entity.CommunicationLogBaseEntity;

import jakarta.persistence.*;


@Entity
@Table(name = "communication_log_details_rd")
@Access(AccessType.FIELD)
public class CommunicationLogReadEntity extends CommunicationLogBaseEntity {

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "process_id", columnDefinition = "UUID")
    private ProcessLogReadEntity processLog;

    protected CommunicationLogReadEntity() {
    }

    private CommunicationLogReadEntity(final CommunicationLogReadEntityBuilder builder) {
        super(builder);
        this.processLog = builder.processLog;
    }

    public static CommunicationLogReadEntityBuilder builder() {
        return new CommunicationLogReadEntityBuilder();
    }

    public ProcessLogReadEntity getProcessLog() {
        return processLog;
    }

    public static class CommunicationLogReadEntityBuilder extends CommunicationLogBaseEntity.CommunicationLogBaseEntityBuilder<CommunicationLogReadEntity, CommunicationLogReadEntityBuilder> {

        private ProcessLogReadEntity processLog;

        CommunicationLogReadEntityBuilder() {
        }

        public CommunicationLogReadEntityBuilder processLog(final ProcessLogReadEntity processLog) {
            this.processLog = processLog;
            return this;
        }

        @Override
        protected CommunicationLogReadEntityBuilder self() {
            return this;
        }

        @Override
        public CommunicationLogReadEntity build() {
            return new CommunicationLogReadEntity(this);
        }
    }
}
