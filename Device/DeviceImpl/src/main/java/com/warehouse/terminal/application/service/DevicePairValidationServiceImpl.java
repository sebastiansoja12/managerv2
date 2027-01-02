package com.warehouse.terminal.application.service;

import java.util.Objects;

import com.warehouse.commonassets.identificator.UserId;
import com.warehouse.commonassets.identificator.Username;
import com.warehouse.terminal.domain.enumeration.DeviceStatus;
import com.warehouse.terminal.domain.exception.DeviceAccessException;
import com.warehouse.terminal.domain.model.Device;

public class DevicePairValidationServiceImpl implements DevicePairValidationService {

    private final UserService userService;

    public DevicePairValidationServiceImpl(final UserService userService) {
        this.userService = userService;
    }

    @Override
    public void validateOperator(final Device device, final UserId userId) {
        if (!DeviceStatus.ACTIVE.equals(device.status())) {
            throw DeviceAccessException.deviceNotActive();
        }
        if (device.ownership() != null && device.ownership().isShared()) {
            if (!Boolean.TRUE.equals(this.userService.existsByUserIdAndDepartmentCode(userId,
                    device.departmentCode()))) {
                throw DeviceAccessException.userOutsideDeviceDepartment();
            }
            return;
        }
        if (!Objects.equals(device.userId(), userId)) {
            throw DeviceAccessException.deviceNotAssignedToUser();
        }
    }

    @Override
    public boolean userExists(final Username username) {
        return this.userService.existsByUsername(username);
    }
}
