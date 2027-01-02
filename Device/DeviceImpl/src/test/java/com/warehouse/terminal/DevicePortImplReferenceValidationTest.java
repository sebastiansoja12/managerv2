package com.warehouse.terminal;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.util.Optional;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import com.warehouse.commonassets.enumeration.DeviceType;
import com.warehouse.commonassets.exception.ProblemCode;
import com.warehouse.commonassets.identificator.DepartmentCode;
import com.warehouse.commonassets.identificator.UserId;
import com.warehouse.commonassets.identificator.Username;
import com.warehouse.eventoutbox.application.port.secondary.DomainEventPublisher;
import com.warehouse.terminal.application.port.primary.DevicePortImpl;
import com.warehouse.terminal.application.port.primary.command.DeviceOwnershipUpdateCommand;
import com.warehouse.terminal.application.port.primary.command.DeviceUpdateCommand;
import com.warehouse.terminal.application.port.secondary.DepartmentServicePort;
import com.warehouse.terminal.application.port.secondary.DeviceGenericRepository;
import com.warehouse.terminal.application.port.secondary.DeviceSettingsRepository;
import com.warehouse.terminal.application.port.secondary.UserRepository;
import com.warehouse.terminal.application.port.secondary.UserServicePort;
import com.warehouse.terminal.application.service.DeviceGenericServiceImpl;
import com.warehouse.terminal.application.service.UserServiceImpl;
import com.warehouse.terminal.domain.exception.DepartmentNotFoundException;
import com.warehouse.terminal.domain.exception.UserNotFoundException;
import com.warehouse.terminal.domain.model.Device;
import com.warehouse.terminal.domain.model.OwnershipProfile;
import com.warehouse.terminal.domain.model.device.DeviceFactory;
import com.warehouse.terminal.domain.vo.DeviceChanges;
import com.warehouse.terminal.domain.vo.DeviceDraft;
import com.warehouse.terminal.domain.vo.User;

class DevicePortImplReferenceValidationTest {

    private static final DepartmentCode MISSING_DEPARTMENT_CODE = new DepartmentCode("KT9");

    private final DeviceGenericRepository deviceRepository = mock(DeviceGenericRepository.class);

    private final DeviceSettingsRepository deviceSettingsRepository = mock(DeviceSettingsRepository.class);

    private final DomainEventPublisher domainEventPublisher = mock(DomainEventPublisher.class);

    private final UserRepository userRepository = mock(UserRepository.class);

    private final DepartmentServicePort departmentServicePort = mock(DepartmentServicePort.class);

    private final UserServicePort userServicePort = mock(UserServicePort.class);

    private final DevicePortImpl devicePort = new DevicePortImpl(
            new DeviceGenericServiceImpl(deviceRepository, deviceSettingsRepository, domainEventPublisher),
            new UserServiceImpl(userRepository), departmentServicePort, userServicePort, new DeviceFactory());

    @BeforeEach
    void setUp() {
        final Device device = new DeviceFactory().create(new DeviceDraft(DeviceAccessFixture.DEVICE_ID,
                DeviceType.TERMINAL, null, null, null, null, null,
                OwnershipProfile.initializeOwnership("", DeviceAccessFixture.OWNER_ID,
                        DeviceAccessFixture.DEPARTMENT_CODE, null, DeviceAccessFixture.TENANT_ID), null, null));
        when(deviceRepository.findById(DeviceAccessFixture.DEVICE_ID)).thenReturn(Optional.of(device));
    }

    @Test
    void shouldThrowNotFoundWhenUpdateDeviceDepartmentDoesNotExist() {
        final DeviceUpdateCommand request = updateCommand(null, MISSING_DEPARTMENT_CODE);

        final DepartmentNotFoundException exception = assertThrows(DepartmentNotFoundException.class,
                () -> devicePort.updateDevice(request));

        assertEquals(404, exception.getStatus());
        assertEquals(ProblemCode.DEPARTMENT_NOT_FOUND, exception.getCode());
        assertEquals("Department KT9 not found", exception.getDetail());
        assertNothingChanged();
    }

    @Test
    void shouldThrowNotFoundWhenUpdateOwnershipDepartmentDoesNotExist() {
        final OwnershipProfile ownership = OwnershipProfile.initializeOwnership("OPERATOR",
                DeviceAccessFixture.OTHER_USER_ID, MISSING_DEPARTMENT_CODE, null, DeviceAccessFixture.TENANT_ID);
        when(userRepository.findById(DeviceAccessFixture.OTHER_USER_ID)).thenReturn(new User(
                DeviceAccessFixture.OTHER_USER_ID, MISSING_DEPARTMENT_CODE, new Username("john.doe"),
                DeviceAccessFixture.TENANT_ID));
        final DeviceOwnershipUpdateCommand request = new DeviceOwnershipUpdateCommand(DeviceAccessFixture.DEVICE_ID,
                ownership);

        final DepartmentNotFoundException exception = assertThrows(DepartmentNotFoundException.class,
                () -> devicePort.updateOwnershipField(request));

        assertEquals(404, exception.getStatus());
        assertEquals(ProblemCode.DEPARTMENT_NOT_FOUND, exception.getCode());
        assertNothingChanged();
    }

    @Test
    void shouldNameMissingUserByItsValue() {
        final DeviceUpdateCommand request = updateCommand(new UserId(5L), null);

        final UserNotFoundException exception = assertThrows(UserNotFoundException.class,
                () -> devicePort.updateDevice(request));

        assertEquals("User 5 not found", exception.getDetail());
        assertNothingChanged();
    }

    private DeviceUpdateCommand updateCommand(final UserId userId, final DepartmentCode departmentCode) {
        return new DeviceUpdateCommand(DeviceAccessFixture.DEVICE_ID, new DeviceChanges(null, null, null, null, null,
                null, null, null, null, null, userId, departmentCode, null));
    }

    private void assertNothingChanged() {
        verify(deviceRepository, never()).create(any());
        verify(deviceRepository, never()).update(any());
        verify(domainEventPublisher, never()).publish(any());
    }
}
