package com.warehouse.billing.payment.infrastructure.adapter.secondary;

import com.warehouse.billing.api.BillingCustomerApiService;
import com.warehouse.billing.api.dto.BillingCustomerDto;
import com.warehouse.billing.api.dto.BillingCustomerStatusDto;
import com.warehouse.billing.payment.application.port.secondary.PaymentActorServicePort;
import com.warehouse.billing.payment.domain.vo.PaymentActor;
import com.warehouse.commonassets.identificator.BillingCustomerId;
import com.warehouse.commonassets.repository.TenantContextProvider;
import com.warehouse.commonassets.repository.TenantDetails;

import java.util.Optional;

public class PaymentActorServiceAdapter implements PaymentActorServicePort {

    private final TenantContextProvider tenantContextProvider;

    private final BillingCustomerApiService billingCustomerApiService;

    public PaymentActorServiceAdapter(final TenantContextProvider tenantContextProvider,
                                      final BillingCustomerApiService billingCustomerApiService) {
        this.tenantContextProvider = tenantContextProvider;
        this.billingCustomerApiService = billingCustomerApiService;
    }

    @Override
    public PaymentActor currentActor() {
        final TenantDetails details = this.tenantContextProvider.currentContext()
                .orElseThrow(() -> new IllegalStateException("User context is required"));
        return new PaymentActor(details.userId(), details.departmentId());
    }

    @Override
    public Optional<BillingCustomerId> findCurrentActiveBillingCustomer() {
        return this.billingCustomerApiService.findByUser(this.tenantContextProvider.currentUserId())
                .filter(billingCustomer -> BillingCustomerStatusDto.ACTIVE.equals(billingCustomer.status()))
                .map(BillingCustomerDto::billingCustomerId);
    }
}
