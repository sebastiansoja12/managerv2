package com.warehouse.organisationstructure.operatorconfiguration.domain.model;

public class ShipmentValidationConfiguration {
    private boolean validateAddressData;
    private boolean preventDuplicateTracking;
    private boolean requireSenderReference;
    private boolean validatePostalCode;

    public ShipmentValidationConfiguration() {
    }

    public ShipmentValidationConfiguration(final boolean validateAddressData,
                                           final boolean preventDuplicateTracking,
                                           final boolean requireSenderReference,
                                           final boolean validatePostalCode) {
        this.validateAddressData = validateAddressData;
        this.preventDuplicateTracking = preventDuplicateTracking;
        this.requireSenderReference = requireSenderReference;
        this.validatePostalCode = validatePostalCode;
    }

    public static ShipmentValidationConfiguration defaultConfiguration() {
        return new ShipmentValidationConfiguration(true, true, false, true);
    }

    public boolean isValidateAddressData() { return validateAddressData; }
    public boolean isPreventDuplicateTracking() { return preventDuplicateTracking; }
    public boolean isRequireSenderReference() { return requireSenderReference; }
    public boolean isValidatePostalCode() { return validatePostalCode; }
}
