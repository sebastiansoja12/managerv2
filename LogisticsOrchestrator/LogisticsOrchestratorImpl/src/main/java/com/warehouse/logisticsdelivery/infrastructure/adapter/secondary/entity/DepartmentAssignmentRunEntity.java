package com.warehouse.logisticsdelivery.infrastructure.adapter.secondary.entity;

import com.warehouse.commonassets.identificator.DepartmentAssignmentRunId;
import com.warehouse.commonassets.identificator.DepartmentId;
import com.warehouse.commonassets.model.BelongsToOperator;
import com.warehouse.logisticsdelivery.domain.enumeration.CourierAssignmentDateField;
import com.warehouse.logisticsdelivery.domain.enumeration.DepartmentAssignmentRunStatus;
import jakarta.persistence.AttributeOverride;
import jakarta.persistence.Column;
import jakarta.persistence.Embedded;
import jakarta.persistence.EmbeddedId;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Table;
import jakarta.persistence.Version;

import java.time.Instant;
import java.time.LocalDateTime;

@Entity(name = "delivery.DepartmentAssignmentRunEntity")
@Table(name = "department_assignment_run")
public class DepartmentAssignmentRunEntity extends BelongsToOperator {

    @EmbeddedId
    @AttributeOverride(name = "value", column = @Column(name = "id", nullable = false))
    private DepartmentAssignmentRunId runId;

    @Version
    @Column(name = "version", nullable = false)
    private Long version;

    @Embedded
    @AttributeOverride(name = "value", column = @Column(name = "department_id", nullable = false))
    private DepartmentId departmentId;

    @Enumerated(EnumType.STRING)
    @Column(name = "date_field", nullable = false)
    private CourierAssignmentDateField dateField;

    @Column(name = "window_from", nullable = false)
    private Instant windowFrom;

    @Column(name = "window_to", nullable = false)
    private Instant windowTo;

    @Column(name = "backlog_from", nullable = false)
    private Instant backlogFrom;

