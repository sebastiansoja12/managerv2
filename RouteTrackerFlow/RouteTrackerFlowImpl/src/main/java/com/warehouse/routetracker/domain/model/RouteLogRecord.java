package com.warehouse.routetracker.domain.model;

import com.warehouse.routetracker.domain.vo.identifier.DepartmentId;
import com.warehouse.routetracker.domain.vo.identifier.SupplierId;
import com.warehouse.routetracker.domain.vo.identifier.UserId;
import com.warehouse.routetracker.domain.enumeration.ShipmentStatus;
import com.warehouse.routetracker.domain.enumeration.ProcessType;
import com.warehouse.routetracker.domain.vo.Error;
import com.warehouse.routetracker.domain.vo.TerminalId;
import com.warehouse.routetracker.infrastructure.adapter.primary.api.ShipmentId;

import java.util.UUID;
import java.util.Objects;

public class RouteLogRecord {
    private UUID id;
    private ShipmentId shipmentId;
    private RouteLogRecordDetails routeLogRecordDetails;
    private String returnCode;
    private String faultDescription;

    public RouteLogRecord() {
    }

    public RouteLogRecord(final UUID id,
                          final ShipmentId shipmentId,
                          final RouteLogRecordDetails routeLogRecordDetails,
                          final String returnCode,
                          final String faultDescription) {
        this.id = id;
        this.shipmentId = shipmentId;
        this.routeLogRecordDetails = routeLogRecordDetails;
        this.returnCode = returnCode;
        this.faultDescription = faultDescription;
    }

    public RouteLogRecordDetails getRouteLogRecordDetails() {
        if (routeLogRecordDetails == null) {
            routeLogRecordDetails = new RouteLogRecordDetails();
        }
        return routeLogRecordDetails;
    }

    public void saveErrorReturnCode(final Error error) {
        this.returnCode = error.getValue();
    }

    public void saveFaultDescription(final String faultDescription) {
        this.faultDescription = faultDescription;
    }

    public void createShipmentEvent(final ShipmentStatusStateChangeCommand command) {
        final boolean alreadyProcessed = getRouteLogRecordDetails().getRouteLogRecordDetailSet().stream()
                .anyMatch(detail -> Objects.equals(detail.getDescription(), command.eventType())
                        && detail.getShipmentStatus() == command.shipmentStatus()
                        && Objects.equals(detail.getTimestamp(), command.changedAt()));
        if (alreadyProcessed) {
            return;
        }
        getRouteLogRecordDetails()
                .getRouteLogRecordDetailSet().add(RouteLogRecordDetail.builder()
                .shipmentStatus(command.shipmentStatus())
                .processType(determineProcessType(command.shipmentStatus()))
                .description(command.eventType())
                .timestamp(command.changedAt())
                .tenantId(command.tenantId())
                .departmentId(command.departmentId())
                .userId(command.userId())
                .build());
    }

    public void saveTerminalId(final ProcessType processType, final TerminalId terminalId) {
        final RouteLogRecordDetail routeLogRecordDetail = getRouteLogRecordDetails()
                .getRouteLogRecordDetail(processType);
        routeLogRecordDetail.saveTerminalId(terminalId);
    }

    public void saveDeviceVersion(final ProcessType processType, final String version) {
        final RouteLogRecordDetail routeLogRecordDetail = getRouteLogRecordDetails()
                .getRouteLogRecordDetail(processType);
        routeLogRecordDetail.saveZebraVersionInformation(version);
    }

    public void saveUserId(final ProcessType processType, final UserId userId) {
        final RouteLogRecordDetail routeLogRecordDetail = getRouteLogRecordDetails()
                .getRouteLogRecordDetail(processType);
        routeLogRecordDetail.saveUserId(userId);
    }

    public void saveDepartmentId(final ProcessType processType, final DepartmentId departmentId) {
        final RouteLogRecordDetail routeLogRecordDetail = getRouteLogRecordDetails()
                .getRouteLogRecordDetail(processType);
        routeLogRecordDetail.saveDepartmentId(departmentId);
    }

    public void saveDescription(final ProcessType processType, final String description) {
        final RouteLogRecordDetail routeLogRecordDetail = getRouteLogRecordDetails()
                .getRouteLogRecordDetail(processType);
        routeLogRecordDetail.saveDescription(description);
    }

    public void saveSupplierId(final ProcessType processType, final SupplierId supplierId) {
        final RouteLogRecordDetail routeLogRecordDetail = getRouteLogRecordDetails()
                .getRouteLogRecordDetail(processType);
        routeLogRecordDetail.saveSupplierId(supplierId);
    }

