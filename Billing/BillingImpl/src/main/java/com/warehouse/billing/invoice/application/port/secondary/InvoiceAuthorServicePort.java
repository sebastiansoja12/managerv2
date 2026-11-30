package com.warehouse.billing.invoice.application.port.secondary;

import com.warehouse.commonassets.identificator.UserId;

public interface InvoiceAuthorServicePort {

    UserId currentAuthor();
}
