package com.warehouse.terminal.domain.model.device;

import com.warehouse.terminal.domain.model.Device;
import com.warehouse.terminal.domain.vo.DeviceDraft;

public class DeviceFactory {

    public Device create(final DeviceDraft draft) {
        return switch (draft.deviceType()) {
            case TERMINAL -> new Terminal(draft.deviceId(), draft.identity(), draft.hardware(), draft.software(),
                    draft.network(), draft.location(), draft.ownership());
            case SCANNER -> new Scanner(draft.deviceId(), draft.identity(), draft.hardware(), draft.network(),
                    draft.ownership(), draft.scanType(), draft.scannerType());
            default -> new Mobile(draft.deviceId(), draft.identity(), draft.hardware(), draft.software(),
                    draft.network(), draft.location(), draft.ownership());
        };
    }
}
