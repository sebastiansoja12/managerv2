package com.warehouse.deliveryreturn.infrastructure.adapter.secondary.mapper;

import com.warehouse.commonassets.identificator.DepartmentId;
import com.warehouse.commonassets.identificator.ShipmentId;
import com.warehouse.commonassets.identificator.SupplierId;
import com.warehouse.deliveryreturn.domain.model.ReturnTokenRequest;
import com.warehouse.deliveryreturn.domain.vo.ReturnPackageRequest;
import com.warehouse.deliveryreturn.infrastructure.adapter.secondary.api.dto.*;
import org.mapstruct.Mapper;

import java.util.List;
import java.util.UUID;

@Mapper
public interface DeliveryReturnTokenRequestMapper {

    default ReturnTokenRequestDto map(final ReturnTokenRequest returnTokenRequest) {
        final SupplierIdDto supplierId = map(returnTokenRequest.getSupplierId());
        final List<ReturnPackageRequestDto> returnPackageRequests = returnTokenRequest
                .getReturnPackageRequests()
                .stream()
                .map(this::map)
                .toList();
        return new ReturnTokenRequestDto(returnPackageRequests, supplierId);
    }

    default ReturnPackageRequestDto map(final ReturnPackageRequest returnPackageRequest) {
        final UUID id = returnPackageRequest.id();
        final ShipmentIdDto shipmentId = map(returnPackageRequest.shipmentId());
        final DepartmentIdDto departmentId = map(returnPackageRequest.departmentId());
        final String deliveryStatus = returnPackageRequest.deliveryStatus().name();
        return new ReturnPackageRequestDto(id, shipmentId, departmentId, deliveryStatus, returnPackageRequest.locked());
    }

    default SupplierIdDto map(final SupplierId supplierId) {
        return new SupplierIdDto(supplierId.value());
    }

    default ShipmentIdDto map(final ShipmentId shipmentId) {
        return new ShipmentIdDto(shipmentId.getValue());
    }

    default DepartmentIdDto map(final DepartmentId departmentId) {
        return new DepartmentIdDto(departmentId.getValue());
    }

}
