package com.warehouse.billing.invoice.infrastructure.adapter.secondary;

import com.warehouse.billing.invoice.application.port.secondary.InvoiceAuthorServicePort;
import com.warehouse.commonassets.identificator.UserId;
import com.warehouse.commonassets.repository.OperatorContextProvider;
import com.warehouse.commonassets.repository.OperatorDetails;
import com.warehouse.organisationstructure.api.OperatorApiService;

public class InvoiceAuthorServiceAdapter implements InvoiceAuthorServicePort {

    private final OperatorApiService operatorApiService;

    private final OperatorContextProvider operatorContextProvider;

    public InvoiceAuthorServiceAdapter(final OperatorApiService operatorApiService,
                                       final OperatorContextProvider operatorContextProvider) {
        this.operatorApiService = operatorApiService;
        this.operatorContextProvider = operatorContextProvider;
    }

    @Override
    public UserId currentAuthor() {
        return this.operatorContextProvider.currentContext()
                .map(OperatorDetails::userId)
                .orElseGet(() -> this.operatorApiService.getById(this.operatorContextProvider.currentOperatorId())
                        .registeringUserId());
    }
}
