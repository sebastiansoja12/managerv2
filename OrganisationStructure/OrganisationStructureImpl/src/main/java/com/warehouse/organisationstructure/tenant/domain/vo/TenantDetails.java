package com.warehouse.organisationstructure.tenant.domain.vo;

import java.time.LocalDate;

import com.warehouse.commonassets.identificator.TaxId;

public record TenantDetails(TaxId taxId,
                              boolean supportsLockers,
                              boolean supportsInternationalShipping,
                              boolean supportsCashOnDelivery,
                              String contactPhone,
                              String contactEmail,
                              String companyName,
                              LocalDate contractStartDate,
                              LocalDate contractEndDate,
                              LocalDate foundedDate) {
}
