package com.warehouse.logisticsassignment.infrastructure.adapter.secondary.mapper;

import com.warehouse.commonassets.enumeration.DeliveryStatus;
import com.warehouse.commonassets.enumeration.delivery.DeliveryAttemptResult;
import com.warehouse.commonassets.enumeration.delivery.DeliveryStepStatus;
import com.warehouse.commonassets.identificator.ShipmentId;
import com.warehouse.commonassets.identificator.SupplierId;
import com.warehouse.delivery.api.dto.CourierTransferDto;
import com.warehouse.delivery.api.dto.CourierWorkItemDto;
import com.warehouse.delivery.api.dto.CourierWorkPageDto;
import com.warehouse.delivery.api.dto.CourierWorkQueryDto;
import com.warehouse.delivery.api.dto.CourierWorkSummaryDto;
import com.warehouse.logisticsassignment.application.port.primary.command.CourierWorkFilter;
import com.warehouse.logisticsassignment.application.port.primary.command.ReassignCourierWorkCommand;
import com.warehouse.logisticsassignment.application.port.primary.result.DeliveryReadItem;
import com.warehouse.logisticsassignment.application.port.primary.result.DeliveryReadPage;
import com.warehouse.logisticsassignment.domain.enumeration.DeliveryLifecycleStatus;
import com.warehouse.logisticsassignment.domain.enumeration.DeliveryMethod;
import com.warehouse.logisticsassignment.domain.enumeration.DeliveryTargetType;
import com.warehouse.logisticsassignment.domain.enumeration.DeliveryType;
import com.warehouse.logisticsassignment.domain.vo.CourierWorkSummary;

public class CourierWorkMapper {

    public CourierWorkSummary map(final CourierWorkSummaryDto summary) {
        return new CourierWorkSummary(summary.supplierId(), summary.toDo(), summary.failed(), summary.completed());
    }

    public CourierWorkQueryDto map(final CourierWorkFilter filter, final SupplierId supplierId, final int page,
                                   final int size) {
        return new CourierWorkQueryDto(filter.departmentId(), filter.state(), filter.day(), supplierId, page, size);
    }

    public CourierTransferDto map(final ReassignCourierWorkCommand command) {
        return new CourierTransferDto(command.deliveryIds(), command.currentSupplierId(), command.nextSupplierId(),
                command.nextVehicleId());
    }

    public DeliveryReadPage map(final CourierWorkPageDto page) {
        return new DeliveryReadPage(page.items().stream().map(this::map).toList(), page.page(), page.size(),
                page.hasNext());
    }

    private DeliveryReadItem map(final CourierWorkItemDto item) {
        final DeliveryStatus lastStepStatus = map(item.lastStepStatus(), item.attemptResult());
        return new DeliveryReadItem(item.deliveryId(), shipmentId(item), targetType(item), item.target().id(),
                DeliveryType.OUTBOUND, deliveryStatus(item, lastStepStatus), lifecycleStatus(item),
                item.originDepartmentId(), item.destinationDepartmentId(), item.currentDepartmentId(), method(item),
                item.stepCount(), item.createdAt(), item.closedAt(), item.supplierId(), lastStepStatus);
    }

    private ShipmentId shipmentId(final CourierWorkItemDto item) {
        return switch (item.target().type()) {
            case SHIPMENT -> new ShipmentId(Long.valueOf(item.target().id()));
            case PALLET -> null;
        };
    }

    private DeliveryTargetType targetType(final CourierWorkItemDto item) {
        return switch (item.target().type()) {
            case SHIPMENT -> DeliveryTargetType.SHIPMENT;
            case PALLET -> DeliveryTargetType.PALLET;
        };
    }

    private DeliveryLifecycleStatus lifecycleStatus(final CourierWorkItemDto item) {
        return switch (item.status()) {
            case CREATED -> DeliveryLifecycleStatus.CREATED;
            case IN_PROGRESS -> DeliveryLifecycleStatus.MODIFIED;
            case CLOSED -> DeliveryLifecycleStatus.COMPLETED;
            case CANCELED -> DeliveryLifecycleStatus.CANCELED;
        };
    }

    private DeliveryStatus deliveryStatus(final CourierWorkItemDto item, final DeliveryStatus lastStepStatus) {
        return switch (item.status()) {
            case CREATED -> DeliveryStatus.DEPOT;
            case CLOSED -> DeliveryStatus.DELIVERED;
            case IN_PROGRESS, CANCELED -> lastStepStatus;
        };
    }

    private DeliveryStatus map(final DeliveryStepStatus stepStatus, final DeliveryAttemptResult attemptResult) {
        return switch (stepStatus) {
            case CREATED, COLLECTED, ACCEPTED -> DeliveryStatus.DEPOT;
            case OUT_FOR_DELIVERY -> DeliveryStatus.DELIVERY;
            case ATTEMPT_FAILED -> attemptResult == DeliveryAttemptResult.REJECTED ? DeliveryStatus.REJECTED
                    : DeliveryStatus.UNAVAILABLE;
            case DELIVERED -> DeliveryStatus.DELIVERED;
            case UNKNOWN -> DeliveryStatus.UNKNOWN;
        };
    }

    private DeliveryMethod method(final CourierWorkItemDto item) {
        return switch (item.method()) {
            case COURIER -> DeliveryMethod.COURIER;
            case PICKUP_POINT -> DeliveryMethod.PICKUP_POINT;
            case LOCKER -> DeliveryMethod.LOCKER;
            case DEPARTMENT -> null;
            case null -> null;
        };
    }
}
