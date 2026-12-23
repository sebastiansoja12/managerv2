package com.warehouse.organisationstructure.tenant.infrastructure.adapter.secondary;

import com.warehouse.commonassets.enumeration.Feature;
import com.warehouse.organisationstructure.tenantconfiguration.infrastructure.adapter.secondary.cache.NoOpTenantConfigurationCache;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.persistence.autoconfigure.EntityScan;
import org.springframework.boot.jdbc.test.autoconfigure.AutoConfigureTestDatabase;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.boot.jpa.test.autoconfigure.TestEntityManager;
import org.springframework.data.jpa.repository.config.EnableJpaRepositories;
import org.springframework.test.context.ContextConfiguration;
import org.springframework.test.context.junit.jupiter.SpringExtension;

import com.warehouse.commonassets.identificator.TenantId;
import com.warehouse.organisationstructure.TenantTestFixtures;
import com.warehouse.organisationstructure.tenant.domain.model.Tenant;
import com.warehouse.organisationstructure.tenant.application.port.secondary.TenantRepository;
import com.warehouse.organisationstructure.tenant.infrastructure.adapter.secondary.entity.TenantEntity;
import com.warehouse.organisationstructure.tenantconfiguration.domain.vo.TenantConfiguration;
import com.warehouse.organisationstructure.tenantconfiguration.application.port.secondary.TenantConfigurationRepository;
import com.warehouse.organisationstructure.tenantconfiguration.infrastructure.adapter.secondary.TenantConfigurationReadRepository;
import com.warehouse.organisationstructure.tenantconfiguration.infrastructure.adapter.secondary.TenantConfigurationRepositoryImpl;
import com.warehouse.organisationstructure.tenantconfiguration.infrastructure.adapter.secondary.entity.TenantConfigurationEntity;

@ExtendWith(SpringExtension.class)
@DataJpaTest(properties = "spring.jpa.hibernate.ddl-auto=create-drop")
@AutoConfigureTestDatabase(replace = AutoConfigureTestDatabase.Replace.ANY)
@ContextConfiguration(classes = TenantRepositoryImplTest.JpaTestConfiguration.class)
class TenantRepositoryImplTest {

    @Autowired
    private TenantReadRepository tenantReadRepository;

    @Autowired
    private TenantConfigurationReadRepository tenantConfigurationReadRepository;

    @Autowired
    private TestEntityManager entityManager;

    @Test
    void shouldSaveAndReadTenantUsingRealJpaRepository() {
        final TenantRepository repository = new TenantRepositoryImpl(tenantReadRepository);
        final Tenant tenant = TenantTestFixtures.tenant();

        repository.save(tenant);
        flushAndClear();

        final Tenant saved = repository.findById(tenant.getTenantId()).orElseThrow();
        assertEquals(tenant.getTenantId(), saved.getTenantId());
        assertEquals(tenant.getTaxId(), saved.getTaxId());
        assertEquals(tenant.getCompanyName(), saved.getCompanyName());
        assertTrue(repository.existsById(tenant.getTenantId()));
        assertEquals(tenant.getTenantId().value(), repository.findMaxTenantIdValue().orElseThrow());
    }

    @Test
    void shouldReturnEmptyWhenTenantDoesNotExist() {
        final TenantRepository repository = new TenantRepositoryImpl(tenantReadRepository);

        assertFalse(repository.findById(TenantId.of(99999L)).isPresent());
        assertFalse(repository.existsById(TenantId.of(99999L)));
    }

    @Test
    void shouldSaveAndReadTenantConfigurationUsingRealJpaRepository() {
        final TenantConfigurationRepository repository =
                new TenantConfigurationRepositoryImpl(tenantConfigurationReadRepository,
                        new NoOpTenantConfigurationCache());

        repository.save(TenantTestFixtures.TENANT_ID, TenantTestFixtures.configuration());
        flushAndClear();

        final TenantConfiguration saved = repository.findByTenantId(TenantTestFixtures.TENANT_ID)
                .orElseThrow();
        assertTrue(saved.isEnabled(Feature.INTERNATIONAL_SHIPPING));
        assertEquals(31.5, saved.getShipmentLimits().getMaxWeight());
        assertEquals(7, saved.getDeliveryTimeConfiguration().getInternationalDeliveryDays());
    }

    private void flushAndClear() {
        entityManager.flush();
        entityManager.clear();
    }

    @EnableJpaRepositories(basePackageClasses = {
            TenantReadRepository.class,
            TenantConfigurationReadRepository.class
    })
    @EntityScan(basePackageClasses = {
            TenantEntity.class,
            TenantConfigurationEntity.class
    })
    static class JpaTestConfiguration {
    }
}
