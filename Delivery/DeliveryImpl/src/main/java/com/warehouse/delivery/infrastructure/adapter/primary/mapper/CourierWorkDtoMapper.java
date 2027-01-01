package com.warehouse.delivery.infrastructure.adapter.primary.mapper;

import com.warehouse.delivery.api.dto.CourierTransferDto;
import com.warehouse.delivery.api.dto.CourierWorkItemDto;
import com.warehouse.delivery.api.dto.CourierWorkPageDto;
import com.warehouse.delivery.api.dto.CourierWorkQueryDto;
import com.warehouse.delivery.api.dto.CourierWorkSummaryDto;
import com.warehouse.delivery.api.dto.DeliveryTargetDto;
import com.warehouse.delivery.application.port.primary.command.CourierWorkFilter;
import com.warehouse.delivery.application.port.primary.command.SearchCourierWorkCommand;
import com.warehouse.delivery.application.port.primary.command.TransferToCourierCommand;
import com.warehouse.delivery.application.port.primary.result.DeliveryReadItem;
import com.warehouse.delivery.application.port.primary.result.DeliveryReadPage;
import com.warehouse.delivery.domain.vo.CourierWorkSummary;
import com.warehouse.delivery.domain.vo.DeliveryCarrier;

public class CourierWorkDtoMapper {

    public CourierWorkSummaryDto map(final CourierWorkSummary summary) {
        return new CourierWorkSummaryDto(summary.supplierId(), summary.toDo(), summary.failed(), summary.completed());
    }

    public SearchCourierWorkCommand map(final CourierWorkQueryDto query) {
        return new SearchCourierWorkCommand(new CourierWorkFilter(query.departmentId(), query.state(), query.day()),
                query.supplierId(), query.page(), query.size());
    }

    public CourierWorkPageDto map(final DeliveryReadPage page) {
        return new CourierWorkPageDto(page.items().stream().map(this::map).toList(), page.page(), page.size(),
                page.hasNext());
    }

    public TransferToCourierCommand map(final CourierTransferDto transfer) {
        return new TransferToCourierCommand(transfer.deliveryIds(), transfer.currentSupplierId(),
                transfer.nextSupplierId() == null ? null
                        : new DeliveryCarrier(transfer.nextSupplierId(), transfer.nextVehicleId()));
    }

    private CourierWorkItemDto map(final DeliveryReadItem item) {
        return new CourierWorkItemDto(item.deliveryId(),
                new DeliveryTargetDto(item.target().type(), item.target().id()), item.status(),
                item.originDepartmentId(), item.destinationDepartmentId(), item.currentDepartmentId(), item.method(),
                item.stepCount(), item.createdAt(), item.closedAt(), item.supplierId(), item.lastStepStatus(),
                item.attemptResult());
    }
}
