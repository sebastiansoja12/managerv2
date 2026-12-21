package com.warehouse.deliveryreturn.infrastructure.adapter.secondary;

import java.util.List;
import java.util.Objects;
import java.util.stream.Collectors;
import java.util.stream.Stream;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import com.warehouse.commonassets.identificator.ShipmentId;
import com.warehouse.commonassets.identificator.TrackingNumber;
import com.warehouse.deliveryreturn.domain.enumeration.ReturnPickupLookupFailure;
import com.warehouse.deliveryreturn.domain.exception.ReturnPickupLookupException;
import com.warehouse.deliveryreturn.application.port.secondary.ReturnLabelServicePort;
import com.warehouse.deliveryreturn.domain.vo.LabelParty;
import com.warehouse.deliveryreturn.domain.vo.ReturnLabel;
import com.warehouse.deliveryreturn.domain.vo.ReturnLookupResult;
import com.warehouse.shipment.infrastructure.ShipmentApiService;
import com.warehouse.shipment.infrastructure.dto.ShipmentDocumentDto;
import com.warehouse.shipment.infrastructure.dto.ShipmentPartyDto;

public class ReturnLabelServiceAdapter implements ReturnLabelServicePort {

    private static final Logger log = LoggerFactory.getLogger(ReturnLabelServiceAdapter.class);

    private final ShipmentApiService shipmentApiService;

    public ReturnLabelServiceAdapter(final ShipmentApiService shipmentApiService) {
        this.shipmentApiService = shipmentApiService;
    }

    @Override
    public ReturnLabel label(final ReturnLookupResult lookupResult) {
        try {
            final ShipmentDocumentDto document = shipmentApiService
                    .getShipmentDocument(lookupResult.returnShipmentId());
            final TrackingNumber originalTrackingNumber = Objects.requireNonNull(shipmentApiService
                    .findTrackingNumbers(List.of(lookupResult.shipmentId()))
                    .get(lookupResult.shipmentId()));
            return new ReturnLabel(originalTrackingNumber, new TrackingNumber(document.trackingNumber()),
                    party(document.sender()), party(document.recipient()));
        } catch (final RuntimeException exception) {
            log.error("Return label could not be built: {}", exception.getClass().getSimpleName());
            throw new ReturnPickupLookupException(ReturnPickupLookupFailure.UNAVAILABLE);
        }
    }

    private LabelParty party(final ShipmentPartyDto party) {
        final String name = Stream.of(party.firstName(), party.lastName())
                .filter(Objects::nonNull)
                .map(String::trim)
                .filter(namePart -> !namePart.isEmpty())
                .collect(Collectors.joining(" "));
        return new LabelParty(name, party.street(), party.postalCode(), party.city(), party.countryCode());
    }
}
