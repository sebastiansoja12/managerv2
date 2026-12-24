package com.warehouse.platformadministration.domain.model;

import com.warehouse.commonassets.identificator.TenantId;
import com.warehouse.platformadministration.domain.exception.TenantDataErasureNotAllowedException;
import com.warehouse.platformadministration.domain.vo.TenantProfile;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThatCode;
import static org.junit.jupiter.api.Assertions.assertThrows;

class TenantDataErasureTest {

    @Test
    void shouldAllowErasureOfBlockedTenantWithExactCompanyName() {
        assertThatCode(() -> TenantDataErasure.verify(profile("INACTIVE"), "  Acme Sp. z o.o. "))
                .doesNotThrowAnyException();
    }

    @Test
    void shouldRequireBlockedTenant() {
        assertThrows(TenantDataErasureNotAllowedException.class,
                () -> TenantDataErasure.verify(profile("SUSPENDED"), "Acme Sp. z o.o."));
    }

    @Test
    void shouldRequireCaseSensitiveConfirmation() {
        assertThrows(TenantDataErasureNotAllowedException.class,
                () -> TenantDataErasure.verify(profile("INACTIVE"), "acme sp. z o.o."));
        assertThrows(TenantDataErasureNotAllowedException.class,
                () -> TenantDataErasure.verify(profile("INACTIVE"), null));
    }

    private TenantProfile profile(final String status) {
        return new TenantProfile(TenantId.of(20L), "Acme Sp. z o.o.", "1", null, null, null, null, null, status, null);
    }
}
