package com.warehouse.organisationstructure.operator.application.port.primary.command;

import com.warehouse.commonassets.identificator.TaxId;
import com.warehouse.organisationstructure.operator.domain.enumeration.OperatorStatus;
import com.warehouse.organisationstructure.operator.domain.vo.OperatorDetails;
import com.warehouse.organisationstructure.operatorconfiguration.domain.model.OperatorConfiguration;

import java.time.LocalDate;

public record UpdateOperatorCommand(TaxId taxId,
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
                                    OperatorStatus status) {

    public OperatorDetails details() {
        return new OperatorDetails(taxId, supportsLockers, supportsInternationalShipping, supportsCashOnDelivery,
                contactPhone, contactEmail, companyName, contractStartDate, contractEndDate, foundedDate);
    }
}
