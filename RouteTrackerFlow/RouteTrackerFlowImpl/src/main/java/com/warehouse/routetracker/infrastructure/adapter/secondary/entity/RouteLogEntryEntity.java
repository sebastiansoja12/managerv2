package com.warehouse.routetracker.infrastructure.adapter.secondary.entity;

import java.time.LocalDateTime;

import com.warehouse.routetracker.infrastructure.adapter.secondary.entity.enumeration.ProcessType;
import com.warehouse.routetracker.infrastructure.adapter.secondary.enumeration.ShipmentStatus;

import jakarta.persistence.AttributeOverride;
import jakarta.persistence.Column;
import jakarta.persistence.Embedded;
import jakarta.persistence.EmbeddedId;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;

@Entity
@Table(name = "route_log_details")
public class RouteLogEntryEntity {

    @EmbeddedId
    @AttributeOverride(name = "value", column = @Column(name = "id", nullable = false))
    private RouteLogEntryId id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "route_log_record_id", nullable = false)
    private RouteLogEntity routeLog;

    @Column(name = "event_id", unique = true)
    private String eventId;

    @Column(name = "description")
    private String eventType;

    @Column(name = "shipment_status")
    private ShipmentStatus shipmentStatus;

    @Column(name = "process_type")
    private ProcessType processType;

    @Column(name = "created")
    private LocalDateTime changedAt;

    @Embedded
    @AttributeOverride(name = "value", column = @Column(name = "tenant_id"))
    private TenantId tenantId;

    @Embedded
    @AttributeOverride(name = "value", column = @Column(name = "department_id"))
    private DepartmentId departmentId;

    @Embedded
    @AttributeOverride(name = "value", column = @Column(name = "user_id"))
    private UserId userId;

    protected RouteLogEntryEntity() {
    }

    public RouteLogEntryEntity(final RouteLogEntryId id,
                               final RouteLogEntity routeLog,
                               final String eventId,
                               final String eventType,
                               final ShipmentStatus shipmentStatus,
                               final ProcessType processType,
                               final LocalDateTime changedAt,
                               final TenantId tenantId,
                               final DepartmentId departmentId,
                               final UserId userId) {
        this.id = id;
        this.routeLog = routeLog;
        this.eventId = eventId;
        this.eventType = eventType;
        this.shipmentStatus = shipmentStatus;
        this.processType = processType;
        this.changedAt = changedAt;
        this.tenantId = tenantId;
        this.departmentId = departmentId;
        this.userId = userId;
    }

    public RouteLogEntryId getId() {
        return id;
    }

    public String getEventId() {
        return eventId;
    }

    public String getEventType() {
        return eventType;
    }

    public ShipmentStatus getShipmentStatus() {
        return shipmentStatus;
    }

    public LocalDateTime getChangedAt() {
        return changedAt;
    }

    public TenantId getTenantId() {
        return tenantId;
    }

    public DepartmentId getDepartmentId() {
        return departmentId;
    }

    public UserId getUserId() {
        return userId;
    }
}
