package com.warehouse.organisationstructure.api.dto;

import java.time.LocalDate;

public record CreateTenantApiRequest(String userFirstName,
                                       String userLastName,
                                       String username,
                                       String password,
                                       String language,
                                       String email,
                                       String taxId,
                                       boolean supportsLockers,
                                       boolean supportsInternationalShipping,
                                       boolean supportsCashOnDelivery,
                                       String contactPhone,
                                       String contactEmail,
                                       String companyName,
                                       LocalDate contractStartDate,
                                       LocalDate contractEndDate,
                                       LocalDate foundedDate,
                                       TenantConfigurationDto configuration,
                                       TenantGeocodingConfigurationDto geocodingConfiguration,
                                       FirstDepartmentDto firstDepartment) {
}
