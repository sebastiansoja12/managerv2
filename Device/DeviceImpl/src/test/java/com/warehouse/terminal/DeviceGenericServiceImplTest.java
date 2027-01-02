package com.warehouse.terminal;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.isA;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.inOrder;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.util.Optional;

import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.mockito.InOrder;
import org.springframework.context.annotation.AnnotationConfigApplicationContext;

import com.warehouse.commonassets.enumeration.DeviceType;
import com.warehouse.eventoutbox.application.port.secondary.DomainEventPublisher;
import com.warehouse.eventoutbox.infrastructure.adapter.secondary.SpringDomainEventPublisher;
import com.warehouse.terminal.application.listener.DomainDeviceListener;
import com.warehouse.terminal.application.port.primary.command.DeviceUpdateCommand;
import com.warehouse.terminal.application.port.secondary.DeviceGenericRepository;
import com.warehouse.terminal.application.port.secondary.DeviceSettingsRepository;
import com.warehouse.terminal.application.port.secondary.DeviceVersionRepository;
import com.warehouse.terminal.application.service.DeviceGenericServiceImpl;
import com.warehouse.terminal.application.service.DeviceVersionService;
import com.warehouse.terminal.application.service.DeviceVersionServiceImpl;
import com.warehouse.terminal.domain.enumeration.DeviceStatus;
import com.warehouse.terminal.domain.event.DeviceCreated;
import com.warehouse.terminal.domain.event.DeviceStatusChanged;
import com.warehouse.terminal.domain.event.DeviceUpdated;
import com.warehouse.terminal.domain.event.DeviceUserChanged;
import com.warehouse.terminal.domain.model.Device;
import com.warehouse.terminal.domain.model.DeviceVersion;
import com.warehouse.terminal.domain.model.OwnershipProfile;
import com.warehouse.terminal.domain.model.device.DeviceFactory;
import com.warehouse.terminal.domain.vo.DeviceChanges;
import com.warehouse.terminal.domain.vo.DeviceDraft;
import com.warehouse.terminal.domain.vo.DeviceSoftware;

class DeviceGenericServiceImplTest {

    private final DeviceGenericRepository deviceRepository = mock(DeviceGenericRepository.class);

    private final DeviceSettingsRepository deviceSettingsRepository = mock(DeviceSettingsRepository.class);

    private final DomainEventPublisher domainEventPublisher = mock(DomainEventPublisher.class);

    private final DeviceGenericServiceImpl service = new DeviceGenericServiceImpl(deviceRepository,
            deviceSettingsRepository, domainEventPublisher);

    @Test
    void shouldPublishDeviceCreatedAfterSaving() {
        final Device device = terminal();

        service.create(device);

        final InOrder order = inOrder(deviceRepository, domainEventPublisher);
        order.verify(deviceRepository).create(device);
        order.verify(domainEventPublisher).publish(isA(DeviceCreated.class));
    }

    @Test
    void shouldNotPublishWhenSavingFails() {
        final Device device = terminal();
        doThrow(new IllegalStateException()).when(deviceRepository).create(device);

        assertThrows(IllegalStateException.class, () -> service.create(device));

        verify(domainEventPublisher, never()).publish(any());
    }

    @Test
    void shouldStoreVersionOfCreatedDevice() {
        final DeviceVersionRepository deviceVersionRepository = mock(DeviceVersionRepository.class);
        final ArgumentCaptor<DeviceVersion> saved = ArgumentCaptor.forClass(DeviceVersion.class);
        try (AnnotationConfigApplicationContext context = new AnnotationConfigApplicationContext()) {
            context.registerBean(DeviceVersionService.class,
                    () -> new DeviceVersionServiceImpl(deviceVersionRepository));
            context.register(DomainDeviceListener.class);
            context.refresh();

            new DeviceGenericServiceImpl(deviceRepository, deviceSettingsRepository,
                    new SpringDomainEventPublisher(context)).create(terminal());
        }

        verify(deviceVersionRepository).saveOrUpdate(saved.capture());
        assertEquals("2.4.1", saved.getValue().version());
        assertEquals(DeviceAccessFixture.DEVICE_ID, saved.getValue().deviceId());
        assertEquals(DeviceType.TERMINAL, saved.getValue().deviceType());
    }