    @Column(name = "batch_size", nullable = false)
    private int batchSize;

    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false)
    private DepartmentAssignmentRunStatus status;

    @Column(name = "cursor_date")
    private LocalDateTime cursorDate;

    @Column(name = "cursor_id")
    private String cursorId;

    @Column(name = "max_eligible_at")
    private Instant maxEligibleAt;

    @Column(name = "watermark")
    private Instant watermark;

    @Column(name = "retries", nullable = false)
    private int retries;

    @Column(name = "lease_owner")
    private String leaseOwner;

    @Column(name = "lease_until")
    private Instant leaseUntil;

    @Column(name = "summary", columnDefinition = "TEXT")
    private String summary;

    @Column(name = "error", length = 1000)
    private String error;

    @Column(name = "created_at", nullable = false, updatable = false)
    private Instant createdAt;

    @Column(name = "updated_at", nullable = false)
    private Instant updatedAt;

    protected DepartmentAssignmentRunEntity() {
    }

    private DepartmentAssignmentRunEntity(final DepartmentAssignmentRunId runId,
                                          final Long version,
                                          final DepartmentId departmentId,
                                          final CourierAssignmentDateField dateField,
                                          final Instant windowFrom,
                                          final Instant windowTo,
                                          final Instant backlogFrom,
                                          final int batchSize,
                                          final DepartmentAssignmentRunStatus status,
                                          final LocalDateTime cursorDate,
                                          final String cursorId,
                                          final Instant maxEligibleAt,
                                          final Instant watermark,
                                          final int retries,
                                          final String leaseOwner,
                                          final Instant leaseUntil,
                                          final String summary,
                                          final String error,
                                          final Instant createdAt,
                                          final Instant updatedAt) {
        this.runId = runId;
        this.version = version;
        this.departmentId = departmentId;
        this.dateField = dateField;
        this.windowFrom = windowFrom;
        this.windowTo = windowTo;
        this.backlogFrom = backlogFrom;
        this.batchSize = batchSize;
        this.status = status;
        this.cursorDate = cursorDate;
        this.cursorId = cursorId;
        this.maxEligibleAt = maxEligibleAt;
        this.watermark = watermark;
        this.retries = retries;
        this.leaseOwner = leaseOwner;
        this.leaseUntil = leaseUntil;
        this.summary = summary;
        this.error = error;
        this.createdAt = createdAt;
        this.updatedAt = updatedAt;
    }

    public static DepartmentAssignmentRunEntityBuilder builder() {
        return new DepartmentAssignmentRunEntityBuilder();
    }

    public DepartmentAssignmentRunId getRunId() {
        return runId;
    }

    public Long getVersion() {
        return version;
    }

    public DepartmentId getDepartmentId() {
        return departmentId;
    }

    public CourierAssignmentDateField getDateField() {
        return dateField;
    }

    public Instant getWindowFrom() {
        return windowFrom;
    }

    public Instant getWindowTo() {
        return windowTo;
    }

    public Instant getBacklogFrom() {
        return backlogFrom;
    }

    public int getBatchSize() {
        return batchSize;
    }

    public DepartmentAssignmentRunStatus getStatus() {
        return status;
    }

    public LocalDateTime getCursorDate() {
        return cursorDate;
    }

    public String getCursorId() {
        return cursorId;
    }

    public Instant getMaxEligibleAt() {
        return maxEligibleAt;
    }

    public Instant getWatermark() {
        return watermark;
    }

    public int getRetries() {
        return retries;
    }

    public String getLeaseOwner() {
        return leaseOwner;
    }

    public Instant getLeaseUntil() {
        return leaseUntil;
    }

    public String getSummary() {
        return summary;
    }

    public String getError() {
        return error;
    }

    public Instant getCreatedAt() {
        return createdAt;
    }

    public Instant getUpdatedAt() {
        return updatedAt;
    }

    public static class DepartmentAssignmentRunEntityBuilder {

        private DepartmentAssignmentRunId runId;
        private Long version;
        private DepartmentId departmentId;
        private CourierAssignmentDateField dateField;
        private Instant windowFrom;
        private Instant windowTo;
        private Instant backlogFrom;
        private int batchSize;
        private DepartmentAssignmentRunStatus status;
        private LocalDateTime cursorDate;
        private String cursorId;
        private Instant maxEligibleAt;
        private Instant watermark;
        private int retries;
        private String leaseOwner;
        private Instant leaseUntil;
        private String summary;
        private String error;
        private Instant createdAt;
        private Instant updatedAt;

        DepartmentAssignmentRunEntityBuilder() {
        }

        public DepartmentAssignmentRunEntityBuilder runId(final DepartmentAssignmentRunId runId) {
            this.runId = runId;
            return this;
        }

        public DepartmentAssignmentRunEntityBuilder version(final Long version) {
            this.version = version;
            return this;
        }

        public DepartmentAssignmentRunEntityBuilder departmentId(final DepartmentId departmentId) {
            this.departmentId = departmentId;
            return this;
        }

        public DepartmentAssignmentRunEntityBuilder dateField(final CourierAssignmentDateField dateField) {
            this.dateField = dateField;
            return this;
        }

        public DepartmentAssignmentRunEntityBuilder windowFrom(final Instant windowFrom) {
            this.windowFrom = windowFrom;
            return this;
        }

        public DepartmentAssignmentRunEntityBuilder windowTo(final Instant windowTo) {
            this.windowTo = windowTo;
            return this;
        }

        public DepartmentAssignmentRunEntityBuilder backlogFrom(final Instant backlogFrom) {
            this.backlogFrom = backlogFrom;
            return this;
        }

        public DepartmentAssignmentRunEntityBuilder batchSize(final int batchSize) {
            this.batchSize = batchSize;
            return this;
        }

        public DepartmentAssignmentRunEntityBuilder status(final DepartmentAssignmentRunStatus status) {
            this.status = status;
            return this;
        }

        public DepartmentAssignmentRunEntityBuilder cursorDate(final LocalDateTime cursorDate) {
            this.cursorDate = cursorDate;
            return this;
        }

        public DepartmentAssignmentRunEntityBuilder cursorId(final String cursorId) {
            this.cursorId = cursorId;
            return this;
        }

        public DepartmentAssignmentRunEntityBuilder maxEligibleAt(final Instant maxEligibleAt) {
            this.maxEligibleAt = maxEligibleAt;
            return this;
        }

        public DepartmentAssignmentRunEntityBuilder watermark(final Instant watermark) {
            this.watermark = watermark;
            return this;
        }

        public DepartmentAssignmentRunEntityBuilder retries(final int retries) {
            this.retries = retries;
            return this;
        }

        public DepartmentAssignmentRunEntityBuilder leaseOwner(final String leaseOwner) {
            this.leaseOwner = leaseOwner;
            return this;
        }

        public DepartmentAssignmentRunEntityBuilder leaseUntil(final Instant leaseUntil) {
            this.leaseUntil = leaseUntil;
            return this;
        }

        public DepartmentAssignmentRunEntityBuilder summary(final String summary) {
            this.summary = summary;
            return this;
        }

        public DepartmentAssignmentRunEntityBuilder error(final String error) {
            this.error = error;
            return this;
        }

        public DepartmentAssignmentRunEntityBuilder createdAt(final Instant createdAt) {
            this.createdAt = createdAt;
            return this;
        }

        public DepartmentAssignmentRunEntityBuilder updatedAt(final Instant updatedAt) {
            this.updatedAt = updatedAt;
            return this;
        }

        public DepartmentAssignmentRunEntity build() {
            return new DepartmentAssignmentRunEntity(runId, version, departmentId, dateField, windowFrom, windowTo, backlogFrom, batchSize, status, cursorDate, cursorId, maxEligibleAt, watermark, retries, leaseOwner, leaseUntil, summary, error, createdAt, updatedAt);
        }
    }
}
