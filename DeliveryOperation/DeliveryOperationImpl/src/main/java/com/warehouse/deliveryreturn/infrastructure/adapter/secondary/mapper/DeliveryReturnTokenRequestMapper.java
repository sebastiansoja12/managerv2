package com.warehouse.deliveryreturn.infrastructure.adapter.secondary.mapper;

import com.warehouse.commonassets.identificator.DepartmentId;
import com.warehouse.commonassets.identificator.ShipmentId;
import com.warehouse.commonassets.identificator.SupplierCode;
import com.warehouse.deliveryreturn.domain.model.ReturnTokenRequest;
import com.warehouse.deliveryreturn.domain.vo.ReturnPackageRequest;
import com.warehouse.deliveryreturn.domain.vo.Supplier;
import com.warehouse.deliveryreturn.infrastructure.adapter.secondary.api.dto.*;
import org.mapstruct.Mapper;

import java.util.List;
import java.util.UUID;

@Mapper
public interface DeliveryReturnTokenRequestMapper {

    default ReturnTokenRequestDto map(final ReturnTokenRequest returnTokenRequest) {
        final SupplierDto supplier = map(returnTokenRequest.getSupplier());
        final List<ReturnPackageRequestDto> returnPackageRequests = returnTokenRequest
                .getReturnPackageRequests()
                .stream()
                .map(this::map)
                .toList();
        return new ReturnTokenRequestDto(returnPackageRequests, supplier);
    }

    default ReturnPackageRequestDto map(final ReturnPackageRequest returnPackageRequest) {
        final UUID id = returnPackageRequest.getId();
        final ShipmentIdDto shipmentId = map(returnPackageRequest.getShipmentId());
        final DepartmentIdDto departmentId = map(returnPackageRequest.getDepartmentId());
        final String deliveryStatus = returnPackageRequest.getDeliveryStatus().name();
        return new ReturnPackageRequestDto(id, shipmentId, departmentId, deliveryStatus, returnPackageRequest.isLocked());
    }

    default SupplierCodeDto map(final SupplierCode supplierCode) {
        return new SupplierCodeDto(supplierCode.value());
    }

    default SupplierDto map(final Supplier supplier) {
        final SupplierCodeDto supplierCode = map(supplier.getSupplierCode());
        return new SupplierDto(new SupplierIdDto(supplier.getSupplierId().value()), supplierCode);
    }

    default ShipmentIdDto map(final ShipmentId shipmentId) {
        return new ShipmentIdDto(shipmentId.getValue());
    }

    default DepartmentIdDto map(final DepartmentId departmentId) {
        return new DepartmentIdDto(departmentId.getValue());
    }

}
