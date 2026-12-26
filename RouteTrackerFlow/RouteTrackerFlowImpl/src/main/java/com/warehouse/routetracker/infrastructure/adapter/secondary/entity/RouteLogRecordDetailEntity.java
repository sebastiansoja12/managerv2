package com.warehouse.routetracker.infrastructure.adapter.secondary.entity;

import java.time.LocalDateTime;

import com.warehouse.routetracker.infrastructure.adapter.secondary.entity.enumeration.PalletStatus;
import com.warehouse.routetracker.infrastructure.adapter.secondary.entity.enumeration.ProcessType;
import com.warehouse.routetracker.infrastructure.adapter.secondary.enumeration.ShipmentStatus;

import jakarta.persistence.AttributeOverride;
import jakarta.persistence.Column;
import jakarta.persistence.Embedded;
import jakarta.persistence.EmbeddedId;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Table;

@Entity
@Table(name = "route_log_details")
public class RouteLogRecordDetailEntity {

    @EmbeddedId
    @AttributeOverride(name = "value", column = @Column(name = "id", nullable = false))
    private RouteLogRecordDetailId id;

    @Embedded
    @AttributeOverride(name = "value", column = @Column(name = "route_log_record_id", nullable = false))
    private RouteLogRecordId routeLogRecordId;

    @Column(name = "event_id", unique = true)
    private String eventId;

    @Column(name = "description")
    private String description;

    @Enumerated(EnumType.STRING)
    @Column(name = "shipment_status")
    private ShipmentStatus shipmentStatus;

    @Enumerated(EnumType.STRING)
    @Column(name = "process_type")
    private ProcessType processType;

    @Enumerated(EnumType.STRING)
    @Column(name = "pallet_status")
    private PalletStatus palletStatus;

    @Column(name = "change_details", columnDefinition = "TEXT")
    private String changeDetails;

    @Column(name = "created")
    private LocalDateTime created;

    @Embedded
    @AttributeOverride(name = "value", column = @Column(name = "tenant_id"))
    private TenantId tenantId;

    @Embedded
    @AttributeOverride(name = "value", column = @Column(name = "department_id"))
    private DepartmentId departmentId;

    @Embedded
    @AttributeOverride(name = "value", column = @Column(name = "user_id"))
    private UserId userId;

    protected RouteLogRecordDetailEntity() {
    }

    public RouteLogRecordDetailEntity(final RouteLogRecordDetailId id,
                                      final RouteLogRecordId routeLogRecordId,
                                      final String eventId,
                                      final String description,
                                      final ShipmentStatus shipmentStatus,
                                      final ProcessType processType,
                                      final PalletStatus palletStatus,
                                      final String changeDetails,
                                      final LocalDateTime created,
                                      final TenantId tenantId,
                                      final DepartmentId departmentId,
                                      final UserId userId) {
        this.id = id;
        this.routeLogRecordId = routeLogRecordId;
        this.eventId = eventId;
        this.description = description;
        this.shipmentStatus = shipmentStatus;
        this.processType = processType;
        this.palletStatus = palletStatus;
        this.changeDetails = changeDetails;
        this.created = created;
        this.tenantId = tenantId;
        this.departmentId = departmentId;
        this.userId = userId;
    }

    public RouteLogRecordDetailId getId() {
        return id;
    }

    public String getEventId() {
        return eventId;
    }

    public String getDescription() {
        return description;
    }

    public ShipmentStatus getShipmentStatus() {
        return shipmentStatus;
    }

    public PalletStatus getPalletStatus() {
        return palletStatus;
    }

    public String getChangeDetails() {
        return changeDetails;
    }

    public LocalDateTime getCreated() {
        return created;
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
