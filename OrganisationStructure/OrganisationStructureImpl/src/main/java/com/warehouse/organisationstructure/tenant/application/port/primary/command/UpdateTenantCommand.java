package com.warehouse.organisationstructure.tenant.application.port.primary.command;

import com.warehouse.commonassets.identificator.TaxId;
import com.warehouse.organisationstructure.tenant.domain.enumeration.TenantStatus;
import com.warehouse.organisationstructure.tenant.domain.vo.TenantDetails;
import com.warehouse.organisationstructure.tenantconfiguration.domain.vo.TenantConfiguration;

import java.time.LocalDate;

public record UpdateTenantCommand(TaxId taxId,
                                    boolean supportsLockers,
                                    boolean supportsInternationalShipping,
                                    boolean supportsCashOnDelivery,
                                    String contactPhone,
                                    String contactEmail,
                                    String companyName,
                                    LocalDate contractStartDate,
                                    LocalDate contractEndDate,
                                    LocalDate foundedDate,
                                    TenantConfiguration configuration,
                                    TenantStatus status) {

    public TenantDetails details() {
        return new TenantDetails(taxId, supportsLockers, supportsInternationalShipping, supportsCashOnDelivery,
                contactPhone, contactEmail, companyName, contractStartDate, contractEndDate, foundedDate);
    }
}
