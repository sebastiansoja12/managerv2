package com.warehouse.organisationstructure.operator.application.port.primary.command;

import com.warehouse.commonassets.identificator.TaxId;
import com.warehouse.organisationstructure.operator.domain.vo.OperatorDetails;
import com.warehouse.organisationstructure.operator.domain.vo.OperatorGeocodingConfiguration;
import com.warehouse.organisationstructure.operatorconfiguration.domain.model.OperatorConfiguration;

import java.time.LocalDate;

public record CreateOperatorCommand(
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
        OperatorConfiguration configuration,
        OperatorGeocodingConfiguration geocodingConfiguration,
        FirstDepartment firstDepartment
) {

    public OperatorDetails details() {
        return new OperatorDetails(taxId, supportsLockers, supportsInternationalShipping, supportsCashOnDelivery,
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
