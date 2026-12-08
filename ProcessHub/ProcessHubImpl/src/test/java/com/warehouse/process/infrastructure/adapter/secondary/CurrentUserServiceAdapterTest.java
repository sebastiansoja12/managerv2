package com.warehouse.process.infrastructure.adapter.secondary;

import static com.warehouse.process.ProcessHubTestFixtures.USER_ID;
import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import org.junit.jupiter.api.Test;

import com.warehouse.auth.CurrentUserApiService;

class CurrentUserServiceAdapterTest {

    private final CurrentUserApiService currentUserApiService = mock(CurrentUserApiService.class);

    private final CurrentUserServiceAdapter adapter = new CurrentUserServiceAdapter(currentUserApiService);

    @Test
    void shouldReturnSupplierIdWithoutLoadingWholeUser() {
        when(currentUserApiService.getCurrentUserRole()).thenReturn("SUPPLIER");
        when(currentUserApiService.getCurrentUserId()).thenReturn(USER_ID);

        assertThat(adapter.findCurrentSupplierId()).contains(USER_ID);
        verify(currentUserApiService, never()).getCurrentUser();
    }

    @Test
    void shouldReturnNoSupplierIdForOtherRoles() {
        when(currentUserApiService.getCurrentUserRole()).thenReturn("ADMIN");

        assertThat(adapter.findCurrentSupplierId()).isEmpty();
        verify(currentUserApiService, never()).getCurrentUserId();
    }
}
