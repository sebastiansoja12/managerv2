package com.warehouse.logisticsassignment.infrastructure.adapter.primary.mapper;

import com.warehouse.commonassets.identificator.DeliveryId;
import com.warehouse.commonassets.identificator.DepartmentId;
import com.warehouse.commonassets.identificator.SupplierId;
import com.warehouse.commonassets.identificator.VehicleId;
import com.warehouse.logisticsassignment.application.port.primary.command.ReassignCourierWorkCommand;
import com.warehouse.logisticsassignment.application.port.primary.command.SearchCourierWorkCommand;
import com.warehouse.commonassets.enumeration.delivery.CourierWorkState;
import com.warehouse.logisticsassignment.domain.vo.CourierWorkSummary;
import com.warehouse.logisticsassignment.infrastructure.adapter.primary.api.CourierWorkReassignApiRequest;
import com.warehouse.logisticsassignment.infrastructure.adapter.primary.api.CourierWorkReassignApiResponse;
import com.warehouse.logisticsassignment.infrastructure.adapter.primary.api.CourierWorkSummaryApiResponse;
import com.warehouse.logisticsassignment.infrastructure.adapter.primary.api.DeliveryIdDto;
import com.warehouse.logisticsassignment.infrastructure.adapter.primary.api.SupplierIdDto;

import java.util.List;

public class CourierWorkApiMapper {

    public SearchCourierWorkCommand map(final Long departmentId, final Long supplierId, final CourierWorkState state,
                                        final int page, final int size) {
        return new SearchCourierWorkCommand(new DepartmentId(departmentId),
                supplierId == null ? null : new SupplierId(supplierId), state, page, size);
    }

    public ReassignCourierWorkCommand map(final CourierWorkReassignApiRequest request) {
        return new ReassignCourierWorkCommand(
                request.deliveryIds().stream().distinct().map(DeliveryIdDto::value).map(DeliveryId::new).toList(),
                supplierId(request.currentSupplierId()),
                supplierId(request.nextSupplierId()),
                request.nextVehicleId() == null ? null : new VehicleId(request.nextVehicleId().value()));
    }

    public CourierWorkReassignApiResponse map(final List<DeliveryId> changedDeliveryIds) {
        return new CourierWorkReassignApiResponse(changedDeliveryIds.stream()
                .map(DeliveryId::getId)
                .map(DeliveryIdDto::new)
                .toList());
    }

    public CourierWorkSummaryApiResponse map(final CourierWorkSummary summary) {
        return new CourierWorkSummaryApiResponse(
                summary.supplierId() == null ? null : new SupplierIdDto(summary.supplierId().value()),
                summary.toDo(), summary.failed(), summary.completed());
    }

    private SupplierId supplierId(final SupplierIdDto supplierId) {
        return supplierId == null ? null : new SupplierId(supplierId.value());
    }
}
