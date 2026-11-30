package com.warehouse.routetracker.domain.model;

import com.warehouse.routetracker.domain.enumeration.ProcessType;
import com.warehouse.routetracker.domain.enumeration.ShipmentStatus;
import com.warehouse.routetracker.domain.vo.TerminalId;
import com.warehouse.routetracker.domain.vo.identifier.DepartmentId;
import com.warehouse.routetracker.domain.vo.identifier.OperatorId;
import com.warehouse.routetracker.domain.vo.identifier.SupplierId;
import com.warehouse.routetracker.domain.vo.identifier.UserId;

import java.time.LocalDateTime;
import java.util.Objects;
import java.util.UUID;

public class RouteLogRecordDetail {
    private Long id;
    private UUID eventId;
    private TerminalId terminalId;
    private String version;
    private UserId userId;
    private OperatorId operatorId;
    private SupplierId supplierId;
    private DepartmentId departmentId;
    private ShipmentStatus shipmentStatus;
    private String description;
    private LocalDateTime timestamp;
    private ProcessType processType;
    private String request;

    public RouteLogRecordDetail(final Long id,
                                final UUID eventId,
                                final TerminalId terminalId,
                                final String version,
                                final UserId userId,
                                final OperatorId operatorId,
                                final SupplierId supplierId,
                                final DepartmentId departmentId,
                                final ShipmentStatus shipmentStatus,
                                final String description,
                                final LocalDateTime timestamp,
                                final ProcessType processType,
                                final String request) {
        this.id = id;
        this.eventId = eventId;
        this.terminalId = terminalId;
        this.version = version;
        this.userId = userId;
        this.operatorId = operatorId;
        this.supplierId = supplierId;
        this.departmentId = departmentId;
        this.shipmentStatus = shipmentStatus;
        this.description = description;
        this.timestamp = timestamp;
        this.processType = processType;
        this.request = request;
    }

    public void saveTerminalId(final TerminalId terminalId) {
        this.terminalId = terminalId;
        markAsModified();
    }

    public void saveZebraVersionInformation(final String version) {
        this.version = version;
        markAsModified();
    }

    public void updateRequest(final String request) {
        this.request = request;
        markAsModified();
    }

    public void saveSupplierId(final SupplierId supplierId) {
        this.supplierId = supplierId;
        markAsModified();
    }

    public void saveDescription(final String description) {
        this.description = description;
        markAsModified();
    }

    public void saveUserId(final UserId userId) {
        this.userId = userId;
        markAsModified();
    }

    public void saveDepartmentId(final DepartmentId departmentId) {
        this.departmentId = departmentId;
        markAsModified();
    }

    public void saveShipmentStatus(final ShipmentStatus shipmentStatus) {
        this.shipmentStatus = shipmentStatus;
        markAsModified();
    }

    private void markAsModified() {
        this.timestamp = LocalDateTime.now();
    }

    public void updateDeviceInformation(final DeviceInformationRequest request) {
        this.departmentId = request.getDepartmentId();
        this.userId = request.getUserId();
        this.terminalId = new TerminalId(request.getDeviceId().value());
        this.version = request.getVersion();
    }

    public static RouteLogRecordDetailBuilder builder() {
        return new RouteLogRecordDetailBuilder();
    }

    public Long getId() {
        return id;
    }

    public UUID getEventId() {
        return eventId;
    }

    public TerminalId getTerminalId() {
        return terminalId;
    }

    public String getVersion() {
        return version;
    }

    public UserId getUserId() {
        return userId;
    }

    public OperatorId getOperatorId() {
        return operatorId;
    }

    public SupplierId getSupplierId() {
        return supplierId;
    }

    public DepartmentId getDepartmentId() {
        return departmentId;
    }

    public ShipmentStatus getShipmentStatus() {
        return shipmentStatus;
    }

    public String getDescription() {
        return description;
    }

    public LocalDateTime getTimestamp() {
        return timestamp;
    }

    public ProcessType getProcessType() {
        return processType;
    }

    public String getRequest() {
        return request;
    }

    public void setId(final Long id) {
        this.id = id;
    }

    public void setEventId(final UUID eventId) {
        this.eventId = eventId;
    }

    public void setTerminalId(final TerminalId terminalId) {
        this.terminalId = terminalId;
    }

