package com.warehouse.billing.payment.application.port.secondary;

import com.warehouse.billing.payment.domain.vo.PaymentActor;
import com.warehouse.commonassets.identificator.BillingCustomerId;

import java.util.Optional;

public interface PaymentActorServicePort {

    PaymentActor currentActor();

    Optional<BillingCustomerId> findCurrentActiveBillingCustomer();
}
