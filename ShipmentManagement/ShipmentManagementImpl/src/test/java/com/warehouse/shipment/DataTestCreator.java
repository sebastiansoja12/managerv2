package com.warehouse.shipment;

import java.math.BigDecimal;
import com.warehouse.shipment.domain.enumeration.PaymentState;
import com.warehouse.shipment.domain.enumeration.ShipmentSource;

import com.warehouse.commonassets.enumeration.*;
import com.warehouse.commonassets.identificator.ShipmentId;
import com.warehouse.commonassets.identificator.TrackingNumber;
import com.warehouse.commonassets.model.Money;
import com.warehouse.shipment.domain.model.Shipment;
import com.warehouse.shipment.domain.model.ShipmentFixture;
import com.warehouse.shipment.domain.vo.CustomerReference;
import com.warehouse.shipment.domain.vo.Dimensions;
import com.warehouse.shipment.domain.vo.LengthUnit;
import com.warehouse.shipment.domain.vo.Parcel;
import com.warehouse.shipment.domain.vo.Party;
import com.warehouse.shipment.domain.vo.Weight;
import com.warehouse.shipment.domain.vo.WeightUnit;

public class DataTestCreator {

    static ShipmentId shipmentId() {
        return new ShipmentId(1L);
    }

    static Party recipient() {
        return Party.builder()
                .firstName("test")
                .lastName("test")
                .city("test")
                .street("test")
                .postalCode("00-000")
                .telephoneNumber("123")
                .email("test@test.pl")
                .countryCode(CountryCode.DE)
                .build();
    }

    static Party sender() {
        return Party.builder()
                .firstName("updatedTest")
                .lastName("test")
                .city("test")
                .street("test")
                .postalCode("00-000")
                .telephoneNumber("123")
                .email("test@test.pl")
                .countryCode(CountryCode.PL)
                .build();
    }

    static Parcel createParcel() {
        return Parcel.builder()
                .recipient(recipient())
                .sender(sender())
                .shipmentStatus(ShipmentStatus.CREATED)
                .build();
    }

    static Money money() {
        return new Money(new BigDecimal(10L), Currency.PLN);
    }

    static TrackingNumber trackingNumber() {
        return new TrackingNumber("TEST-TRACKING-NUMBER");
    }

    static Shipment shipment() {
        return shipment(null, false);
    }

    static Shipment shipment(final ShipmentId relatedShipmentId) {
        return shipment(relatedShipmentId, false);
    }

    static Shipment lockedShipment() {
        return shipment(null, true);
    }

    static Shipment shipment(final ShipmentId relatedShipmentId, final Boolean locked) {
        return ShipmentFixture.builder()
                .shipmentId(shipmentId())
                .sender(sender())
                .recipient(recipient())
                .shipmentRelatedId(relatedShipmentId)
                .price(money())
                .locked(locked)
                .shipmentPriority(ShipmentPriority.MEDIUM)
                .trackingNumber(trackingNumber())
                .build();
    }

    static Shipment shipmentWithParcelDetails() {
        return ShipmentFixture.builder()
                .shipmentId(shipmentId())
                .sender(sender())
                .recipient(recipient())
                .price(money())
                .shipmentPriority(ShipmentPriority.MEDIUM)
                .trackingNumber(trackingNumber())
                .dimensions(new Dimensions(new BigDecimal("40"), new BigDecimal("30"), new BigDecimal("20"),
                        LengthUnit.CM))
                .weight(new Weight(new BigDecimal("5.5"), WeightUnit.KG))
                .customerReference(new CustomerReference("ORDER-2026-12345"))
                .contentDescription("Electronics")
                .declaredValue(new Money(new BigDecimal("2500.00"), Currency.PLN))
                .build();
    }

}
