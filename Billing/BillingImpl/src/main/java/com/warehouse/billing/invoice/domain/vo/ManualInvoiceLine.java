package com.warehouse.billing.invoice.domain.vo;

import com.warehouse.billing.invoice.domain.exception.InvoiceException;
import com.warehouse.commonassets.model.Money;

import java.math.BigDecimal;

public record ManualInvoiceLine(String description, BigDecimal vatPercent, Money net) {

    public ManualInvoiceLine {
        if (description == null || description.isBlank()) {
            throw new InvoiceException(InvoiceException.Reason.INVALID_REQUEST, "Invoice line needs a description");
        }
        if (vatPercent.signum() < 0 || !net.isPositive()) {
            throw new InvoiceException(InvoiceException.Reason.INVALID_REQUEST,
                    "Invoice line needs a positive net amount and a non-negative VAT rate");
        }
    }

    public InvoiceLine toInvoiceLine() {
        final Money vat = net.percentage(vatPercent);
        return new InvoiceLine(description.trim(), vatPercent, net, vat, net.add(vat));
    }
}
