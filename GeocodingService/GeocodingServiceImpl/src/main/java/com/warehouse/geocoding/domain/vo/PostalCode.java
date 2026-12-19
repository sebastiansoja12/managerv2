package com.warehouse.geocoding.domain.vo;

import com.warehouse.commonassets.enumeration.CountryCode;

public record PostalCode(CountryCode countryCode, String postalCode, String city, String regionCode,
                         Coordinates coordinates) {

    private static final String CITY_SUFFIX_START = " (";

    public boolean hasCity(final String cityName) {
        if (cityName == null) {
            return false;
        }
        final String expectedCity = cityName.trim();
        return this.city.equalsIgnoreCase(expectedCity) || cityWithoutSuffix().equalsIgnoreCase(expectedCity);
    }

    private String cityWithoutSuffix() {
        final int suffixStart = this.city.indexOf(CITY_SUFFIX_START);
        return suffixStart < 0 ? this.city : this.city.substring(0, suffixStart);
    }
}