    public void setVersion(final String version) {
        this.version = version;
    }

    public void setUserId(final UserId userId) {
        this.userId = userId;
    }

    public void setOperatorId(final OperatorId operatorId) {
        this.operatorId = operatorId;
    }

    public void setSupplierId(final SupplierId supplierId) {
        this.supplierId = supplierId;
    }

    public void setDepartmentId(final DepartmentId departmentId) {
        this.departmentId = departmentId;
    }

    public void setShipmentStatus(final ShipmentStatus shipmentStatus) {
        this.shipmentStatus = shipmentStatus;
    }

    public void setDescription(final String description) {
        this.description = description;
    }

    public void setTimestamp(final LocalDateTime timestamp) {
        this.timestamp = timestamp;
    }

    public void setProcessType(final ProcessType processType) {
        this.processType = processType;
    }

    public void setRequest(final String request) {
        this.request = request;
    }

    @Override
    public boolean equals(final Object o) {
        if (this == o) {
            return true;
        }
        if (!(o instanceof RouteLogRecordDetail other)) {
            return false;
        }
        return Objects.equals(id, other.id)
                && Objects.equals(eventId, other.eventId)
                && Objects.equals(terminalId, other.terminalId)
                && Objects.equals(version, other.version)
                && Objects.equals(userId, other.userId)
                && Objects.equals(operatorId, other.operatorId)
                && Objects.equals(supplierId, other.supplierId)
                && Objects.equals(departmentId, other.departmentId)
                && Objects.equals(shipmentStatus, other.shipmentStatus)
                && Objects.equals(description, other.description)
                && Objects.equals(timestamp, other.timestamp)
                && Objects.equals(processType, other.processType)
                && Objects.equals(request, other.request);
    }

    @Override
    public int hashCode() {
        return Objects.hash(id, eventId, terminalId, version, userId, operatorId, supplierId, departmentId, shipmentStatus, description, timestamp, processType, request);
    }

    public static class RouteLogRecordDetailBuilder {

        private Long id;
        private UUID eventId;
        private TerminalId terminalId;
        private String version;
        private UserId userId;
        private OperatorId operatorId;
        private SupplierId supplierId;
        private DepartmentId departmentId;
        private ShipmentStatus shipmentStatus;
        private String description;
        private LocalDateTime timestamp;
        private ProcessType processType;
        private String request;

        RouteLogRecordDetailBuilder() {
        }

        public RouteLogRecordDetailBuilder id(final Long id) {
            this.id = id;
            return this;
        }

        public RouteLogRecordDetailBuilder eventId(final UUID eventId) {
            this.eventId = eventId;
            return this;
        }

        public RouteLogRecordDetailBuilder terminalId(final TerminalId terminalId) {
            this.terminalId = terminalId;
            return this;
        }

        public RouteLogRecordDetailBuilder version(final String version) {
            this.version = version;
            return this;
        }

        public RouteLogRecordDetailBuilder userId(final UserId userId) {
            this.userId = userId;
            return this;
        }

        public RouteLogRecordDetailBuilder operatorId(final OperatorId operatorId) {
            this.operatorId = operatorId;
            return this;
        }

        public RouteLogRecordDetailBuilder supplierId(final SupplierId supplierId) {
            this.supplierId = supplierId;
            return this;
        }

        public RouteLogRecordDetailBuilder departmentId(final DepartmentId departmentId) {
            this.departmentId = departmentId;
            return this;
        }

        public RouteLogRecordDetailBuilder shipmentStatus(final ShipmentStatus shipmentStatus) {
            this.shipmentStatus = shipmentStatus;
            return this;
        }

        public RouteLogRecordDetailBuilder description(final String description) {
            this.description = description;
            return this;
        }

        public RouteLogRecordDetailBuilder timestamp(final LocalDateTime timestamp) {
            this.timestamp = timestamp;
            return this;
        }

        public RouteLogRecordDetailBuilder processType(final ProcessType processType) {
            this.processType = processType;
            return this;
        }

        public RouteLogRecordDetailBuilder request(final String request) {
            this.request = request;
            return this;
        }

        public RouteLogRecordDetail build() {
            return new RouteLogRecordDetail(id, eventId, terminalId, version, userId, operatorId, supplierId, departmentId, shipmentStatus, description, timestamp, processType, request);
        }
    }
}
