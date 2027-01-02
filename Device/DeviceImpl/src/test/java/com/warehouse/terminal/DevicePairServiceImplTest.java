package com.warehouse.terminal;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;

import java.time.Duration;

import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;

import com.warehouse.terminal.application.port.secondary.DevicePairRepository;
import com.warehouse.terminal.application.service.DevicePairServiceImpl;
import com.warehouse.terminal.domain.enumeration.DeviceAssignmentMode;
import com.warehouse.terminal.domain.enumeration.DeviceStatus;
import com.warehouse.terminal.domain.model.DevicePair;
import com.warehouse.terminal.domain.model.DevicePairFactory;
import com.warehouse.terminal.domain.service.DevicePairKeyService;
import com.warehouse.terminal.domain.vo.IssuedDevicePairKey;

class DevicePairServiceImplTest {

    private final DevicePairRepository devicePairRepository = mock(DevicePairRepository.class);

    private final DevicePairServiceImpl devicePairService = new DevicePairServiceImpl(devicePairRepository,
            new DevicePairKeyService("pair-key-secret"), new DevicePairFactory(), Duration.ofDays(180),
            Duration.ofHours(12));

    @Test
    void shouldSaveNewPairWithHashOfKeyWhenDeviceHasNoPair() {
        final ArgumentCaptor<DevicePair> saved = ArgumentCaptor.forClass(DevicePair.class);

        final IssuedDevicePairKey issued = devicePairService.activateDevice(
                DeviceAccessFixture.device(DeviceStatus.ACTIVE, DeviceAssignmentMode.PERSONAL));

        verify(devicePairRepository).save(saved.capture());
        assertTrue(saved.getValue().isPaired());
        assertTrue(saved.getValue().devicePairId().value() > 0);
        assertEquals(DeviceAccessFixture.DEVICE_ID, saved.getValue().deviceId());
        assertTrue(issued.pairKey().hash().equals(saved.getValue().pairKey()));
        assertFalse(issued.pairKey().value().equals(saved.getValue().pairKey()));
    }
}
