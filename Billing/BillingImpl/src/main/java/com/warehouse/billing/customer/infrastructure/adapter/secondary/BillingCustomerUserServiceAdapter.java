package com.warehouse.billing.customer.infrastructure.adapter.secondary;

import com.warehouse.auth.UserApiService;
import com.warehouse.auth.infrastructure.dto.CreateBusinessCustomerUserApiRequest;
import com.warehouse.auth.infrastructure.dto.UserDto;
import com.warehouse.billing.customer.application.port.secondary.BillingCustomerUserServicePort;
import com.warehouse.billing.customer.domain.vo.BillingCustomerAccount;
import com.warehouse.commonassets.identificator.TenantId;
import com.warehouse.commonassets.identificator.UserId;
import com.warehouse.commonassets.repository.TenantContextProvider;

public class BillingCustomerUserServiceAdapter implements BillingCustomerUserServicePort {

    private static final String LANGUAGE = "pl";

    private final UserApiService userApiService;

    private final TenantContextProvider tenantContextProvider;

    public BillingCustomerUserServiceAdapter(final UserApiService userApiService,
                                             final TenantContextProvider tenantContextProvider) {
        this.userApiService = userApiService;
        this.tenantContextProvider = tenantContextProvider;
    }

    @Override
    public BillingCustomerAccount createUser(final String username, final String name, final String email) {
        final UserDto user = this.userApiService.createBusinessCustomerUser(
                new CreateBusinessCustomerUserApiRequest(username, name, email, LANGUAGE));
        return new BillingCustomerAccount(new UserId(user.userId().value()), new TenantId(user.tenantId().value()));
    }

    @Override
    public String regenerateApiKey(final UserId userId) {
        return this.userApiService.regenerateBusinessCustomerApiKey(userId);
    }

    @Override
    public UserId currentUserId() {
        return this.tenantContextProvider.currentUserId();
    }

    @Override
    public TenantId currentTenantId() {
        return this.tenantContextProvider.currentTenantId();
    }
}
