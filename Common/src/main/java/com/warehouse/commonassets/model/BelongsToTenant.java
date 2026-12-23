package com.warehouse.commonassets.model;

import org.hibernate.envers.Audited;

import com.warehouse.commonassets.identificator.TenantId;

import jakarta.persistence.AttributeOverride;
import jakarta.persistence.Column;
import jakarta.persistence.Embedded;
import jakarta.persistence.MappedSuperclass;

@MappedSuperclass
@Audited
public abstract class BelongsToTenant implements TenantContext {

    @Embedded
    @AttributeOverride(name = "value", column = @Column(name = "operator_id"))
    private TenantId operatorId;

    @Override
    public TenantId operatorId() {
        return operatorId;
    }

    @Override
    public void assignOperator(final TenantId operatorId) {
        this.operatorId = operatorId;
    }
}
