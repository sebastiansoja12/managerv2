package com.warehouse.shipment;

import static com.warehouse.shipment.DataTestCreator.lockedShipment;
import static com.warehouse.shipment.DataTestCreator.shipment;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

import com.warehouse.shipment.domain.helper.Result;
import com.warehouse.shipment.domain.service.ShipmentStateValidatorServiceImpl;

class ShipmentStateValidatorServiceImplTest {

    @Test
    void shouldReturnSuccessWhenShipmentIsNotLocked() {
        final ShipmentStateValidatorServiceImpl service = new ShipmentStateValidatorServiceImpl();

        final Result<Void, String> result = service.validateShipmentState(shipment());

        assertTrue(result.isSuccess());
    }

    @Test
    void shouldFailWhenShipmentIsLocked() {
        final ShipmentStateValidatorServiceImpl service = new ShipmentStateValidatorServiceImpl();

        final Result<Void, String> result = service.validateShipmentState(lockedShipment());

        assertTrue(result.isFailure());
        assertEquals("Cannot change shipment type when it is locked", result.getFailure());
    }
}
