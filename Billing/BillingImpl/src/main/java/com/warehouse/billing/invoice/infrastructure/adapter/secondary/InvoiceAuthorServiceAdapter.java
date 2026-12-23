package com.warehouse.billing.invoice.infrastructure.adapter.secondary;

import com.warehouse.billing.invoice.application.port.secondary.InvoiceAuthorServicePort;
import com.warehouse.commonassets.identificator.UserId;
import com.warehouse.commonassets.repository.TenantContextProvider;
import com.warehouse.commonassets.repository.TenantDetails;
import com.warehouse.organisationstructure.api.OperatorApiService;

public class InvoiceAuthorServiceAdapter implements InvoiceAuthorServicePort {

    private final OperatorApiService operatorApiService;

    private final TenantContextProvider operatorContextProvider;

    public InvoiceAuthorServiceAdapter(final OperatorApiService operatorApiService,
                                       final TenantContextProvider operatorContextProvider) {
        this.operatorApiService = operatorApiService;
        this.operatorContextProvider = operatorContextProvider;
    }

    @Override
    public UserId currentAuthor() {
        return this.operatorContextProvider.currentContext()
                .map(TenantDetails::userId)
                .orElseGet(() -> this.operatorApiService.getById(this.operatorContextProvider.currentOperatorId())
                        .registeringUserId());
    }
}
