package com.warehouse.terminal;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import java.util.Optional;

import org.junit.jupiter.api.Test;

import com.warehouse.terminal.domain.model.DevicePair;
import com.warehouse.terminal.infrastructure.adapter.secondary.DevicePairReadRepository;
import com.warehouse.terminal.infrastructure.adapter.secondary.DevicePairRepositoryImpl;
import com.warehouse.terminal.infrastructure.adapter.secondary.mapper.EntityToModelMapper;

class DevicePairRepositoryImplTest {

    private final DevicePairReadRepository devicePairReadRepository = mock(DevicePairReadRepository.class);

    private final DevicePairRepositoryImpl devicePairRepository = new DevicePairRepositoryImpl(
            devicePairReadRepository, mock(EntityToModelMapper.class));

    @Test
    void shouldReturnNotPairedWhenDeviceHasNoRow() {
        when(devicePairReadRepository.findByDeviceId(DeviceAccessFixture.DEVICE_ID)).thenReturn(Optional.empty());

        final DevicePair devicePair = devicePairRepository.findDevicePairByDeviceId(DeviceAccessFixture.DEVICE_ID);

        assertFalse(devicePair.isPaired());
    }
}
