package com.warehouse.auth.infrastructure.adapter.secondary;

import com.warehouse.auth.infrastructure.adapter.secondary.cache.TenantAccessCache;
import com.warehouse.auth.infrastructure.adapter.secondary.cache.TenantAccessCache.CachedSessionRevocation;
import com.warehouse.auth.infrastructure.adapter.secondary.entity.TenantSessionRevocationEntity;
import com.warehouse.commonassets.identificator.TenantId;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.Instant;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class TenantSessionRepositoryImplTest {

    private static final TenantId TENANT_ID = TenantId.of(7L);
    private static final Instant REVOKED_AT = Instant.parse("2026-11-02T08:00:00Z");

    @Mock
    private RefreshTokenReadRepository refreshTokenReadRepository;

    @Mock
    private TenantSessionRevocationReadRepository revocationReadRepository;

    @Mock
    private TenantAccessCache tenantAccessCache;

    private TenantSessionRepositoryImpl repository;

    @BeforeEach
    void setUp() {
        repository = new TenantSessionRepositoryImpl(refreshTokenReadRepository, revocationReadRepository,
                tenantAccessCache);
    }

    @Test
    void shouldReturnCachedRevocationWithoutQueryingDatabase() {
        when(tenantAccessCache.findSessionRevocation(TENANT_ID))
                .thenReturn(Optional.of(new CachedSessionRevocation(REVOKED_AT)));

        assertThat(repository.findSessionsRevokedAt(TENANT_ID)).contains(REVOKED_AT);
        verifyNoInteractions(revocationReadRepository);
    }

    @Test
    void shouldLoadRevocationFromDatabaseAndCacheItOnMiss() {
        when(tenantAccessCache.findSessionRevocation(TENANT_ID)).thenReturn(Optional.empty());
        when(revocationReadRepository.findById(7L)).thenReturn(Optional.empty());

        assertThat(repository.findSessionsRevokedAt(TENANT_ID)).isEmpty();
        verify(tenantAccessCache).putSessionRevocation(TENANT_ID, new CachedSessionRevocation(null));
    }

    @Test
    void shouldWriteRevocationThroughToCache() {
        repository.markSessionsRevoked(TENANT_ID, REVOKED_AT);

        verify(revocationReadRepository).save(any(TenantSessionRevocationEntity.class));
        verify(tenantAccessCache).putSessionRevocation(TENANT_ID, new CachedSessionRevocation(REVOKED_AT));
    }
}