    public void updateShipmentStatus(final ProcessType processType, final ShipmentStatus shipmentStatus) {
        final RouteLogRecordDetail routeLogRecordDetail = getRouteLogRecordDetails()
                .getRouteLogRecordDetail(processType);
        routeLogRecordDetail.saveShipmentStatus(shipmentStatus);
    }

    public void updateRequest(final ProcessType processType, final String request) {
        final RouteLogRecordDetail routeLogRecordDetail = getRouteLogRecordDetails()
                .getRouteLogRecordDetail(processType);

        routeLogRecordDetail.updateRequest(request);
    }

    public void updateDeviceInformation(final DeviceInformationRequest request) {
        final RouteLogRecordDetail routeLogRecordDetail = getRouteLogRecordDetails()
                .getRouteLogRecordDetail(request.getProcessType());
        routeLogRecordDetail.updateDeviceInformation(request);
    }

    public void changePerson(final Person person) {
        final String description = "%s changed to %s, %s";
		final RouteLogRecordDetail routeLogRecordDetail = getRouteLogRecordDetails()
                .getRouteLogRecordDetailSet().stream()
                .findFirst()
                .orElseThrow();
        getRouteLogRecordDetails()
                .getRouteLogRecordDetailSet()
                .add(RouteLogRecordDetail.builder()
						.description(String.format(description, person.getPersonType(), person.getFirstName(),
								person.getLastName()))
                        .processType(routeLogRecordDetail.getProcessType())
                        .shipmentStatus(routeLogRecordDetail.getShipmentStatus())
                        .build());
        
    }

    private ProcessType determineProcessType(final ShipmentStatus shipmentStatus) {
        return switch (shipmentStatus) {
            case PLANNED, CREATED, PREPARED, ACCEPTED -> ProcessType.CREATED;
            case REROUTE -> ProcessType.REROUTE;
            case COLLECTED, SENT, OUT_FOR_DELIVERY, HANDOVER, DELIVERY, LOST -> ProcessType.ROUTE;
            case RETURN -> ProcessType.RETURN;
            case UNDELIVERABLE -> ProcessType.MISS;
            case REDIRECT -> ProcessType.REDIRECT;
            case CANCELED -> ProcessType.CANCELED;
        };
    }

    public static RouteLogRecordBuilder builder() {
        return new RouteLogRecordBuilder();
    }

    public UUID getId() {
        return id;
    }

    public ShipmentId getShipmentId() {
        return shipmentId;
    }

    public String getReturnCode() {
        return returnCode;
    }

    public String getFaultDescription() {
        return faultDescription;
    }

    @Override
    public boolean equals(final Object o) {
        if (this == o) {
            return true;
        }
        if (!(o instanceof RouteLogRecord other)) {
            return false;
        }
        return Objects.equals(id, other.id)
                && Objects.equals(shipmentId, other.shipmentId)
                && Objects.equals(routeLogRecordDetails, other.routeLogRecordDetails)
                && Objects.equals(returnCode, other.returnCode)
                && Objects.equals(faultDescription, other.faultDescription);
    }

    @Override
    public int hashCode() {
        return Objects.hash(id, shipmentId, routeLogRecordDetails, returnCode, faultDescription);
    }

    public static class RouteLogRecordBuilder {

        private UUID id;
        private ShipmentId shipmentId;
        private RouteLogRecordDetails routeLogRecordDetails;
        private String returnCode;
        private String faultDescription;

        RouteLogRecordBuilder() {
        }

        public RouteLogRecordBuilder id(final UUID id) {
            this.id = id;
            return this;
        }

        public RouteLogRecordBuilder shipmentId(final ShipmentId shipmentId) {
            this.shipmentId = shipmentId;
            return this;
        }

        public RouteLogRecordBuilder routeLogRecordDetails(final RouteLogRecordDetails routeLogRecordDetails) {
            this.routeLogRecordDetails = routeLogRecordDetails;
            return this;
        }

        public RouteLogRecordBuilder returnCode(final String returnCode) {
            this.returnCode = returnCode;
            return this;
        }

        public RouteLogRecordBuilder faultDescription(final String faultDescription) {
            this.faultDescription = faultDescription;
            return this;
        }

        public RouteLogRecord build() {
            return new RouteLogRecord(id, shipmentId, routeLogRecordDetails, returnCode, faultDescription);
        }
    }
}