    @Test
    void shouldPublishDeviceUpdatedAfterSavingChanges() {
        final Device device = ownedTerminal();
        when(deviceRepository.findById(DeviceAccessFixture.DEVICE_ID)).thenReturn(Optional.of(device));

        service.updateDevice(updateCommand());

        final InOrder order = inOrder(deviceRepository, domainEventPublisher);
        order.verify(deviceRepository).update(device);
        order.verify(domainEventPublisher).publish(isA(DeviceUpdated.class));
        assertEquals(DeviceStatus.BLOCKED, device.status());
    }

    @Test
    void shouldNotPublishDeviceUpdatedWhenDeviceDoesNotExist() {
        service.updateDevice(updateCommand());

        verify(deviceRepository, never()).update(any());
        verify(domainEventPublisher, never()).publish(any());
    }

    @Test
    void shouldPublishDeviceStatusChangedAfterSaving() {
        final Device device = ownedTerminal();
        when(deviceRepository.findById(DeviceAccessFixture.DEVICE_ID)).thenReturn(Optional.of(device));

        service.updateStatus(DeviceAccessFixture.DEVICE_ID, DeviceStatus.LOST);

        final InOrder order = inOrder(deviceRepository, domainEventPublisher);
        order.verify(deviceRepository).update(device);
        order.verify(domainEventPublisher).publish(isA(DeviceStatusChanged.class));
    }

    @Test
    void shouldNotPublishDeviceStatusChangedWhenDeviceDoesNotExist() {
        service.updateStatus(DeviceAccessFixture.DEVICE_ID, DeviceStatus.LOST);

        verify(deviceRepository, never()).update(any());
        verify(domainEventPublisher, never()).publish(any());
    }

    @Test
    void shouldPublishDeviceUserChangedAfterSaving() {
        final Device device = ownedTerminal();
        when(deviceRepository.findById(DeviceAccessFixture.DEVICE_ID)).thenReturn(Optional.of(device));

        service.assignUser(DeviceAccessFixture.DEVICE_ID, DeviceAccessFixture.OTHER_USER_ID);

        final InOrder order = inOrder(deviceRepository, domainEventPublisher);
        order.verify(deviceRepository).update(device);
        order.verify(domainEventPublisher).publish(isA(DeviceUserChanged.class));
    }

    @Test
    void shouldNotPublishDeviceUserChangedWhenDeviceDoesNotExist() {
        service.assignUser(DeviceAccessFixture.DEVICE_ID, DeviceAccessFixture.OTHER_USER_ID);

        verify(deviceRepository, never()).update(any());
        verify(domainEventPublisher, never()).publish(any());
    }

    private DeviceUpdateCommand updateCommand() {
        return new DeviceUpdateCommand(DeviceAccessFixture.DEVICE_ID, new DeviceChanges(null, null,
                DeviceStatus.BLOCKED, null, null, null, null, null, null, null, null, null, null));
    }

    private Device ownedTerminal() {
        return new DeviceFactory().create(new DeviceDraft(DeviceAccessFixture.DEVICE_ID, DeviceType.TERMINAL, null,
                null, new DeviceSoftware("2.4.1", null, null, null, null, null, null, null, null, null), null, null,
                OwnershipProfile.initializeOwnership("", DeviceAccessFixture.OWNER_ID,
                        DeviceAccessFixture.DEPARTMENT_CODE, null, DeviceAccessFixture.TENANT_ID), null, null));
    }

    private Device terminal() {
        return new DeviceFactory().create(new DeviceDraft(DeviceAccessFixture.DEVICE_ID, DeviceType.TERMINAL, null,
                null, new DeviceSoftware("2.4.1", null, null, null, null, null, null, null, null, null), null, null,
                null, null, null));
    }
}
