package com.warehouse.auth.application.port.primary;

import com.warehouse.auth.application.port.primary.result.ImpersonationConsentView;
import com.warehouse.auth.domain.enumeration.ImpersonationConsentStatus;
import com.warehouse.auth.domain.exception.ImpersonationConsentNotFoundException;
import com.warehouse.auth.domain.exception.ImpersonationConsentRequiredException;
import com.warehouse.auth.domain.model.ImpersonationConsent;
import com.warehouse.auth.application.port.secondary.ImpersonationConsentRepository;
import com.warehouse.commonassets.identificator.TenantId;
import com.warehouse.commonassets.identificator.PlatformOwnerId;
import com.warehouse.commonassets.identificator.UserId;
import org.junit.jupiter.api.Test;

import java.time.Clock;
import java.time.Instant;
import java.time.ZoneOffset;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertThrows;

class ImpersonationConsentPortImplTest {

    private static final Instant NOW = Instant.parse("2026-10-17T10:00:00Z");

    private static final PlatformOwnerId OWNER = new PlatformOwnerId(1L);

    private static final TenantId TENANT = TenantId.of(20L);

    private static final UserId SUPERADMIN = new UserId(5L);

    private final InMemoryRepository repository = new InMemoryRepository();

    private final List<TenantId> notifications = new ArrayList<>();

    private final ImpersonationConsentPort port = new ImpersonationConsentPortImpl(repository, notifications::add,
            Clock.fixed(NOW, ZoneOffset.UTC));

    @Test
    void shouldNotifyTenantOnlyWhenConsentsChange() {
        final ImpersonationConsent consent = port.request(OWNER, "owner", TENANT, "Problem").consent();
        port.request(OWNER, "owner", TENANT, "Ponownie");
        port.findPending(TENANT);
        port.findActive(TENANT);
        port.approve(consent.getId(), TENANT, SUPERADMIN, "superadmin", 60);
        port.revoke(consent.getId(), TENANT, SUPERADMIN, "superadmin");

        assertThat(notifications).containsExactly(TENANT, TENANT, TENANT);
    }

    @Test
    void shouldReuseOpenRequestInsteadOfCreatingDuplicate() {
        final ImpersonationConsent first = port.request(OWNER, "owner", TENANT, "Problem").consent();

        final ImpersonationConsent second = port.request(OWNER, "owner", TENANT, "Inny powód").consent();

        assertThat(second.getId()).isEqualTo(first.getId());
        assertThat(port.findPending(TENANT)).hasSize(1);
    }

    @Test
    void shouldRequireApprovedConsentToImpersonate() {
        assertThat(assertThrows(ImpersonationConsentRequiredException.class,
                () -> port.requireGrant(OWNER, TENANT)).getReason()).isEqualTo("NONE");

        final ImpersonationConsent consent = port.request(OWNER, "owner", TENANT, null).consent();
        assertThat(assertThrows(ImpersonationConsentRequiredException.class,
                () -> port.requireGrant(OWNER, TENANT)).getReason()).isEqualTo("PENDING");

        port.approve(consent.getId(), TENANT, SUPERADMIN, "superadmin", 60);
        assertThat(port.requireGrant(OWNER, TENANT).getId()).isEqualTo(consent.getId());
        assertThat(port.isGranted(consent.getId(), OWNER, TENANT)).isTrue();
    }

    @Test
    void shouldReportRejectedConsent() {
        final ImpersonationConsent consent = port.request(OWNER, "owner", TENANT, null).consent();
        port.reject(consent.getId(), TENANT, SUPERADMIN, "superadmin");

        final ImpersonationConsentRequiredException exception = assertThrows(ImpersonationConsentRequiredException.class,
                () -> port.requireGrant(OWNER, TENANT));

        assertThat(exception.getReason()).isEqualTo("REJECTED");
    }

    @Test
    void shouldNotLetOtherTenantDecide() {
        final ImpersonationConsent consent = port.request(OWNER, "owner", TENANT, null).consent();

        assertThrows(ImpersonationConsentNotFoundException.class,
                () -> port.approve(consent.getId(), TenantId.of(21L), SUPERADMIN, "superadmin", 60));
    }

    @Test
    void shouldStopGrantingAfterRevocation() {
        final ImpersonationConsent consent = port.request(OWNER, "owner", TENANT, null).consent();
        port.approve(consent.getId(), TENANT, SUPERADMIN, "superadmin", 60);
        assertThat(port.findActive(TENANT)).hasSize(1);

        port.revoke(consent.getId(), TENANT, SUPERADMIN, "superadmin");

        assertThat(port.isGranted(consent.getId(), OWNER, TENANT)).isFalse();
        assertThat(port.findActive(TENANT)).isEmpty();
    }

    @Test
    void shouldReturnStatusResolvedAtOperationTime() {
        final ImpersonationConsentView requested = port.request(OWNER, "owner", TENANT, null);
        assertThat(requested.status()).isEqualTo(ImpersonationConsentStatus.PENDING);

        final Long consentId = requested.consent().getId();
        assertThat(port.approve(consentId, TENANT, SUPERADMIN, "superadmin", 60).status())
                .isEqualTo(ImpersonationConsentStatus.APPROVED);
        assertThat(port.findLatest(OWNER, TENANT)).map(ImpersonationConsentView::status)
                .contains(ImpersonationConsentStatus.APPROVED);
        assertThat(port.revoke(consentId, TENANT, SUPERADMIN, "superadmin").status())
                .isEqualTo(ImpersonationConsentStatus.REVOKED);
    }

    @Test
    void shouldNotGrantConsentOfAnotherOwner() {
        final ImpersonationConsent consent = port.request(OWNER, "owner", TENANT, null).consent();
        port.approve(consent.getId(), TENANT, SUPERADMIN, "superadmin", 60);

        assertThat(port.isGranted(consent.getId(), new PlatformOwnerId(2L), TENANT)).isFalse();
        assertThat(port.isGranted(null, OWNER, TENANT)).isFalse();
    }

    private static final class InMemoryRepository implements ImpersonationConsentRepository {

        private final Map<Long, ImpersonationConsent> consents = new HashMap<>();

        private long sequence;

        @Override
        public ImpersonationConsent save(final ImpersonationConsent consent) {
            final Long id = consent.getId() != null ? consent.getId() : ++sequence;
            final ImpersonationConsent stored = ImpersonationConsent.restore(id, consent.getTenantId(),
                    consent.getPlatformOwnerId(), consent.getPlatformOwnerUsername(), consent.getReason(),
                    consent.getStatus(), consent.getRequestedAt(), consent.getRequestExpiresAt(), consent.getDecidedBy(),
                    consent.getDecidedByUsername(), consent.getDecidedAt(), consent.getAccessExpiresAt());
            consents.put(id, stored);
            return stored;
        }

        @Override
        public Optional<ImpersonationConsent> findById(final Long consentId) {
            return Optional.ofNullable(consents.get(consentId));
        }

        @Override
        public Optional<ImpersonationConsent> findLatest(final PlatformOwnerId platformOwnerId, final TenantId tenantId) {
            return consents.values().stream()
                    .filter(consent -> consent.belongsTo(platformOwnerId, tenantId))
                    .max(Comparator.comparing(ImpersonationConsent::getId));
        }

        @Override
        public List<ImpersonationConsent> findRecent(final TenantId tenantId) {
            return new ArrayList<>(consents.values().stream()
                    .filter(consent -> consent.getTenantId().equals(tenantId))
                    .toList());
        }
    }
}
