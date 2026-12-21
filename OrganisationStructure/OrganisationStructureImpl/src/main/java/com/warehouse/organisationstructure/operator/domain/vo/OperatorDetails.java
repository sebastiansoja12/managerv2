package com.warehouse.organisationstructure.operator.domain.vo;

import java.time.LocalDate;

import com.warehouse.commonassets.identificator.TaxId;

public record OperatorDetails(TaxId taxId,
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
