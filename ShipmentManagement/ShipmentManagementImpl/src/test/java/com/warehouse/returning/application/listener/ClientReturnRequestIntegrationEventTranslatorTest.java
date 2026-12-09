package com.warehouse.returning.application.listener;

import static org.assertj.core.api.Assertions.assertThat;

import java.time.Instant;

import org.junit.jupiter.api.Test;

import com.warehouse.commonassets.enumeration.ShipmentStatus;
import com.warehouse.commonassets.identificator.DepartmentId;
import com.warehouse.commonassets.identificator.OperatorId;
import com.warehouse.commonassets.identificator.ShipmentId;
import com.warehouse.commonassets.identificator.TrackingNumber;
import com.warehouse.returning.api.event.ClientReturnCreatedIntegrationEvent;
import com.warehouse.returning.api.event.ReturnRequestCodeIssuedIntegrationEvent;
import com.warehouse.returning.domain.event.ClientReturnRegistered;
import com.warehouse.returning.domain.event.ReturnRequestCodeIssued;
import com.warehouse.returning.domain.vo.ReturnRequestCodeId;
import com.warehouse.returning.domain.vo.ReturnRequestCodeState;
import com.warehouse.returning.domain.vo.ReturnRequestCodeValue;
import com.warehouse.returning.domain.vo.ReturnRequestShipment;
import com.warehouse.returning.domain.vo.ReturnToken;

class ClientReturnRequestIntegrationEventTranslatorTest {

    private static final Instant NOW = Instant.parse("2026-12-09T10:00:00Z");
    private static final ReturnRequestShipment SHIPMENT = new ReturnRequestShipment(new ShipmentId(5L),
            new TrackingNumber("MGR-RET-1"), ShipmentStatus.DELIVERY, "jan@x.pl", "Jan", "PL", new DepartmentId(3L));

    private final ClientReturnRequestIntegrationEventTranslator translator =
            new ClientReturnRequestIntegrationEventTranslator();

    @Test
    void shouldTranslateIssuedCodeWithItsValidity() {
        final ReturnRequestCodeState code = new ReturnRequestCodeState(ReturnRequestCodeId.random(),
                new ShipmentId(5L), new OperatorId(7L), new ReturnRequestCodeValue("012345"), "jan@x.pl", NOW,
                NOW.plusSeconds(15 * 60), 0, null);

        assertThat(translator.translate(new ReturnRequestCodeIssued(SHIPMENT, code, NOW)))
                .isEqualTo(new ReturnRequestCodeIssuedIntegrationEvent(new ShipmentId(5L), "MGR-RET-1", "012345",
                        15, "jan@x.pl", "Jan", "PL"));
    }

    @Test
    void shouldTranslateRegisteredReturn() {
        assertThat(translator.translate(new ClientReturnRegistered(SHIPMENT, new TrackingNumber("MGR-RET-2"),
                new ReturnToken("ABC123"), NOW)))
                .isEqualTo(new ClientReturnCreatedIntegrationEvent(new ShipmentId(5L), "MGR-RET-1", "MGR-RET-2",
                        "ABC123", "jan@x.pl", "Jan", "PL"));
    }
}
