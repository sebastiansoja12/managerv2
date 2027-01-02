package com.warehouse.terminal;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.util.Optional;

import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;

import com.warehouse.terminal.domain.model.DeviceSettings;
import com.warehouse.terminal.infrastructure.adapter.secondary.DeviceSettingsReadRepository;
import com.warehouse.terminal.infrastructure.adapter.secondary.DeviceSettingsRepositoryImpl;
import com.warehouse.terminal.infrastructure.adapter.secondary.entity.DeviceSettingsEntity;
import com.warehouse.terminal.infrastructure.adapter.secondary.mapper.EntityToModelMapper;

class DeviceSettingsRepositoryImplTest {

    private final DeviceSettingsReadRepository readRepository = mock(DeviceSettingsReadRepository.class);

    private final DeviceSettingsRepositoryImpl repository = new DeviceSettingsRepositoryImpl(readRepository,
            new EntityToModelMapper());

    @Test
    void shouldUpdateExistingSettingsRowUnderItsId() {
        final DeviceSettingsEntity existing = new DeviceSettingsEntity("settings-1", DeviceAccessFixture.DEVICE_ID,
                false, false, false);
        when(readRepository.findByDeviceId(DeviceAccessFixture.DEVICE_ID)).thenReturn(Optional.of(existing));
        final ArgumentCaptor<DeviceSettingsEntity> saved = ArgumentCaptor.forClass(DeviceSettingsEntity.class);

        repository.saveOrUpdate(new DeviceSettings(DeviceAccessFixture.DEVICE_ID, true, true, false));

        verify(readRepository).save(saved.capture());
        assertEquals("settings-1", saved.getValue().getDeviceSettingsId());
        assertEquals(DeviceAccessFixture.DEVICE_ID, saved.getValue().getDeviceId());
        assertEquals(true, saved.getValue().getCrossCourierDelivery());
    }

    @Test
    void shouldCreateSettingsRowWhenItIsMissing() {
        when(readRepository.findByDeviceId(DeviceAccessFixture.DEVICE_ID)).thenReturn(Optional.empty());
        final ArgumentCaptor<DeviceSettingsEntity> saved = ArgumentCaptor.forClass(DeviceSettingsEntity.class);

        repository.saveOrUpdate(new DeviceSettings(DeviceAccessFixture.DEVICE_ID, true, true, false));

        verify(readRepository).save(saved.capture());
        assertNotNull(saved.getValue().getDeviceSettingsId());
        assertEquals(DeviceAccessFixture.DEVICE_ID, saved.getValue().getDeviceId());
        assertEquals(true, saved.getValue().getCrossCourierDelivery());
    }

    @Test
    void shouldReadSavedSettingsBackUnchanged() {
        when(readRepository.findByDeviceId(DeviceAccessFixture.DEVICE_ID)).thenReturn(Optional.empty());
        final ArgumentCaptor<DeviceSettingsEntity> saved = ArgumentCaptor.forClass(DeviceSettingsEntity.class);
        repository.saveOrUpdate(new DeviceSettings(DeviceAccessFixture.DEVICE_ID, false, true, false));
        verify(readRepository).save(saved.capture());
        when(readRepository.findByDeviceId(DeviceAccessFixture.DEVICE_ID)).thenReturn(Optional.of(saved.getValue()));

        final DeviceSettings restored = repository.getDeviceSettings(DeviceAccessFixture.DEVICE_ID);

        assertEquals(false, restored.crossCourierDelivery());
        assertEquals(true, restored.validateResponsibleUser());
        assertEquals(false, restored.validateDepartmentCode());
    }
}
