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
    @AttributeOverride(name = "value", column = @Column(name = "tenant_id"))
    private TenantId tenantId;

    @Override
    public TenantId tenantId() {
        return tenantId;
    }

    @Override
    public void assignTenant(final TenantId tenantId) {
        this.tenantId = tenantId;
    }
}
