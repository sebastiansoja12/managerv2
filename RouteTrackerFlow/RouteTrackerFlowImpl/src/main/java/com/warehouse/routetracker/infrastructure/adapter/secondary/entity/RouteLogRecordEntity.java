package com.warehouse.routetracker.infrastructure.adapter.secondary.entity;

import java.util.ArrayList;
import java.util.List;

import com.warehouse.routetracker.infrastructure.adapter.secondary.entity.enumeration.RouteLogTargetType;

import jakarta.persistence.AttributeOverride;
import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Embedded;
import jakarta.persistence.EmbeddedId;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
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
    @AttributeOverride(name = "value", column = @Column(name = "tenant_id"))
    private TenantId tenantId;

    @Enumerated(EnumType.STRING)
    @Column(name = "target_type", nullable = false)
    private RouteLogTargetType targetType;

    @Column(name = "target_id", nullable = false)
    private String targetId;

    @OneToMany(cascade = CascadeType.ALL)
    @JoinColumn(name = "route_log_record_id", nullable = false, insertable = false, updatable = false)
    private List<RouteLogRecordDetailEntity> routeLogRecordDetails = new ArrayList<>();

    protected RouteLogRecordEntity() {
    }

    public RouteLogRecordEntity(final RouteLogRecordId id,
                                final TenantId tenantId,
                                final RouteLogTargetType targetType,
                                final String targetId) {
        this.id = id;
        this.tenantId = tenantId;
        this.targetType = targetType;
        this.targetId = targetId;
    }

    public void addRouteLogRecordDetail(final RouteLogRecordDetailEntity detail) {
        routeLogRecordDetails.add(detail);
    }

    public RouteLogRecordId getId() {
        return id;
    }

    public TenantId getTenantId() {
        return tenantId;
    }

    public RouteLogTargetType getTargetType() {
        return targetType;
    }

    public String getTargetId() {
        return targetId;
    }

    public List<RouteLogRecordDetailEntity> getRouteLogRecordDetails() {
        return routeLogRecordDetails;
    }
}
