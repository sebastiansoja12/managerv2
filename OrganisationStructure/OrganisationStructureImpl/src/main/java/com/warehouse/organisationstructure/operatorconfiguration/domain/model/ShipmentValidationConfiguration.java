package com.warehouse.organisationstructure.operatorconfiguration.domain.model;

public class ShipmentValidationConfiguration {
    private boolean validateAddressData;
    private boolean requireSenderReference;
    private boolean validatePostalCode;

    public ShipmentValidationConfiguration() {
    }

    public ShipmentValidationConfiguration(final boolean validateAddressData,
                                           final boolean requireSenderReference,
                                           final boolean validatePostalCode) {
        this.validateAddressData = validateAddressData;
        this.requireSenderReference = requireSenderReference;
        this.validatePostalCode = validatePostalCode;
    }

    public static ShipmentValidationConfiguration defaultConfiguration() {
        return new ShipmentValidationConfiguration(true, false, true);
    }

    public boolean isValidateAddressData() { return validateAddressData; }
    public boolean isRequireSenderReference() { return requireSenderReference; }
    public boolean isValidatePostalCode() { return validatePostalCode; }
}
