package com.warehouse.geocoding.application.port.primary;

import java.util.List;
import java.util.Optional;

import com.warehouse.commonassets.enumeration.CountryCode;
import com.warehouse.geocoding.application.service.PostalCodeFinder;
import com.warehouse.geocoding.domain.vo.PostalCode;

public class PostalCodePortImpl implements PostalCodePort {

    private static final int MINIMUM_QUERY_LENGTH = 2;

    private final PostalCodeFinder postalCodeFinder;

    public PostalCodePortImpl(final PostalCodeFinder postalCodeFinder) {
        this.postalCodeFinder = postalCodeFinder;
    }

    @Override
    public List<PostalCode> search(final String query) {
        final String trimmedQuery = query == null ? "" : query.trim();
        if (trimmedQuery.length() < MINIMUM_QUERY_LENGTH) {
            return List.of();
        }
        if (Character.isDigit(trimmedQuery.charAt(0))) {
            return postalCodeFinder.findByPostalCodePrefix(trimmedQuery);
        }
        return postalCodeFinder.findByCityPrefix(trimmedQuery);
    }

    @Override
    public Optional<CountryCode> findCountryCode(final String postalCode, final String city) {
        final List<PostalCode> postalCodes = postalCodeFinder.findByPostalCode(postalCode);
        final List<CountryCode> countryCodes = distinctCountryCodes(postalCodes);
        if (countryCodes.size() == 1) {
            return Optional.of(countryCodes.getFirst());
        }
        if (city == null) {
            return Optional.empty();
        }
        final List<CountryCode> cityCountryCodes = distinctCountryCodes(postalCodes.stream()
                .filter(code -> code.city().equalsIgnoreCase(city.trim()))
                .toList());
        return cityCountryCodes.size() == 1 ? Optional.of(cityCountryCodes.getFirst()) : Optional.empty();
    }

    @Override
    public boolean cityMatches(final String postalCode, final String city) {
        return postalCodeFinder.findByPostalCode(postalCode).stream()
                .anyMatch(code -> code.hasCity(city));
    }

    private List<CountryCode> distinctCountryCodes(final List<PostalCode> postalCodes) {
        return postalCodes.stream()
                .map(PostalCode::countryCode)
                .distinct()
                .toList();
    }
}
