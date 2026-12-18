package com.warehouse.organisationstructure.api.dto;

public record ShipmentValidationConfigurationDto(
        boolean validateAddressData,
        boolean preventDuplicateTracking,
        boolean requireSenderReference,
        boolean validatePostalCode
) {
}
