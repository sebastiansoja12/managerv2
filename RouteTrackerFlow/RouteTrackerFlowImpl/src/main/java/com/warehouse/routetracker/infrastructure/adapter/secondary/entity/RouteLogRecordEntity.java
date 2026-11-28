package com.warehouse.routetracker.infrastructure.adapter.secondary.entity;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

import com.warehouse.routetracker.infrastructure.adapter.primary.api.ShipmentId;
import jakarta.persistence.*;

@Entity
@Table(name = "route_log")
public class RouteLogRecordEntity {

    @EmbeddedId
    @AttributeOverride(name = "value", column = @Column(name = "id", nullable = false))
    private RouteLogRecordId id;

    @Embedded
    @AttributeOverride(name = "value", column = @Column(name = "shipment_id", nullable = false, unique = true))
    private ShipmentId shipmentId;

    @Column(name = "return_code")
    private String returnCode;

    @Column(name = "fault_description")
    private String faultDescription;

    @OneToMany(mappedBy = "routeLogRecord", cascade = CascadeType.ALL, orphanRemoval = true)
    @OrderBy("id.value DESC")
    private List<RouteLogRecordDetailEntity> routeLogRecordDetails;

    public RouteLogRecordEntity() {
    }

    public RouteLogRecordEntity(final RouteLogRecordId id,
                                final ShipmentId shipmentId,
                                final String returnCode,
                                final String faultDescription,
                                final List<RouteLogRecordDetailEntity> routeLogRecordDetails) {
        this.id = id;
        this.shipmentId = shipmentId;
        this.returnCode = returnCode;
        this.faultDescription = faultDescription;
        this.routeLogRecordDetails = routeLogRecordDetails;
    }

    public List<RouteLogRecordDetailEntity> getRouteLogRecordDetails() {
        if (routeLogRecordDetails == null) {
            routeLogRecordDetails = new ArrayList<>();
        }
        return routeLogRecordDetails;
    }

    @PrePersist
    private void assignId() {
        if (id == null) {
            id = RouteLogRecordId.generate();
        }
    }

    public static RouteLogRecordEntityBuilder builder() {
        return new RouteLogRecordEntityBuilder();
    }

    public RouteLogRecordId getId() {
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
        if (!(o instanceof RouteLogRecordEntity other)) {
            return false;
        }
        return Objects.equals(id, other.id)
                && Objects.equals(shipmentId, other.shipmentId)
                && Objects.equals(returnCode, other.returnCode)
                && Objects.equals(faultDescription, other.faultDescription)
                && Objects.equals(routeLogRecordDetails, other.routeLogRecordDetails);
    }

    @Override
    public int hashCode() {
        return Objects.hash(id, shipmentId, returnCode, faultDescription, routeLogRecordDetails);
    }

    public static class RouteLogRecordEntityBuilder {

        private RouteLogRecordId id;
        private ShipmentId shipmentId;
        private String returnCode;
        private String faultDescription;
        private List<RouteLogRecordDetailEntity> routeLogRecordDetails;

        RouteLogRecordEntityBuilder() {
        }

        public RouteLogRecordEntityBuilder id(final RouteLogRecordId id) {
            this.id = id;
            return this;
        }

        public RouteLogRecordEntityBuilder shipmentId(final ShipmentId shipmentId) {
            this.shipmentId = shipmentId;
            return this;
        }

        public RouteLogRecordEntityBuilder returnCode(final String returnCode) {
            this.returnCode = returnCode;
            return this;
        }

        public RouteLogRecordEntityBuilder faultDescription(final String faultDescription) {
            this.faultDescription = faultDescription;
            return this;
        }

        public RouteLogRecordEntityBuilder routeLogRecordDetails(final List<RouteLogRecordDetailEntity> routeLogRecordDetails) {
            this.routeLogRecordDetails = routeLogRecordDetails;
            return this;
        }

        public RouteLogRecordEntity build() {
            return new RouteLogRecordEntity(id, shipmentId, returnCode, faultDescription, routeLogRecordDetails);
        }
    }
}
