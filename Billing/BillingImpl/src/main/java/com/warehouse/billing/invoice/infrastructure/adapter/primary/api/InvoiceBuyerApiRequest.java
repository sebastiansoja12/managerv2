package com.warehouse.billing.invoice.infrastructure.adapter.primary.api;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

public record InvoiceBuyerApiRequest(@NotBlank @Size(max = 255) String name,
                                     @Pattern(regexp = "[A-Za-z0-9]{5,20}") String taxId,
                                     @Size(max = 255) String street,
                                     @Size(max = 20) String postalCode,
                                     @Size(max = 255) String city,
                                     @Pattern(regexp = "[A-Za-z]{2}") String countryCode,
                                     @Email @Size(max = 255) String email) {
}
