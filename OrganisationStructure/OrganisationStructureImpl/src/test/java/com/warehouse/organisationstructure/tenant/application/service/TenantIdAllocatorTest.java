package com.warehouse.organisationstructure.tenant.application.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.when;

import java.util.Optional;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import com.warehouse.commonassets.identificator.TenantId;
import com.warehouse.organisationstructure.tenant.application.port.secondary.TenantRepository;

@ExtendWith(MockitoExtension.class)
class TenantIdAllocatorTest {

    @Mock
    private TenantRepository tenantRepository;

    @Test
    void shouldStartFromMinimumWhenNoTenantExists() {
        when(tenantRepository.findMaxTenantIdValue()).thenReturn(Optional.empty());

        assertEquals(TenantId.of(10000L), new TenantIdAllocator(tenantRepository).next());
    }

    @Test
    void shouldTakeNextValueAfterMaximum() {
        when(tenantRepository.findMaxTenantIdValue()).thenReturn(Optional.of(10004L));

        assertEquals(TenantId.of(10005L), new TenantIdAllocator(tenantRepository).next());
    }

    @Test
    void shouldFailWhenFiveDigitRangeIsExhausted() {
        when(tenantRepository.findMaxTenantIdValue()).thenReturn(Optional.of(99999L));

        final IllegalStateException exception = assertThrows(IllegalStateException.class,
                () -> new TenantIdAllocator(tenantRepository).next());

        assertEquals("No available 5 digit tenant id", exception.getMessage());
    }
}
