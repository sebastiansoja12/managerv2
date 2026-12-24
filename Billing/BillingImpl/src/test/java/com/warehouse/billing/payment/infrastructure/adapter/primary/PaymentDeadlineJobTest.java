package com.warehouse.billing.payment.infrastructure.adapter.primary;

import com.warehouse.billing.payment.application.port.primary.PaymentPort;
import com.warehouse.commonassets.context.TenantContext;
import com.warehouse.commonassets.identificator.TenantId;
import com.warehouse.commonassets.scheduling.ScheduledJobLock;
import com.warehouse.organisationstructure.api.TenantApiService;
import com.warehouse.organisationstructure.api.dto.TenantIdDto;
import org.junit.jupiter.api.Test;

import java.time.Clock;
import java.time.Instant;
import java.time.ZoneOffset;
import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.doAnswer;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

class PaymentDeadlineJobTest {

    private static final Instant NOW = Instant.parse("2026-11-27T08:15:00Z");

    @Test
    void shouldExpireOverduePaymentsOfEveryActiveTenant() {
        final PaymentPort paymentPort = mock(PaymentPort.class);
        final TenantApiService tenantApiService = mock(TenantApiService.class);
        final TenantContext tenantContext = mock(TenantContext.class);
        final List<TenantId> tenants = new ArrayList<>();
        when(tenantApiService.findActiveTenants()).thenReturn(activeTenants());
        doAnswer(invocation -> {
            tenants.add(invocation.getArgument(0, TenantId.class));
            invocation.getArgument(1, Runnable.class).run();
            return null;
        }).when(tenantContext).runAs(any(TenantId.class), any(Runnable.class));
        doThrow(new IllegalStateException("Database is unavailable")).doNothing()
                .when(paymentPort).expireOverdue(NOW);
        final PaymentDeadlineJob job = new PaymentDeadlineJob(paymentPort, tenantApiService, tenantContext,
                Clock.fixed(NOW, ZoneOffset.UTC), lockGranted());

        job.expireOverduePayments();

        assertThat(tenants).containsExactly(TenantId.of(1L), TenantId.of(2L));
        verify(paymentPort, times(2)).expireOverdue(NOW);
    }

    @Test
    void shouldSkipWhenAnotherInstanceHoldsTheLock() {
        final PaymentPort paymentPort = mock(PaymentPort.class);
        final TenantApiService tenantApiService = mock(TenantApiService.class);
        final ScheduledJobLock lock = mock(ScheduledJobLock.class);
        when(lock.executeExclusively(eq("billing-payment-deadline"), any(), any(), any())).thenReturn(false);
        final PaymentDeadlineJob job = new PaymentDeadlineJob(paymentPort, tenantApiService,
                mock(TenantContext.class), Clock.fixed(NOW, ZoneOffset.UTC), lock);

        job.expireOverduePayments();

        verifyNoInteractions(paymentPort, tenantApiService);
    }

    private ScheduledJobLock lockGranted() {
        final ScheduledJobLock lock = mock(ScheduledJobLock.class);
        when(lock.executeExclusively(any(), any(), any(), any())).thenAnswer(invocation -> {
            invocation.getArgument(3, Runnable.class).run();
            return true;
        });
        return lock;
    }

    private Set<TenantIdDto> activeTenants() {
        final Set<TenantIdDto> tenants = new LinkedHashSet<>();
        tenants.add(new TenantIdDto(1L));
        tenants.add(new TenantIdDto(2L));
        return tenants;
    }
}
