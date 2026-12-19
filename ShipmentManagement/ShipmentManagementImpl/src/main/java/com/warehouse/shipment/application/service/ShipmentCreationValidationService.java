package com.warehouse.shipment.application.service;

import com.warehouse.shipment.application.port.primary.command.ShipmentCreateCommand;
import com.warehouse.shipment.application.port.secondary.PostalCodeServicePort;
import com.warehouse.shipment.domain.exception.ShipmentRequestRejectedException;
import com.warehouse.shipment.domain.exception.enumeration.ErrorCode;
import com.warehouse.shipment.domain.helper.Result;
import com.warehouse.shipment.domain.service.AddressValidationService;
import com.warehouse.shipment.domain.service.ShipmentFeatureValidationService;
import com.warehouse.shipment.domain.service.ShipmentStateValidatorService;
import com.warehouse.shipment.domain.vo.Address;
import com.warehouse.shipment.domain.vo.Party;
import com.warehouse.shipment.domain.vo.conf.OperatorShipmentConfiguration;

public class ShipmentCreationValidationService {

    private final ShipmentCountryService shipmentCountryService;

    private final AddressValidationService addressValidationService;

    private final ShipmentFeatureValidationService shipmentFeatureValidationService;

    private final ShipmentStateValidatorService shipmentStateValidatorService;

    private final PostalCodeServicePort postalCodeServicePort;

    public ShipmentCreationValidationService(final ShipmentCountryService shipmentCountryService,
                                             final AddressValidationService addressValidationService,
                                             final ShipmentFeatureValidationService shipmentFeatureValidationService,
                                             final ShipmentStateValidatorService shipmentStateValidatorService,
                                             final PostalCodeServicePort postalCodeServicePort) {
        this.shipmentCountryService = shipmentCountryService;
        this.addressValidationService = addressValidationService;
        this.shipmentFeatureValidationService = shipmentFeatureValidationService;
        this.shipmentStateValidatorService = shipmentStateValidatorService;
        this.postalCodeServicePort = postalCodeServicePort;
    }

    public Result<ShipmentCandidate, ErrorCode> validate(final ShipmentCreateCommand command,
                                                         final OperatorShipmentConfiguration configuration) {
        try {
            return Result.success(validatedShipment(command, configuration));
        } catch (final ShipmentRequestRejectedException exception) {
            return Result.failure(exception.getErrorCode());
        }
    }

    private ShipmentCandidate validatedShipment(final ShipmentCreateCommand command,
                                                final OperatorShipmentConfiguration configuration) {
        checkSenderReference(command, configuration);
        final Party sender = this.shipmentCountryService.assignCountry(
                command.getSender(), ErrorCode.SENDER_POSTAL_CODE_NOT_FOUND);
        final Party recipient = this.shipmentCountryService.assignCountry(
                command.getRecipient(), ErrorCode.RECIPIENT_POSTAL_CODE_NOT_FOUND);

        final ShipmentCandidate shipment = new ShipmentCandidate(command, configuration, sender, recipient);
        checkPostalCodes(shipment);
        checkAddresses(shipment);
        checkCountries(shipment);
        checkFeatures(shipment);
        checkLimits(shipment);
        return shipment;
    }

    private void checkSenderReference(final ShipmentCreateCommand command,
                                      final OperatorShipmentConfiguration configuration) {
        rejectOnFailure(configuration.validationRules().validateSenderReference(command.getCustomerReference()));
    }

    private void checkPostalCodes(final ShipmentCandidate shipment) {
        if (shipment.configuration().validationRules().validatePostalCode()) {
            checkCity(shipment.sender(), ErrorCode.SENDER_CITY_POSTAL_CODE_MISMATCH);
            checkCity(shipment.recipient(), ErrorCode.RECIPIENT_CITY_POSTAL_CODE_MISMATCH);
        }
    }

    private void checkCity(final Party party, final ErrorCode mismatch) {
        if (!this.postalCodeServicePort.cityMatches(party.getPostalCode(), party.getCity())) {
            throw new ShipmentRequestRejectedException(mismatch);
        }
    }

    private void checkAddresses(final ShipmentCandidate shipment) {
        rejectOnFailure(this.addressValidationService.validateAddresses(Address.from(shipment.sender()),
                Address.from(shipment.recipient()), shipment.configuration().validationRules()));
    }

    private void checkCountries(final ShipmentCandidate shipment) {
        this.shipmentCountryService.checkAvailability(shipment.sender().getCountryCode(),
                shipment.recipient().getCountryCode());
    }

    private void checkFeatures(final ShipmentCandidate shipment) {
        rejectOnFailure(this.shipmentFeatureValidationService.validate(shipment.serviceProfile(),
                shipment.configuration().features()));
    }

    private void checkLimits(final ShipmentCandidate shipment) {
        if (this.shipmentStateValidatorService
                .validateShipmentLimitations(shipment.configuration(), shipment.metrics()).isFailure()) {
            throw new ShipmentRequestRejectedException(ErrorCode.SHIPMENT_EXTENDED_LIMITATIONS);
        }
    }

    private void rejectOnFailure(final Result<Void, ErrorCode> result) {
        if (result.isFailure()) {
            throw new ShipmentRequestRejectedException(result.getFailure());
        }
    }
}
