package com.warehouse.organisationstructure.api.dto;

public record ShipmentValidationConfigurationDto(
        boolean validateAddressData,
        boolean requireSenderReference,
        boolean validatePostalCode
) {
}
