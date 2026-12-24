package com.warehouse.commonassets.repository.baseentity;

import com.warehouse.commonassets.model.BelongsToTenant;

import jakarta.persistence.MappedSuperclass;

@MappedSuperclass
public abstract class BaseEntity<T> extends BelongsToTenant {
    public abstract T getId();
}
