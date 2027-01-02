package com.warehouse.terminal.domain.vo;

import java.util.List;

public record Response(
        String terminalId,
        String version,
        Long userId,
        List<ProcessReturn> processReturns,
        List<RouteProcess> routeProcesses
) {

    public Response(final DeviceInformation deviceInformation,
                    final List<ProcessReturn> processReturns,
                    final List<RouteProcess> routeProcesses) {
        this(deviceInformation.deviceId(), deviceInformation.version(), deviceInformation.userId(), processReturns,
                routeProcesses);
    }
}
