package com.warehouse.organisationstructure.tenant.application.port.primary.command;

import com.warehouse.commonassets.identificator.TaxId;
import com.warehouse.organisationstructure.tenant.domain.vo.TenantDetails;
import com.warehouse.organisationstructure.tenant.domain.vo.TenantGeocodingConfiguration;
import com.warehouse.organisationstructure.tenantconfiguration.domain.vo.TenantConfiguration;

import java.time.LocalDate;

public record CreateTenantCommand(
        String userFirstName,
        String userLastName,
        String username,
        String password,
        String language,
        String email,
        TaxId taxId,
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
        TenantGeocodingConfiguration geocodingConfiguration,
        FirstDepartment firstDepartment
) {

    public TenantDetails details() {
        return new TenantDetails(taxId, supportsLockers, supportsInternationalShipping, supportsCashOnDelivery,
                contactPhone, contactEmail, companyName, contractStartDate, contractEndDate, foundedDate);
    }

    public record FirstDepartment(String departmentCode,
                                  String city,
                                  String street,
                                  String postalCode,
                                  String countryCode,
                                  String openingHours,
                                  String departmentType) {
    }
}
