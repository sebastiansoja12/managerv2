package com.warehouse.returntoken.infrastructure.adapter.primary.mapper;

import java.util.List;

import com.warehouse.commonassets.enumeration.DeliveryStatus;
import com.warehouse.commonassets.identificator.DepartmentId;
import com.warehouse.commonassets.identificator.OperatorId;
import com.warehouse.commonassets.identificator.ShipmentId;
import com.warehouse.commonassets.identificator.SupplierCode;
import com.warehouse.commonassets.identificator.SupplierId;
import com.warehouse.commonassets.identificator.UserId;
import com.warehouse.returntoken.application.port.primary.command.ReturnPackageRequest;
import com.warehouse.returntoken.application.port.primary.command.ReturnTokenCodeCommand;
import com.warehouse.returntoken.application.port.primary.command.ReturnTokenRequest;
import com.warehouse.returntoken.domain.vo.Supplier;
import com.warehouse.returntoken.infrastructure.adapter.primary.dto.DepartmentIdDto;
import com.warehouse.returntoken.infrastructure.adapter.primary.dto.ReturnPackageRequestDto;
import com.warehouse.returntoken.infrastructure.adapter.primary.dto.ReturnTokenVerifyRequestDto;
import com.warehouse.returntoken.infrastructure.adapter.primary.dto.ReturnTokenRequestDto;
import com.warehouse.returntoken.infrastructure.adapter.primary.dto.ShipmentIdDto;
import com.warehouse.returntoken.infrastructure.adapter.primary.dto.SupplierDto;

public class ReturnTokenRequestMapper {

    public ReturnTokenRequest map(final ReturnTokenRequestDto returnTokenRequest, final OperatorId operatorId,
                                  final UserId userId) {
        final Supplier supplier = map(returnTokenRequest.getSupplier());
        final List<ReturnPackageRequest> returnPackageRequests = returnTokenRequest.getReturnPackageRequests()
                .stream()
                .map(this::map)
                .toList();
        return new ReturnTokenRequest(returnPackageRequests, supplier, operatorId, userId);
    }

    public ReturnPackageRequest map(final ReturnPackageRequestDto returnPackageRequest) {
        return new ReturnPackageRequest(map(returnPackageRequest.getShipmentId()),
                map(returnPackageRequest.getDepartmentId()),
                DeliveryStatus.valueOf(returnPackageRequest.getDeliveryStatus()),
                returnPackageRequest.getLocked());
    }

    public ReturnTokenCodeCommand map(final ReturnTokenVerifyRequestDto codeRequest, final OperatorId operatorId,
                                      final UserId userId) {
        return new ReturnTokenCodeCommand(map(codeRequest.shipmentId()), codeRequest.token(), operatorId, userId);
    }

    public DepartmentId map(final DepartmentIdDto departmentId) {
        return new DepartmentId(departmentId.value());
    }

    public ShipmentId map(final ShipmentIdDto shipmentId) {
        return new ShipmentId(shipmentId.getValue());
    }

    public Supplier map(final SupplierDto supplier) {
        return new Supplier(new SupplierId(supplier.getSupplierId().value()),
                new SupplierCode(supplier.getSupplierCode().value()));
    }
}
