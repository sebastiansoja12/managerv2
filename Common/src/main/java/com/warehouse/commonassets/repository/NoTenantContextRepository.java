package com.warehouse.commonassets.repository;

public interface NoTenantContextRepository<T> {

    Criteria<T> createCriteria(final Class<T> clazz);
}
