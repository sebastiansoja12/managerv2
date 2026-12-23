package com.warehouse.organisationstructure.tenantconfiguration.infrastructure.adapter.secondary;

import com.warehouse.organisationstructure.TenantTestFixtures;
import com.warehouse.organisationstructure.tenantconfiguration.domain.vo.CommunicationConfiguration;
import com.warehouse.organisationstructure.tenantconfiguration.domain.vo.FleetConfiguration;
import com.warehouse.organisationstructure.tenantconfiguration.domain.vo.TenantConfiguration;
import com.warehouse.organisationstructure.tenantconfiguration.domain.vo.RegionalConfiguration;
import com.warehouse.organisationstructure.tenantconfiguration.infrastructure.adapter.secondary.cache.TenantConfigurationCache;
import com.warehouse.organisationstructure.tenantconfiguration.infrastructure.adapter.secondary.entity.TenantConfigurationEntity;
import com.warehouse.organisationstructure.tenantconfiguration.infrastructure.adapter.secondary.mapper.TenantConfigurationMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class TenantConfigurationRepositoryImplTest {

    @Mock
    private TenantConfigurationReadRepository readRepository;

    @Mock
    private TenantConfigurationCache cache;

    private TenantConfigurationRepositoryImpl repository;

    @BeforeEach
    void setUp() {
        repository = new TenantConfigurationRepositoryImpl(readRepository, cache);
    }

    @Test
    void shouldReturnCachedConfigurationWithoutQueryingDatabase() {
        final TenantConfiguration configuration = TenantTestFixtures.configuration();
        when(cache.find(TenantTestFixtures.TENANT_ID)).thenReturn(Optional.of(configuration));

        assertThat(repository.findByTenantId(TenantTestFixtures.TENANT_ID)).containsSame(configuration);
        verifyNoInteractions(readRepository);
    }

    @Test
    void shouldLoadConfigurationFromDatabaseAndCacheItOnMiss() {
        when(cache.find(TenantTestFixtures.TENANT_ID)).thenReturn(Optional.empty());
        when(readRepository.findById(TenantTestFixtures.TENANT_ID)).thenReturn(Optional.of(
                TenantConfigurationMapper.toEntity(TenantTestFixtures.TENANT_ID,
                        TenantTestFixtures.configuration())));

        final Optional<TenantConfiguration> configuration =
                repository.findByTenantId(TenantTestFixtures.TENANT_ID);

        assertThat(configuration).isPresent();
        verify(cache).put(TenantTestFixtures.TENANT_ID, configuration.get());
    }

    @Test
    void shouldNotCacheMissingConfiguration() {
        when(cache.find(TenantTestFixtures.TENANT_ID)).thenReturn(Optional.empty());
        when(readRepository.findById(TenantTestFixtures.TENANT_ID)).thenReturn(Optional.empty());

        assertThat(repository.findByTenantId(TenantTestFixtures.TENANT_ID)).isEmpty();
        verify(cache, never()).put(any(), any());
    }

    @Test
    void shouldEvictCacheAfterSave() {
        final TenantConfigurationEntity entity = TenantConfigurationMapper.toEntity(
                TenantTestFixtures.TENANT_ID, TenantTestFixtures.configuration());
        when(readRepository.save(any(TenantConfigurationEntity.class))).thenReturn(entity);

        repository.save(TenantTestFixtures.TENANT_ID, TenantTestFixtures.configuration());

        verify(cache).evict(TenantTestFixtures.TENANT_ID);
    }

    @Test
    void shouldKeepStoredSectionsMissingFromSavedConfiguration() {
        final FleetConfiguration storedFleet = new FleetConfiguration(14, 21, 8, 30, false, 15, 33);
        final RegionalConfiguration storedRegional = RegionalConfiguration.defaultConfiguration();
        final CommunicationConfiguration storedCommunication = CommunicationConfiguration.defaultConfiguration();
        when(cache.find(TenantTestFixtures.TENANT_ID)).thenReturn(Optional.of(TenantTestFixtures.configuration()
                .withFleetConfiguration(storedFleet)
                .withCommunicationConfiguration(storedCommunication)
                .withRegionalConfiguration(storedRegional)));
        when(readRepository.save(any(TenantConfigurationEntity.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        final TenantConfiguration saved = repository.save(TenantTestFixtures.TENANT_ID,
                TenantTestFixtures.configuration());

        assertThat(saved.getFleetConfiguration().getDefaultVehiclePalletCapacity()).isEqualTo(33);
        assertThat(saved.getFleetConfiguration().isRequirePreTripChecklist()).isFalse();
        assertThat(saved.getRegionalConfiguration().getTimeZone()).isEqualTo(storedRegional.getTimeZone());
    }
}
