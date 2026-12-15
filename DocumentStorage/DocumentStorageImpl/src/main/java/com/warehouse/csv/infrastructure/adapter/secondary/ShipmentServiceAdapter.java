package com.warehouse.csv.infrastructure.adapter.secondary;

import com.warehouse.commonassets.identificator.TrackingNumber;
import com.warehouse.commonassets.identificator.ShipmentId;
import com.warehouse.csv.application.port.secondary.ShipmentServicePort;
import com.warehouse.csv.domain.vo.ShipmentCsv;
import com.warehouse.shipment.infrastructure.ShipmentApiService;
import com.warehouse.shipment.infrastructure.dto.ShipmentDocumentDto;
import com.warehouse.shipment.infrastructure.dto.ShipmentPartyDto;

public class ShipmentServiceAdapter implements ShipmentServicePort {

    private final ShipmentApiService shipmentApiService;

    public ShipmentServiceAdapter(final ShipmentApiService shipmentApiService) {
        this.shipmentApiService = shipmentApiService;
    }

    @Override
    public ShipmentId findShipmentId(final TrackingNumber trackingNumber) {
        return new ShipmentId(shipmentApiService.getShipment(trackingNumber).shipmentId().getValue());
    }

    @Override
    public ShipmentCsv find(final ShipmentId shipmentId) {
        final ShipmentDocumentDto document = shipmentApiService.getShipmentDocument(shipmentId);
        final ShipmentCsv.ShipmentCsvBuilder builder = ShipmentCsv.builder()
                .shipmentId(document.shipmentId());
        final ShipmentPartyDto sender = document.sender();
        if (sender != null) {
            builder.firstName(sender.firstName())
                    .lastName(sender.lastName())
                    .senderEmail(sender.email())
                    .senderTelephoneNumber(sender.telephoneNumber())
                    .senderCity(sender.city())
                    .senderPostalCode(sender.postalCode())
                    .senderStreet(sender.street());
        }
        final ShipmentPartyDto recipient = document.recipient();
        if (recipient != null) {
            builder.recipientFirstName(recipient.firstName())
                    .recipientLastName(recipient.lastName())
                    .recipientEmail(recipient.email())
                    .recipientTelephoneNumber(recipient.telephoneNumber())
                    .recipientCity(recipient.city())
                    .recipientPostalCode(recipient.postalCode())
                    .recipientStreet(recipient.street());
        }
        return builder.build();
    }
}
