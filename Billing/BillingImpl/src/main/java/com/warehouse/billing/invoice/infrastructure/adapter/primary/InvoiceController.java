package com.warehouse.billing.invoice.infrastructure.adapter.primary;

import com.warehouse.auth.AccessUserControl;
import com.warehouse.commonassets.enumeration.AccountLevel;
import com.warehouse.billing.invoice.application.port.primary.InvoicePort;
import com.warehouse.billing.invoice.infrastructure.adapter.primary.api.InvoiceApiResponse;
import com.warehouse.billing.invoice.infrastructure.adapter.primary.api.InvoicePageApiResponse;
import com.warehouse.billing.invoice.infrastructure.adapter.primary.api.InvoicePaymentApiRequest;
import com.warehouse.billing.invoice.infrastructure.adapter.primary.api.ManualInvoiceApiRequest;
import com.warehouse.billing.invoice.infrastructure.adapter.primary.mapper.InvoiceWebMapper;
import com.warehouse.commonassets.identificator.InvoiceId;
import com.warehouse.commonassets.identificator.PriceQuoteId;
import jakarta.validation.Valid;
import org.springframework.http.ContentDisposition;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@AccessUserControl
@RestController
@RequestMapping("/billing/invoices")
public class InvoiceController {

    private final InvoicePort invoicePort;

    private final InvoiceWebMapper invoiceWebMapper;

    public InvoiceController(final InvoicePort invoicePort, final InvoiceWebMapper invoiceWebMapper) {
        this.invoicePort = invoicePort;
        this.invoiceWebMapper = invoiceWebMapper;
    }

    @GetMapping
    public ResponseEntity<InvoicePageApiResponse> find(
            @RequestParam(required = false) final PriceQuoteId priceQuoteId,
            @RequestParam(defaultValue = "0") final int page,
            @RequestParam(defaultValue = "20") final int size) {
        return ResponseEntity.ok(this.invoiceWebMapper.toResponse(this.invoicePort.find(
                this.invoiceWebMapper.toFindCommand(priceQuoteId, page, size))));
    }

    @GetMapping("/{invoiceId}")
    public ResponseEntity<InvoiceApiResponse> get(@PathVariable final InvoiceId invoiceId) {
        return this.invoicePort.findById(invoiceId)
                .map(this.invoiceWebMapper::toResponse)
                .map(ResponseEntity::ok)
                .orElseGet(() -> ResponseEntity.notFound().build());
    }

    @GetMapping("/{invoiceId}/pdf")
    public ResponseEntity<byte[]> downloadPdf(@PathVariable final InvoiceId invoiceId) {
        return this.invoicePort.findDocument(invoiceId)
                .map(document -> ResponseEntity.ok()
                        .contentType(MediaType.APPLICATION_PDF)
                        .header(HttpHeaders.CONTENT_DISPOSITION,
                                ContentDisposition.attachment().filename(document.fileName()).build().toString())
                        .body(document.content()))
                .orElseGet(() -> ResponseEntity.notFound().build());
    }

    @AccessUserControl(minimumLevel = AccountLevel.MANAGER)
    @PostMapping
    public ResponseEntity<InvoiceApiResponse> createDraft(@Valid @RequestBody final ManualInvoiceApiRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(this.invoiceWebMapper.toResponse(
                this.invoicePort.createDraft(this.invoiceWebMapper.toCommand(request))));
    }

    @AccessUserControl(minimumLevel = AccountLevel.MANAGER)
    @PutMapping("/{invoiceId}")
    public ResponseEntity<InvoiceApiResponse> changeDraft(@PathVariable final InvoiceId invoiceId,
                                                          @Valid @RequestBody final ManualInvoiceApiRequest request) {
        return ResponseEntity.ok(this.invoiceWebMapper.toResponse(
                this.invoicePort.changeDraft(invoiceId, this.invoiceWebMapper.toCommand(request))));
    }

    @AccessUserControl(minimumLevel = AccountLevel.MANAGER)
    @PostMapping("/{invoiceId}/issue")
    public ResponseEntity<InvoiceApiResponse> issueDraft(@PathVariable final InvoiceId invoiceId) {
        return ResponseEntity.ok(this.invoiceWebMapper.toResponse(this.invoicePort.issueDraft(invoiceId)));
    }

    @AccessUserControl(minimumLevel = AccountLevel.MANAGER)
    @DeleteMapping("/{invoiceId}")
    public ResponseEntity<Void> discardDraft(@PathVariable final InvoiceId invoiceId) {
        this.invoicePort.discardDraft(invoiceId);
        return ResponseEntity.noContent().build();
    }

    @AccessUserControl(minimumLevel = AccountLevel.MANAGER)
    @PostMapping("/{invoiceId}/payment")
    public ResponseEntity<InvoiceApiResponse> recordPayment(@PathVariable final InvoiceId invoiceId,
                                                            @Valid @RequestBody final InvoicePaymentApiRequest request) {
        return ResponseEntity.ok(this.invoiceWebMapper.toResponse(
                this.invoicePort.recordPayment(this.invoiceWebMapper.toCommand(invoiceId, request))));
    }

    @AccessUserControl(minimumLevel = AccountLevel.MANAGER)
    @PutMapping("/{invoiceId}/payment")
    public ResponseEntity<InvoiceApiResponse> changePayment(@PathVariable final InvoiceId invoiceId,
                                                            @Valid @RequestBody final InvoicePaymentApiRequest request) {
        return ResponseEntity.ok(this.invoiceWebMapper.toResponse(
                this.invoicePort.changePayment(this.invoiceWebMapper.toCommand(invoiceId, request))));
    }
}
