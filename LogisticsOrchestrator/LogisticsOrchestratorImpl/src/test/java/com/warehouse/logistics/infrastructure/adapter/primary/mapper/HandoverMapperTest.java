package com.warehouse.logistics.infrastructure.adapter.primary.mapper;

import static org.junit.jupiter.api.Assertions.assertEquals;
import com.warehouse.terminal.jaxb.HandoverPlaceType;
import com.warehouse.commonassets.enumeration.HandoverPlace;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.StringReader;
import java.util.List;
import java.util.UUID;

import org.junit.jupiter.api.Test;

import com.warehouse.commonassets.identificator.ProcessId;
import com.warehouse.commonassets.identificator.TrackingNumber;
import com.warehouse.logistics.application.port.primary.command.ShipmentHandoverRequest;
import com.warehouse.logistics.application.port.primary.result.ShipmentHandoverDetail;
import com.warehouse.logistics.application.port.primary.result.ShipmentHandoverResponse;
import com.warehouse.logistics.domain.enumeration.HandoverType;
import com.warehouse.logistics.domain.vo.HandoverCode;
import com.warehouse.logistics.domain.vo.HandoverShipment;
import com.warehouse.terminal.jaxb.HandoverDetailType;
import com.warehouse.terminal.jaxb.HandoverDetailsType;
import com.warehouse.terminal.jaxb.HandoverRequest;
import com.warehouse.terminal.jaxb.HandoverResponse;
import com.warehouse.terminal.jaxb.HandoverResponseDetailType;

import jakarta.xml.bind.JAXBContext;
import jakarta.xml.bind.JAXBException;

class HandoverMapperTest {

    private static final ProcessId PROCESS_ID = new ProcessId(UUID.fromString("3c1d9a7e-4b2f-4e6a-8d15-9f0a7b6c5d43"));

    private final HandoverMapper handoverMapper = new HandoverMapper();

    @Test
    void shouldMapCodeForEachShipment() {
        final HandoverDetailsType handoverDetails = new HandoverDetailsType();
        handoverDetails.getHandoverDetail().add(detail(" TRK-001 ", " 123456 "));
        handoverDetails.getHandoverDetail().add(detail("TRK-002", "   "));
        handoverDetails.getHandoverDetail().add(detail("TRK-003", null));
        handoverDetails.setRegisteredOffline(true);
        handoverDetails.setHandoverPlace(HandoverPlaceType.NEIGHBOUR);
        handoverDetails.setHandoverNote("nr 5");
        final HandoverRequest handoverRequest = new HandoverRequest();
        handoverRequest.setHandoverDetails(handoverDetails);

        final ShipmentHandoverRequest command = handoverMapper.map(PROCESS_ID, handoverRequest);

        assertEquals(List.of(
                new HandoverShipment(new TrackingNumber("TRK-001"), new HandoverCode("123456"), HandoverType.UNKNOWN),
                new HandoverShipment(new TrackingNumber("TRK-002"), null, HandoverType.UNKNOWN),
                new HandoverShipment(new TrackingNumber("TRK-003"), null, HandoverType.UNKNOWN)), command.shipments());
        assertTrue(command.registeredOffline());
        assertEquals(HandoverPlace.NEIGHBOUR, command.handoverPlace());
        assertEquals("nr 5", command.handoverNote());
    }

    @Test
    void shouldMapRequestWithoutNewElements() throws JAXBException {
        final String xml = """
                <HandoverRequest xmlns="http://warehouse.com/logistics/terminal">
                    <HandoverDetails>
                        <RecipientName>Jan Kowalski</RecipientName>
                        <Signature>signature</Signature>
                        <HandoverDetail>
                            <TrackingNumber>TRK-001</TrackingNumber>
                        </HandoverDetail>
                    </HandoverDetails>
                </HandoverRequest>
                """;
        final HandoverRequest handoverRequest = (HandoverRequest) JAXBContext.newInstance(HandoverRequest.class)
                .createUnmarshaller().unmarshal(new StringReader(xml));

        final ShipmentHandoverRequest command = handoverMapper.map(PROCESS_ID, handoverRequest);

        assertEquals(List.of(new HandoverShipment(new TrackingNumber("TRK-001"), null, HandoverType.UNKNOWN)), command.shipments());
        assertNull(command.shipments().getFirst().code());
        assertEquals(HandoverPlace.RECIPIENT, command.handoverPlace());
        assertFalse(command.registeredOffline());
        assertEquals("Jan Kowalski", command.recipientName());
        assertEquals("signature", command.signature());
    }

    @Test
    void shouldMapIdentificationMethodOfEachShipment() throws JAXBException {
        final String xml = """
                <HandoverRequest xmlns="http://warehouse.com/logistics/terminal">
                    <HandoverDetails>
                        <HandoverDetail>
                            <TrackingNumber>TRK-001</TrackingNumber>
                            <IdentificationMethod>SCANNED</IdentificationMethod>
                            <HandoverCode>123456</HandoverCode>
                        </HandoverDetail>
                        <HandoverDetail>
                            <TrackingNumber>TRK-002</TrackingNumber>
                            <IdentificationMethod>MANUAL</IdentificationMethod>
                        </HandoverDetail>
                    </HandoverDetails>
                </HandoverRequest>
                """;
        final HandoverRequest handoverRequest = (HandoverRequest) JAXBContext.newInstance(HandoverRequest.class)
                .createUnmarshaller().unmarshal(new StringReader(xml));

        final ShipmentHandoverRequest command = handoverMapper.map(PROCESS_ID, handoverRequest);

        assertEquals(List.of(
                new HandoverShipment(new TrackingNumber("TRK-001"), new HandoverCode("123456"), HandoverType.SCANNED),
                new HandoverShipment(new TrackingNumber("TRK-002"), null, HandoverType.MANUAL)), command.shipments());
    }

    @Test
    void shouldReturnErrorCodeOfRefusedShipment() {
        final HandoverResponse response = handoverMapper.map(PROCESS_ID, new ShipmentHandoverResponse(List.of(
                new ShipmentHandoverDetail(new TrackingNumber("TRK-001"), null, false, "SCAN_REQUIRED",
                        "Shipment must be scanned at delivery")), false));

        final HandoverResponseDetailType detail =
                response.getHandoverResponseDetails().getHandoverResponseDetail().getFirst();
        assertFalse(detail.isSuccess());
        assertEquals("SCAN_REQUIRED", detail.getErrorCode());
        assertEquals("Shipment must be scanned at delivery", detail.getErrorMessage());
    }

    @Test
    void shouldMapMissingHandoverDetailsToEmptyShipments() {
        final ShipmentHandoverRequest command = handoverMapper.map(PROCESS_ID, new HandoverRequest());

        assertEquals(List.of(), command.shipments());
        assertFalse(command.registeredOffline());
    }

    @Test
    void shouldNotExposeHandoverCodeInToString() {
        final HandoverShipment shipment = new HandoverShipment(new TrackingNumber("TRK-001"), new HandoverCode("123456"), HandoverType.UNKNOWN);

        assertFalse(shipment.toString().contains("123456"));
        assertFalse(new HandoverCode("123456").toString().contains("123456"));
    }

    private static HandoverDetailType detail(final String trackingNumber, final String handoverCode) {
        final HandoverDetailType handoverDetail = new HandoverDetailType();
        handoverDetail.setTrackingNumber(trackingNumber);
        handoverDetail.setHandoverCode(handoverCode);
        return handoverDetail;
    }
}
