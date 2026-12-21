package com.warehouse.shipment.application.port.secondary;

import com.warehouse.commonassets.enumeration.CountryCode;

import java.util.Optional;

public interface PostalCodeServicePort {

    Optional<CountryCode> findCountryCode(final String postalCode, final String city);

    boolean cityMatches(final String postalCode, final String city);
}
