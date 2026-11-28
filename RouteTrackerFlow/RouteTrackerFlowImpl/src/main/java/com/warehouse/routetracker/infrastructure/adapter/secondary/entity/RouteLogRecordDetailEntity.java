package com.warehouse.routetracker.infrastructure.adapter.secondary.entity;

import com.warehouse.routetracker.infrastructure.adapter.secondary.entity.enumeration.ProcessType;
import com.warehouse.routetracker.infrastructure.adapter.secondary.enumeration.ShipmentStatus;
import jakarta.persistence.*;
import jakarta.validation.constraints.Size;

import java.time.LocalDateTime;

@Entity
@Table(name = "route_log_details")
public class RouteLogRecordDetailEntity {

    @EmbeddedId
    @AttributeOverride(name = "value", column = @Column(name = "id", nullable = false))
    private RouteLogRecordDetailId id;

    @Column(name = "event_id", unique = true)
    private String eventId;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "route_log_record_id", nullable = false)
    private RouteLogRecordEntity routeLogRecord;

    @Column(name = "device_id")
    private String deviceId;

    @Column(name = "version")
    private String version;

    @Column(name = "created")
    private LocalDateTime created;

    @Column(name = "description")
    private String description;

    @Column(name = "process_type")
    private ProcessType processType;

    @Column(name = "request", columnDefinition = "TEXT")
    @Size(min = 5, max = 65555)
    private String request;

    @Column(name = "shipment_status")
    private ShipmentStatus shipmentStatus;

    @Embedded
    @AttributeOverride(name = "value", column = @Column(name = "operator_id"))
    private OperatorId operatorId;

    @Embedded
    @AttributeOverride(name = "value", column = @Column(name = "user_id"))
    private UserId userId;

    @Embedded
    @AttributeOverride(name = "value", column = @Column(name = "department_id"))
    private DepartmentId departmentId;

    @Embedded
    @AttributeOverride(name = "value", column = @Column(name = "supplier_id"))
    private SupplierId supplierId;

    public RouteLogRecordDetailEntity() {
    }

    public RouteLogRecordDetailEntity(final RouteLogRecordDetailId id,
                                      final String eventId,
                                      final RouteLogRecordEntity routeLogRecord,
                                      final String deviceId,
                                      final String version,
                                      final LocalDateTime created,
                                      final String description,
                                      final ProcessType processType,
                                      final String request,
                                      final ShipmentStatus shipmentStatus,
                                      final OperatorId operatorId,
                                      final UserId userId,
                                      final DepartmentId departmentId,
                                      final SupplierId supplierId) {
        this.id = id;
        this.eventId = eventId;
        this.routeLogRecord = routeLogRecord;
        this.deviceId = deviceId;
        this.version = version;
        this.created = created;
        this.description = description;
        this.processType = processType;
        this.request = request;
        this.shipmentStatus = shipmentStatus;
        this.operatorId = operatorId;
        this.userId = userId;
        this.departmentId = departmentId;
        this.supplierId = supplierId;
    }

    public static RouteLogRecordDetailEntityBuilder builder() {
        return new RouteLogRecordDetailEntityBuilder();
    }

    public RouteLogRecordDetailId getId() {
        return id;
    }

    public String getEventId() {
        return eventId;
    }

    public RouteLogRecordEntity getRouteLogRecord() {
        return routeLogRecord;
    }

    public String getDeviceId() {
        return deviceId;
    }

    public String getVersion() {
        return version;
    }

    public LocalDateTime getCreated() {
        return created;
    }

    public String getDescription() {
        return description;
    }

    public ProcessType getProcessType() {
        return processType;
    }

    public String getRequest() {
        return request;
    }

    public ShipmentStatus getShipmentStatus() {
        return shipmentStatus;
    }

    public OperatorId getOperatorId() {
        return operatorId;
    }

    public UserId getUserId() {
        return userId;
    }

    public DepartmentId getDepartmentId() {
        return departmentId;
    }

    public SupplierId getSupplierId() {
        return supplierId;
    }

    public static class RouteLogRecordDetailEntityBuilder {

        private RouteLogRecordDetailId id;
        private String eventId;
        private RouteLogRecordEntity routeLogRecord;
        private String deviceId;
        private String version;
        private LocalDateTime created;
        private String description;
        private ProcessType processType;
        private String request;
        private ShipmentStatus shipmentStatus;
        private OperatorId operatorId;
        private UserId userId;
        private DepartmentId departmentId;
        private SupplierId supplierId;

        RouteLogRecordDetailEntityBuilder() {
        }

        public RouteLogRecordDetailEntityBuilder id(final RouteLogRecordDetailId id) {
            this.id = id;
            return this;
        }

        public RouteLogRecordDetailEntityBuilder eventId(final String eventId) {
            this.eventId = eventId;
            return this;
        }

        public RouteLogRecordDetailEntityBuilder routeLogRecord(final RouteLogRecordEntity routeLogRecord) {
            this.routeLogRecord = routeLogRecord;
            return this;
        }

        public RouteLogRecordDetailEntityBuilder deviceId(final String deviceId) {
            this.deviceId = deviceId;
            return this;
        }

        public RouteLogRecordDetailEntityBuilder version(final String version) {
            this.version = version;
            return this;
        }

        public RouteLogRecordDetailEntityBuilder created(final LocalDateTime created) {
            this.created = created;
            return this;
        }

        public RouteLogRecordDetailEntityBuilder description(final String description) {
            this.description = description;
            return this;
        }

        public RouteLogRecordDetailEntityBuilder processType(final ProcessType processType) {
            this.processType = processType;
            return this;
        }

        public RouteLogRecordDetailEntityBuilder request(final String request) {
            this.request = request;
            return this;
        }

        public RouteLogRecordDetailEntityBuilder shipmentStatus(final ShipmentStatus shipmentStatus) {
            this.shipmentStatus = shipmentStatus;
            return this;
        }

        public RouteLogRecordDetailEntityBuilder operatorId(final OperatorId operatorId) {
            this.operatorId = operatorId;
            return this;
        }

        public RouteLogRecordDetailEntityBuilder userId(final UserId userId) {
            this.userId = userId;
            return this;
        }

        public RouteLogRecordDetailEntityBuilder departmentId(final DepartmentId departmentId) {
            this.departmentId = departmentId;
            return this;
        }

        public RouteLogRecordDetailEntityBuilder supplierId(final SupplierId supplierId) {
            this.supplierId = supplierId;
            return this;
        }

        public RouteLogRecordDetailEntity build() {
            return new RouteLogRecordDetailEntity(id, eventId, routeLogRecord, deviceId, version, created, description, processType, request, shipmentStatus, operatorId, userId, departmentId, supplierId);
        }
    }
}
