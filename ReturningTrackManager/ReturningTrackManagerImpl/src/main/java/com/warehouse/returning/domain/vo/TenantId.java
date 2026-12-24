package com.warehouse.returning.domain.vo;

public record TenantId(Long value) {

    public static TenantId of(final Long value) {
        return new TenantId(value);
    }
}
