package com.warehouse.terminal.application.port.primary;

import java.util.List;

import com.warehouse.commonassets.enumeration.DeviceType;
import com.warehouse.commonassets.identificator.DepartmentCode;
import com.warehouse.commonassets.identificator.DeviceId;
import com.warehouse.commonassets.identificator.UserId;
import com.warehouse.commonassets.identificator.Username;
import com.warehouse.terminal.application.port.primary.command.*;
import com.warehouse.terminal.application.port.primary.result.DeviceCreateResult;
import com.warehouse.terminal.application.port.secondary.DepartmentServicePort;
import com.warehouse.terminal.application.port.secondary.UserServicePort;
import com.warehouse.terminal.application.service.DeviceGenericService;
import com.warehouse.terminal.application.service.UserService;
import com.warehouse.terminal.domain.exception.DepartmentNotFoundException;
import com.warehouse.terminal.domain.exception.UserNotFoundException;
import com.warehouse.terminal.domain.model.Department;
import com.warehouse.terminal.domain.model.Device;
import com.warehouse.terminal.domain.model.DeviceSettings;
import com.warehouse.terminal.domain.model.OwnershipProfile;
import com.warehouse.terminal.domain.model.device.DeviceFactory;
import com.warehouse.terminal.domain.vo.*;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class DevicePortImpl implements DevicePort {

    private static final Logger log = LoggerFactory.getLogger(DevicePortImpl.class);

    private final DeviceGenericService deviceGenericService;

    private final UserService userService;

    private final DepartmentServicePort departmentServicePort;

    private final UserServicePort userServicePort;

    private final DeviceFactory deviceFactory;

    public DevicePortImpl(final DeviceGenericService deviceGenericService,
                          final UserService userService,
                          final DepartmentServicePort departmentServicePort,
                          final UserServicePort userServicePort,
                          final DeviceFactory deviceFactory) {
        this.deviceGenericService = deviceGenericService;
        this.userService = userService;
        this.departmentServicePort = departmentServicePort;
        this.userServicePort = userServicePort;
        this.deviceFactory = deviceFactory;
    }

    @Override
    public DeviceCreateResult create(final DeviceCreateCommand command) {
        logDeviceCreation(command);
        final UserId userId = command.getUserId();
        final DeviceType deviceType = command.getDeviceType();
        final DepartmentCode departmentCode = command.getDepartmentCode();
        final User user = this.userServicePort.findUserById(userId);
        if (user == null) {
            throw new UserNotFoundException(userId.value());
        }
        validateDepartment(departmentCode);
        final DeviceId deviceId = this.deviceGenericService.nextDeviceId(deviceType);
        final DeviceIdentity deviceDeviceIdentity = command.getIdentity();
        final DeviceHardware deviceHardware = command.getHardware();
        final DeviceSoftware deviceSoftware = command.getSoftware();
        final DeviceNetwork deviceNetwork = command.getNetwork();
        final DeviceLocation deviceLocation = command.getLocation();
		final OwnershipProfile ownershipProfile = OwnershipProfile.initializeOwnership("", userId, departmentCode,
                null, user.tenantId());

        final Device device = this.deviceFactory.create(new DeviceDraft(deviceId, deviceType, deviceDeviceIdentity,
                deviceHardware, deviceSoftware, deviceNetwork, deviceLocation, ownershipProfile, command.getScanType(),
                command.getScannerType()));
        this.deviceGenericService.create(device);

        return new DeviceCreateResult(deviceId);
    }

    @Override
    public void changeUserTo(final DeviceUserRequest request) {
        final DeviceId deviceId = request.deviceId();
        final Username username = request.username();
        final User user = this.userService.findByUsername(username);
        if (user == null) {
            throw new UserNotFoundException(username.value());
        }
        this.deviceGenericService.assignUser(deviceId, user.userId());
    }

    @Override
    public void changeVersionTo(final DeviceVersionRequest request) {
        final DeviceId deviceId = request.deviceId();
        final String version = request.version();
        this.deviceGenericService.updateVersion(deviceId, version);
    }

    @Override
    public void updateDevice(final DeviceUpdateCommand request) {
        validateUpdateReferences(request.changes());
        this.deviceGenericService.updateDevice(request);
    }

    @Override
    public void updateSettings(final DeviceSettingsRequest request) {
        this.deviceGenericService.updateSettings(request.getDeviceId(), new DeviceSettings(request.getDeviceId(),
                request.getEnableCrossCourierDelivery(), request.isValidateResponsibleUser(),
                request.isValidateDepartmentCode()));
    }

    @Override
    public List<Device> allDevices() {
        return this.deviceGenericService.findAll();
    }

    @Override
    public List<Device> findDevicesByUserId(final UserId userId) {
        return this.deviceGenericService.findByUserId(userId);
    }

    @Override
    public Device getDevice(final DeviceId deviceId) {
        return this.deviceGenericService.findByDeviceId(deviceId);
    }

    @Override
    public void updateDeviceType(final DeviceTypeUpdateCommand request) {
        this.deviceGenericService.updateDeviceType(request.deviceId(), request.deviceType());
    }

    @Override
    public void updateActiveField(final DeviceActiveUpdateCommand request) {
        this.deviceGenericService.updateActive(request.deviceId(), request.active());
    }

    @Override
    public void updateStatusField(final DeviceStatusUpdateCommand request) {
        this.deviceGenericService.updateStatus(request.deviceId(), request.status());
    }

    @Override
    public void updateIdentityField(final DeviceIdentityUpdateCommand request) {
        this.deviceGenericService.updateIdentity(request.deviceId(), request.identity());
    }

    @Override
    public void updateHardwareField(final DeviceHardwareUpdateCommand request) {
        this.deviceGenericService.updateHardware(request.deviceId(), request.hardware());
    }

    @Override
    public void updateSoftwareField(final DeviceSoftwareUpdateCommand request) {
        this.deviceGenericService.updateSoftware(request.deviceId(), request.software());
    }

    @Override
    public void updateNetworkField(final DeviceNetworkUpdateCommand request) {
        this.deviceGenericService.updateNetwork(request.deviceId(), request.network());
    }

    @Override
    public void updateSecurityField(final DeviceSecurityUpdateCommand request) {
        this.deviceGenericService.updateSecurity(request.deviceId(), request.security());
    }

    @Override
    public void updateLocationField(final DeviceLocationUpdateCommand request) {
        this.deviceGenericService.updateLocation(request.deviceId(), request.location());
    }

    @Override
    public void updateOwnershipField(final DeviceOwnershipUpdateCommand request) {
        validateOwnership(request.ownership());
        this.deviceGenericService.updateOwnership(request.deviceId(), request.ownership());
    }

    @Override
    public void updateVersionField(final DeviceVersionUpdateCommand request) {
        this.deviceGenericService.updateVersionField(request.deviceId(), request.version());
    }

    private void logDeviceCreation(final DeviceCreateCommand request) {
        log.info("Creating device for user {}", request.getUserId());
    }

    private void validateUpdateReferences(final DeviceChanges changes) {
        if (changes.userId() != null) {
            validateUser(changes.userId());
        }
        if (changes.departmentCode() != null) {
            validateDepartment(changes.departmentCode());
        }
        validateOwnership(changes.ownership());
    }

    private void validateUser(final UserId userId) {
        final User user = this.userService.findByUserId(userId);
        if (user == null) {
            throw new UserNotFoundException(userId.value());
        }
    }

    private void validateDepartment(final DepartmentCode departmentCode) {
        final Department department = this.departmentServicePort.getDepartment(departmentCode);
        if (department == null) {
            throw new DepartmentNotFoundException(departmentCode.value());
        }
    }

    private void validateOwnership(final OwnershipProfile ownership) {
        if (ownership != null) {
            if (ownership.userId() != null) {
                validateUser(ownership.userId());
            }
            if (ownership.departmentCode() != null) {
                validateDepartment(ownership.departmentCode());
            }
        }
    }

}
