package com.warehouse.billing.invoice.infrastructure.adapter.secondary;

import com.warehouse.billing.invoice.application.port.secondary.InvoiceNumberSequenceRepository;
import com.warehouse.billing.invoice.application.port.secondary.InvoiceRepository;
import com.warehouse.billing.invoice.infrastructure.adapter.secondary.entity.InvoiceEntity;
import com.warehouse.billing.invoice.infrastructure.adapter.secondary.entity.InvoiceNumberSequenceEntity;
import com.warehouse.billing.invoice.infrastructure.adapter.secondary.mapper.InvoicePersistenceMapper;
import com.warehouse.commonassets.identificator.DepartmentId;
import com.warehouse.commonassets.identificator.TenantId;
import com.warehouse.commonassets.identificator.UserId;
import com.warehouse.commonassets.repository.BaseRepository;
import com.warehouse.commonassets.repository.TenantContextProvider;
import com.warehouse.commonassets.repository.TenantDetails;
import jakarta.persistence.EntityManager;
import org.springframework.boot.autoconfigure.AutoConfigurationPackage;
import org.springframework.boot.persistence.autoconfigure.EntityScan;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.util.Optional;
import java.util.concurrent.atomic.AtomicReference;

@Configuration
@AutoConfigurationPackage(basePackageClasses = InvoiceRepositoryImpl.class)
@EntityScan(basePackageClasses = InvoiceEntity.class)
public class InvoicePersistenceTestConfiguration {

    public static final TenantId TENANT_ID = TenantId.of(10L);

    public static final AtomicReference<TenantId> CURRENT_TENANT = new AtomicReference<>(TENANT_ID);

    @Bean
    public TenantContextProvider tenantContextProvider() {
        return () -> Optional.of(new TenantDetails(CURRENT_TENANT.get(), new UserId(7L), new DepartmentId(100L)));
    }

    @Bean
    public InvoiceRepository invoiceRepository(final EntityManager entityManager,
                                               final TenantContextProvider tenantContextProvider) {
        return new InvoiceRepositoryImpl(new BaseRepository<InvoiceEntity>(entityManager, tenantContextProvider),
                new InvoicePersistenceMapper());
    }

    @Bean
    public InvoiceNumberSequenceRepository invoiceNumberSequenceRepository(
            final InvoiceNumberSequenceJpaRepository invoiceNumberSequenceJpaRepository,
            final EntityManager entityManager,
            final TenantContextProvider tenantContextProvider) {
        return new InvoiceNumberSequenceRepositoryImpl(invoiceNumberSequenceJpaRepository,
                new BaseRepository<InvoiceNumberSequenceEntity>(entityManager, tenantContextProvider),
                tenantContextProvider);
    }
}
