package com.warehouse.geocoding.infrastructure.adapter.primary;

import com.warehouse.auth.AccessAudience;
import com.warehouse.auth.AccessUserControl;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

class GeocodingControllerAccessTest {

    @Test
    void shouldLetPlatformOwnerReadProviderCatalog() throws NoSuchMethodException {
        final AccessUserControl access = GeocodingController.class.getMethod("getProviders")
                .getAnnotation(AccessUserControl.class);

        assertThat(access.audience()).isEqualTo(AccessAudience.ANY_ACCOUNT);
    }

    @Test
    void shouldKeepOperatorConfigurationsForOrganizationUsers() throws NoSuchMethodException {
        final AccessUserControl access = GeocodingController.class.getMethod("getAll")
                .getAnnotation(AccessUserControl.class);

        assertThat(access.audience()).isEqualTo(AccessAudience.ORGANIZATION_USER);
    }
}
