package com.warehouse.organisationstructure.tenantconfiguration.infrastructure.adapter.secondary;

import com.warehouse.commonassets.identificator.TenantId;
import com.warehouse.organisationstructure.tenantconfiguration.domain.vo.TenantConfiguration;
import com.warehouse.organisationstructure.tenantconfiguration.application.port.secondary.TenantConfigurationRepository;
import com.warehouse.organisationstructure.tenantconfiguration.infrastructure.adapter.secondary.cache.TenantConfigurationCache;
import com.warehouse.organisationstructure.tenantconfiguration.infrastructure.adapter.secondary.mapper.TenantConfigurationMapper;

import java.util.Optional;

public class TenantConfigurationRepositoryImpl implements TenantConfigurationRepository {

    private final TenantConfigurationReadRepository repository;

    private final TenantConfigurationCache cache;

    public TenantConfigurationRepositoryImpl(final TenantConfigurationReadRepository repository,
                                               final TenantConfigurationCache cache) {
        this.repository = repository;
        this.cache = cache;
    }

    @Override
    public Optional<TenantConfiguration> findByTenantId(final TenantId tenantId) {
        return cache.find(tenantId)
                .or(() -> {
                    final Optional<TenantConfiguration> configuration = repository.findById(tenantId)
                            .map(TenantConfigurationMapper::toModel);
                    configuration.ifPresent(found -> cache.put(tenantId, found));
                    return configuration;
                });
    }

    @Override
    public TenantConfiguration save(final TenantId tenantId, final TenantConfiguration configuration) {
        final TenantConfiguration source = withStoredSections(tenantId, configuration);
        final TenantConfiguration saved = repository.save(TenantConfigurationMapper.toEntity(tenantId, source))
                .toModel();
        cache.evict(tenantId);
        return saved;
    }

    private TenantConfiguration withStoredSections(final TenantId tenantId,
                                                     final TenantConfiguration configuration) {
        if (configuration == null) {
            return null;
        }
        final boolean missingSection = configuration.getDepartmentConfiguration() == null
                || configuration.getFleetConfiguration() == null
                || configuration.getCommunicationConfiguration() == null
                || configuration.getRegionalConfiguration() == null
                || configuration.getSortingConfiguration() == null
                || configuration.getPickupPointConfiguration() == null;
        if (!missingSection) {
            return configuration;
        }
        final Optional<TenantConfiguration> stored = findByTenantId(tenantId);
        TenantConfiguration source = configuration;
        if (source.getDepartmentConfiguration() == null) {
            source = source.withDepartmentConfiguration(stored
                    .map(TenantConfiguration::getDepartmentConfiguration)
                    .orElse(null));
        }
        if (source.getFleetConfiguration() == null) {
            source = source.withFleetConfiguration(stored
                    .map(TenantConfiguration::getFleetConfiguration)
                    .orElse(null));
        }
        if (source.getCommunicationConfiguration() == null) {
            source = source.withCommunicationConfiguration(stored
                    .map(TenantConfiguration::getCommunicationConfiguration)
                    .orElse(null));
        }
        if (source.getRegionalConfiguration() == null) {
            source = source.withRegionalConfiguration(stored
                    .map(TenantConfiguration::getRegionalConfiguration)
                    .orElse(null));
        }
        if (source.getSortingConfiguration() == null) {
            source = source.withSortingConfiguration(stored
                    .map(TenantConfiguration::getSortingConfiguration)
                    .orElse(null));
        }
        if (source.getPickupPointConfiguration() == null) {
            source = source.withPickupPointConfiguration(stored
                    .map(TenantConfiguration::getPickupPointConfiguration)
                    .orElse(null));
        }
        return source;
    }
}
