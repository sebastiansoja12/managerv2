package com.warehouse.shipment.application.service;

import com.warehouse.commonassets.enumeration.CountryCode;
import com.warehouse.shipment.application.port.secondary.PostalCodeServicePort;
import com.warehouse.shipment.domain.exception.ShipmentRequestRejectedException;
import com.warehouse.shipment.domain.exception.enumeration.ErrorCode;
import com.warehouse.shipment.domain.vo.Party;

public class ShipmentCountryService {

    private final PostalCodeServicePort postalCodeServicePort;

    private final DepartmentCountryAvailabilityService departmentCountryAvailabilityService;

    public ShipmentCountryService(final PostalCodeServicePort postalCodeServicePort,
                                  final DepartmentCountryAvailabilityService departmentCountryAvailabilityService) {
        this.postalCodeServicePort = postalCodeServicePort;
        this.departmentCountryAvailabilityService = departmentCountryAvailabilityService;
    }

    public Party assignCountry(final Party party, final ErrorCode postalCodeNotFound) {
        return this.postalCodeServicePort.findCountryCode(party.getPostalCode(), party.getCity())
                .map(party::withCountryCode)
                .orElseThrow(() -> new ShipmentRequestRejectedException(postalCodeNotFound));
    }

    public void checkAvailability(final CountryCode senderCountryCode, final CountryCode recipientCountryCode) {
        if (!this.departmentCountryAvailabilityService.isCountryAvailable(senderCountryCode)) {
            throw new ShipmentRequestRejectedException(ErrorCode.ORIGIN_DEPARTMENT_NOT_AVAILABLE);
        }

        if (!this.departmentCountryAvailabilityService.isCountryAvailable(recipientCountryCode)) {
            throw new ShipmentRequestRejectedException(ErrorCode.DESTINATION_DEPARTMENT_NOT_AVAILABLE);
        }
    }
}
