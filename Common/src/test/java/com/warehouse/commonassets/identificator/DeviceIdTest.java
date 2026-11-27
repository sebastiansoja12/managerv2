package com.warehouse.commonassets.identificator;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import org.junit.jupiter.api.Test;

import com.warehouse.commonassets.enumeration.DeviceType;

class DeviceIdTest {

    @Test
    void shouldParseDeviceIdWithKnownTypePrefix() {
        final DeviceId deviceId = DeviceId.parse("SC:1234");

        assertEquals(DeviceType.SCANNER, deviceId.type());
    }

    @Test
    void shouldRejectDeviceIdWithoutKnownTypePrefix() {
        assertThrows(IllegalArgumentException.class, () -> DeviceId.parse("999999991"));
    }

    @Test
    void shouldRejectBlankDeviceId() {
        assertThrows(IllegalArgumentException.class, () -> DeviceId.parse(" "));
    }
}
