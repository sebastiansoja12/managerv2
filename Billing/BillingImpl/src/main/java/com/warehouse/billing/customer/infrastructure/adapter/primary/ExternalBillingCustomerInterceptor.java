package com.warehouse.billing.customer.infrastructure.adapter.primary;

import com.warehouse.billing.customer.application.port.primary.BillingCustomerPort;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.http.HttpMethod;
import org.springframework.lang.NonNull;
import org.springframework.web.servlet.HandlerInterceptor;

public class ExternalBillingCustomerInterceptor implements HandlerInterceptor {

    private final BillingCustomerPort billingCustomerPort;

    public ExternalBillingCustomerInterceptor(final BillingCustomerPort billingCustomerPort) {
        this.billingCustomerPort = billingCustomerPort;
    }

    @Override
    public boolean preHandle(@NonNull final HttpServletRequest request, @NonNull final HttpServletResponse response,
                             @NonNull final Object handler) {
        if (HttpMethod.OPTIONS.matches(request.getMethod())) {
            return true;
        }
        this.billingCustomerPort.currentActive();
        return true;
    }
}
