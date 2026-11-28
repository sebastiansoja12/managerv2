package com.warehouse.billing.invoice.infrastructure.adapter.primary.mapper;

import com.warehouse.billing.api.dto.PriceQuoteIdDto;
import com.warehouse.billing.invoice.application.port.primary.command.FindInvoicesCommand;
import com.warehouse.billing.invoice.application.port.primary.command.InvoicePaymentCommand;
import com.warehouse.billing.invoice.application.port.primary.command.ManualInvoiceCommand;
import com.warehouse.billing.invoice.application.port.primary.result.InvoicePage;
import com.warehouse.billing.invoice.domain.model.Invoice;
import com.warehouse.billing.invoice.domain.vo.InvoiceLine;
import com.warehouse.billing.invoice.domain.vo.InvoiceParty;
import com.warehouse.billing.invoice.domain.vo.ManualInvoiceLine;
import com.warehouse.billing.invoice.infrastructure.adapter.primary.api.InvoiceApiResponse;
import com.warehouse.billing.invoice.infrastructure.adapter.primary.api.InvoiceBuyerApiRequest;
import com.warehouse.billing.invoice.infrastructure.adapter.primary.api.InvoiceIdDto;
import com.warehouse.billing.invoice.infrastructure.adapter.primary.api.InvoiceLineApi;
import com.warehouse.billing.invoice.infrastructure.adapter.primary.api.InvoicePageApiResponse;
import com.warehouse.billing.invoice.infrastructure.adapter.primary.api.InvoicePartyApi;
import com.warehouse.billing.invoice.infrastructure.adapter.primary.api.InvoicePaymentApiRequest;
import com.warehouse.billing.invoice.infrastructure.adapter.primary.api.ManualInvoiceApiRequest;
import com.warehouse.billing.invoice.infrastructure.adapter.primary.api.PaymentIdDto;
import com.warehouse.commonassets.identificator.InvoiceId;
import com.warehouse.commonassets.identificator.PriceQuoteId;
import com.warehouse.commonassets.identificator.TaxId;
import com.warehouse.commonassets.model.Money;

import java.util.Locale;

public class InvoiceWebMapper {

    public FindInvoicesCommand toFindCommand(final PriceQuoteId priceQuoteId, final int page, final int size) {
        return new FindInvoicesCommand(priceQuoteId, page, size);
    }

    public ManualInvoiceCommand toCommand(final ManualInvoiceApiRequest request) {
        final InvoiceBuyerApiRequest buyer = request.buyer();
        return new ManualInvoiceCommand(request.saleDate(), request.paymentDueDate(),
                new InvoiceParty(buyer.name().trim(), blankToNull(buyer.taxId()) == null ? null
                        : TaxId.of(buyer.taxId().trim()), blankToNull(buyer.street()),
                        blankToNull(buyer.postalCode()), blankToNull(buyer.city()),
                        blankToNull(buyer.countryCode()) == null ? null
                                : buyer.countryCode().trim().toUpperCase(Locale.ROOT),
                        blankToNull(buyer.email())),
                request.currency(),
                request.lines().stream()
                        .map(line -> new ManualInvoiceLine(line.description(), line.vatPercent(),
                                Money.from(line.net(), request.currency())))
                        .toList());
    }

    public InvoicePaymentCommand toCommand(final InvoiceId invoiceId, final InvoicePaymentApiRequest request) {
        return new InvoicePaymentCommand(invoiceId, request.method(), request.paidAt());
    }

    private String blankToNull(final String value) {
        return value == null || value.isBlank() ? null : value.trim();
    }

    public InvoicePageApiResponse toResponse(final InvoicePage page) {
        return new InvoicePageApiResponse(page.invoices().stream().map(this::toResponse).toList(), page.page(),
                page.size(), page.totalElements());
    }

    public InvoiceApiResponse toResponse(final Invoice invoice) {
        return new InvoiceApiResponse(
                new InvoiceIdDto(invoice.id().value()),
                invoice.number(),
                invoice.type(),
                invoice.status(),
                invoice.correctedInvoiceId() == null ? null : new InvoiceIdDto(invoice.correctedInvoiceId().value()),
                invoice.correctedInvoiceNumber(),
                invoice.paymentId() == null ? null : new PaymentIdDto(invoice.paymentId().value()),
                invoice.priceQuoteId() == null ? null : new PriceQuoteIdDto(invoice.priceQuoteId().value()),
                invoice.paymentMethod(),
                invoice.issueDate(),
                invoice.saleDate(),
                toResponse(invoice.seller()),
                toResponse(invoice.buyer()),
                invoice.lines().stream().map(this::toResponse).toList(),
                invoice.net().getAmount(),
                invoice.vat().getAmount(),
                invoice.gross().getAmount(),
                invoice.currency(),
                invoice.issuedAt(),
                invoice.paymentDeadline(),
                invoice.paidAt(),
                invoice.sellerBankAccount(),
                invoice.documentId().isPresent());
    }

    private InvoicePartyApi toResponse(final InvoiceParty party) {
        return new InvoicePartyApi(party.name(), party.taxId() == null ? null : party.taxId().value(),
                party.street(), party.postalCode(), party.city(), party.countryCode(), party.email());
    }

    private InvoiceLineApi toResponse(final InvoiceLine line) {
        return new InvoiceLineApi(line.description(), line.vatPercent(), line.net().getAmount(),
                line.vat().getAmount(), line.gross().getAmount());
    }
}
