package com.warehouse.geocoding.application.service;

import java.util.List;

import com.warehouse.geocoding.application.port.secondary.PostalCodeRepository;
import com.warehouse.geocoding.domain.vo.PostalCode;

public class PostalCodeFinder {

    private final PostalCodeRepository postalCodeRepository;

    public PostalCodeFinder(final PostalCodeRepository postalCodeRepository) {
        this.postalCodeRepository = postalCodeRepository;
    }

    public List<PostalCode> findByPostalCode(final String postalCode) {
        if (postalCode == null || postalCode.isBlank()) {
            return List.of();
        }
        final String trimmedPostalCode = postalCode.trim();
        final List<PostalCode> postalCodes = this.postalCodeRepository.findByPostalCode(trimmedPostalCode);
        if (postalCodes.isEmpty()) {
            return this.postalCodeRepository.findByPostalCode(withPolishSeparator(trimmedPostalCode));
        }
        return postalCodes;
    }

    public List<PostalCode> findByPostalCodePrefix(final String postalCodePrefix) {
        return this.postalCodeRepository.findByPostalCodePrefix(withPolishSeparator(postalCodePrefix));
    }

    public List<PostalCode> findByCityPrefix(final String cityPrefix) {
        return this.postalCodeRepository.findByCityPrefix(cityPrefix);
    }

    private String withPolishSeparator(final String postalCode) {
        if (postalCode.matches("\\d{3,5}")) {
            return postalCode.substring(0, 2) + "-" + postalCode.substring(2);
        }
        return postalCode;
    }
}
