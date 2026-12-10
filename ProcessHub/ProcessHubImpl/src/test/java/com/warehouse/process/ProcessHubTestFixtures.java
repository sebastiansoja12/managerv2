package com.warehouse.process;

import java.time.Clock;
import java.time.Instant;
import java.time.ZoneOffset;
import java.util.UUID;

import com.warehouse.commonassets.enumeration.DeviceType;
import com.warehouse.commonassets.enumeration.DeviceUserType;
import com.warehouse.commonassets.enumeration.ProcessStatus;
import com.warehouse.commonassets.enumeration.ProcessType;
import com.warehouse.commonassets.enumeration.ServiceType;
import com.warehouse.commonassets.identificator.DepartmentCode;
import com.warehouse.commonassets.identificator.DeviceId;
import com.warehouse.commonassets.identificator.ProcessId;
import com.warehouse.commonassets.identificator.ShipmentId;
import com.warehouse.commonassets.identificator.UserId;
import com.warehouse.process.domain.model.DeviceInformation;
import com.warehouse.process.domain.model.ProcessLog;
import com.warehouse.process.domain.model.ProcessLogFactory;
import com.warehouse.process.domain.vo.ShipmentRejected;
import com.warehouse.process.domain.vo.ShipmentUpdated;

public final class ProcessHubTestFixtures {

    public static final Instant CREATED_AT = Instant.parse("2026-12-08T10:00:00Z");
    public static final UserId USER_ID = new UserId(100L);

    private ProcessHubTestFixtures() {
    }

    public static Clock clock() {
        return Clock.fixed(CREATED_AT, ZoneOffset.UTC);
    }

    public static DeviceInformation deviceInformation(final UserId userId) {
        return new DeviceInformation(new DeviceId("TL:test-device-01"), new DepartmentCode("KT1"), userId,
                DeviceType.TERMINAL, DeviceUserType.OPERATOR, "1.0.0");
    }

    public static ProcessLog processLog() {
        return processLog(USER_ID);
    }

    public static ProcessLog processLog(final UserId userId) {
        return new ProcessLogFactory(clock()).initialize("initial-request", deviceInformation(userId));
    }

    public static ProcessLog finishedProcessLog() {
        final ProcessLog processLog = processLog();
        processLog.registerShipmentRejection(shipmentRejected("reject-request", "reject-response", null), new UserId(7L), CREATED_AT);
        processLog.finish(ProcessStatus.SUCCESS, null, CREATED_AT.plusSeconds(1));
        return processLog;
    }

    public static ShipmentRejected shipmentRejected(final String request, final String response,
                                                    final String faultDescription) {
        return new ShipmentRejected(ServiceType.DELIVERY_OPERATION, ProcessType.REJECT, request, response, faultDescription);
    }

    public static ShipmentUpdated shipmentUpdated(final String request, final String response) {
        return new ShipmentUpdated(new ShipmentId(1L), new DeviceId("TL:test-device-01"), USER_ID,
                new DepartmentCode("KT1"), ServiceType.SHIPMENT_MANAGEMENT, ProcessType.REDIRECT, "SHIPMENT", "ROUTE",
                request, response);
    }

    public static ProcessId randomProcessId() {
        return new ProcessId(UUID.randomUUID());
    }
}
