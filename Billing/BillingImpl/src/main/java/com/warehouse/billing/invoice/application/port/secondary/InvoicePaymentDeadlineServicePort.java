package com.warehouse.billing.invoice.application.port.secondary;

import java.time.Duration;

public interface InvoicePaymentDeadlineServicePort {

    Duration paymentDeadline();
}
