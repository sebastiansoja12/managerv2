package com.warehouse.platformadministration.application.service;

import com.warehouse.platformadministration.application.port.secondary.TenantJobServicePort;
import com.warehouse.platformadministration.domain.enumeration.TenantJobType;

import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

public class TenantJobRegistry {

    private final Map<TenantJobType, TenantJobServicePort> jobs = new EnumMap<>(TenantJobType.class);

    public TenantJobRegistry(final List<TenantJobServicePort> jobServices) {
        jobServices.forEach(job -> this.jobs.put(job.jobType(), job));
    }

    public List<TenantJobType> jobTypes() {
        return List.copyOf(this.jobs.keySet());
    }

    public Optional<TenantJobServicePort> find(final TenantJobType jobType) {
        return Optional.ofNullable(this.jobs.get(jobType));
    }
}
