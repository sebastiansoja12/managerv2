package com.warehouse.returning.infrastructure.adapter.secondary.entity;

import com.warehouse.commonassets.model.BelongsToOperator;
import com.warehouse.returning.domain.vo.ReturnPackageId;

import jakarta.persistence.AttributeOverride;
import jakarta.persistence.Column;
import jakarta.persistence.EmbeddedId;
import jakarta.persistence.Entity;
import jakarta.persistence.Table;

@Entity(name = "returning.ReturnProcessingStateEntity")
@Table(name = "return_processing_state")
public class ReturnProcessingStateEntity extends BelongsToOperator {

    @EmbeddedId
    @AttributeOverride(name = "value", column = @Column(name = "return_package_id"))
    private ReturnPackageId returnPackageId;

    @Column(name = "cancelled", nullable = false)
    private boolean cancelled;

    protected ReturnProcessingStateEntity() {
    }

    public ReturnProcessingStateEntity(final ReturnPackageId returnPackageId) {
        this.returnPackageId = returnPackageId;
    }

    public boolean isCancelled() {
        return cancelled;
    }

    public void cancel() {
        this.cancelled = true;
    }
}
