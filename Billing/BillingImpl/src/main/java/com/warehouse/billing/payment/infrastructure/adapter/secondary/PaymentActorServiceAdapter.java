package com.warehouse.billing.payment.infrastructure.adapter.secondary;

import com.warehouse.billing.api.BillingCustomerApiService;
import com.warehouse.billing.api.dto.BillingCustomerDto;
import com.warehouse.billing.api.dto.BillingCustomerStatusDto;
import com.warehouse.billing.payment.application.port.secondary.PaymentActorServicePort;
import com.warehouse.billing.payment.domain.vo.PaymentActor;
import com.warehouse.commonassets.identificator.BillingCustomerId;
import com.warehouse.commonassets.repository.OperatorContextProvider;
import com.warehouse.commonassets.repository.OperatorDetails;

import java.util.Optional;

public class PaymentActorServiceAdapter implements PaymentActorServicePort {

    private final OperatorContextProvider operatorContextProvider;

    private final BillingCustomerApiService billingCustomerApiService;

    public PaymentActorServiceAdapter(final OperatorContextProvider operatorContextProvider,
                                      final BillingCustomerApiService billingCustomerApiService) {
        this.operatorContextProvider = operatorContextProvider;
        this.billingCustomerApiService = billingCustomerApiService;
    }

    @Override
    public PaymentActor currentActor() {
        final OperatorDetails details = this.operatorContextProvider.currentContext()
                .orElseThrow(() -> new IllegalStateException("User context is required"));
        return new PaymentActor(details.userId(), details.departmentId());
    }

    @Override
    public Optional<BillingCustomerId> findCurrentActiveBillingCustomer() {
        return this.billingCustomerApiService.findByUser(this.operatorContextProvider.currentUserId())
                .filter(billingCustomer -> BillingCustomerStatusDto.ACTIVE.equals(billingCustomer.status()))
                .map(BillingCustomerDto::billingCustomerId);
    }
}
