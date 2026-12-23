package com.warehouse.organisationstructure.tenant.domain.vo;

public record TenantProvisioningDetails(String userFirstName,
                                          String userLastName,
                                          String username,
                                          String password,
                                          String language,
                                          String email,
                                          TenantGeocodingConfiguration geocodingConfiguration,
                                          FirstDepartment firstDepartment) {

    public record FirstDepartment(String departmentCode,
                                  String city,
                                  String street,
                                  String postalCode,
                                  String countryCode,
                                  String openingHours,
                                  String departmentType) {
    }
}
