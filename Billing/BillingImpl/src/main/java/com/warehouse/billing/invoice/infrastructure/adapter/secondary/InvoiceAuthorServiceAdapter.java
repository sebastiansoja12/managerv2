package com.warehouse.billing.invoice.infrastructure.adapter.secondary;

import com.warehouse.billing.invoice.application.port.secondary.InvoiceAuthorServicePort;
import com.warehouse.commonassets.identificator.UserId;
import com.warehouse.commonassets.repository.TenantContextProvider;
import com.warehouse.commonassets.repository.TenantDetails;
import com.warehouse.organisationstructure.api.TenantApiService;

public class InvoiceAuthorServiceAdapter implements InvoiceAuthorServicePort {

    private final TenantApiService tenantApiService;

    private final TenantContextProvider tenantContextProvider;

    public InvoiceAuthorServiceAdapter(final TenantApiService tenantApiService,
                                       final TenantContextProvider tenantContextProvider) {
        this.tenantApiService = tenantApiService;
        this.tenantContextProvider = tenantContextProvider;
    }

    @Override
    public UserId currentAuthor() {
        return this.tenantContextProvider.currentContext()
                .map(TenantDetails::userId)
                .orElseGet(() -> this.tenantApiService.getById(this.tenantContextProvider.currentTenantId())
                        .registeringUserId());
    }
}
