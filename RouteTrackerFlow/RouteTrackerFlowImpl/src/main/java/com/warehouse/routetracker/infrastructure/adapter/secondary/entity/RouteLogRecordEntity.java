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
public class RouteLogRecordEntity {

    @EmbeddedId
    @AttributeOverride(name = "value", column = @Column(name = "id", nullable = false))
    private RouteLogRecordId id;

    @Embedded
    @AttributeOverride(name = "value", column = @Column(name = "shipment_id", nullable = false, unique = true))
    private ShipmentId shipmentId;

    @OneToMany(cascade = CascadeType.ALL)
    @JoinColumn(name = "route_log_record_id", nullable = false, insertable = false, updatable = false)
    private List<RouteLogRecordDetailEntity> routeLogRecordDetails = new ArrayList<>();

    protected RouteLogRecordEntity() {
    }

    public RouteLogRecordEntity(final RouteLogRecordId id, final ShipmentId shipmentId) {
        this.id = id;
        this.shipmentId = shipmentId;
    }

    public void addRouteLogRecordDetail(final RouteLogRecordDetailEntity detail) {
        routeLogRecordDetails.add(detail);
    }

    public RouteLogRecordId getId() {
        return id;
    }

    public ShipmentId getShipmentId() {
        return shipmentId;
    }

    public List<RouteLogRecordDetailEntity> getRouteLogRecordDetails() {
        return routeLogRecordDetails;
    }
}
