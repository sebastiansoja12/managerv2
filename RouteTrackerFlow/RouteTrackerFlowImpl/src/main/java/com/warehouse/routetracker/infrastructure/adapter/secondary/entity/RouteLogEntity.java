package com.warehouse.routetracker.infrastructure.adapter.secondary.entity;

import java.util.ArrayList;
import java.util.List;

import jakarta.persistence.AttributeOverride;
import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Embedded;
import jakarta.persistence.EmbeddedId;
import jakarta.persistence.Entity;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.OneToMany;
import jakarta.persistence.Table;

@Entity
@Table(name = "route_log")
public class RouteLogEntity {

    @EmbeddedId
    @AttributeOverride(name = "value", column = @Column(name = "id", nullable = false))
    private RouteLogId id;

    @Embedded
    @AttributeOverride(name = "value", column = @Column(name = "shipment_id", nullable = false, unique = true))
    private ShipmentId shipmentId;

    @OneToMany(cascade = CascadeType.ALL)
    @JoinColumn(name = "route_log_record_id", nullable = false, insertable = false, updatable = false)
    private List<RouteLogEntryEntity> entries = new ArrayList<>();

    protected RouteLogEntity() {
    }

    public RouteLogEntity(final RouteLogId id, final ShipmentId shipmentId) {
        this.id = id;
        this.shipmentId = shipmentId;
    }

    public void addEntry(final RouteLogEntryEntity entry) {
        entries.add(entry);
    }

    public RouteLogId getId() {
        return id;
    }

    public ShipmentId getShipmentId() {
        return shipmentId;
    }

    public List<RouteLogEntryEntity> getEntries() {
        return entries;
    }
}
