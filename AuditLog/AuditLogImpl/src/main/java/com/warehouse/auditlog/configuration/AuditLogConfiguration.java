package com.warehouse.auditlog.configuration;

import com.warehouse.auditlog.application.port.primary.AuditLogPort;
import com.warehouse.auditlog.application.port.primary.AuditLogPortImpl;
import com.warehouse.auditlog.application.port.secondary.AuditLogActorServicePort;
import com.warehouse.auditlog.application.port.secondary.AuditLogEntryRepository;
import com.warehouse.auditlog.infrastructure.adapter.primary.mapper.AuditLogEventMapper;
import com.warehouse.auditlog.infrastructure.adapter.primary.mapper.AuditLogWebMapper;
import com.warehouse.auditlog.infrastructure.adapter.secondary.AuditLogActorServiceAdapter;
import com.warehouse.auditlog.infrastructure.adapter.secondary.AuditLogEntryRepositoryImpl;
import com.warehouse.auditlog.infrastructure.adapter.secondary.entity.AuditLogEntryEntity;
import com.warehouse.auditlog.infrastructure.adapter.secondary.mapper.AuditLogEntryPersistenceMapper;
import com.warehouse.auth.UserApiService;
import com.warehouse.commonassets.repository.BaseRepository;
import com.warehouse.commonassets.repository.TenantContextProvider;
import com.warehouse.commonassets.repository.TenantFilteredRepository;
import jakarta.persistence.EntityManager;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class AuditLogConfiguration {

    @Bean("auditLogEntryBaseRepository")
    public TenantFilteredRepository<AuditLogEntryEntity> auditLogEntryBaseRepository(
            final EntityManager entityManager,
            final TenantContextProvider operatorContextProvider) {
        return new BaseRepository<>(entityManager, operatorContextProvider);
    }

    @Bean
    public AuditLogEntryRepository auditLogEntryRepository(
            @Qualifier("auditLogEntryBaseRepository")
            final TenantFilteredRepository<AuditLogEntryEntity> repository) {
        return new AuditLogEntryRepositoryImpl(repository, new AuditLogEntryPersistenceMapper());
    }

    @Bean
    public AuditLogActorServicePort auditLogActorServicePort(final TenantContextProvider operatorContextProvider,
                                                             final UserApiService userApiService) {
        return new AuditLogActorServiceAdapter(operatorContextProvider, userApiService);
    }

    @Bean
    public AuditLogPort auditLogPort(final AuditLogEntryRepository auditLogEntryRepository,
                                     final AuditLogActorServicePort auditLogActorServicePort) {
        return new AuditLogPortImpl(auditLogEntryRepository, auditLogActorServicePort);
    }

    @Bean
    public AuditLogWebMapper auditLogWebMapper() {
        return new AuditLogWebMapper();
    }

    @Bean
    public AuditLogEventMapper auditLogEventMapper() {
        return new AuditLogEventMapper();
    }
}
