package com.warehouse.returntoken.infrastructure.adapter.primary.mapper;

import com.warehouse.commonassets.identificator.ShipmentId;
import com.warehouse.returntoken.domain.enumeration.ReturnTokenVerification;
import com.warehouse.returntoken.application.port.primary.result.ReturnPackageResponse;
import com.warehouse.returntoken.application.port.primary.result.ReturnTokenResponse;
import com.warehouse.returntoken.domain.model.ReturnToken;
import com.warehouse.returntoken.domain.vo.Supplier;
import com.warehouse.returntoken.infrastructure.adapter.primary.dto.*;

import java.util.List;

public class ReturnTokenResponseMapper {

    public ReturnTokenResponseDto map(final ReturnTokenResponse returnTokenResponse) {
        final List<ReturnPackageResponseDto> returnPackageResponses = returnTokenResponse.getReturnPackageResponses()
                .stream()
                .map(this::map)
                .toList();
        final SupplierDto supplierDto = map(returnTokenResponse.getSupplier());
        return new ReturnTokenResponseDto(returnPackageResponses, supplierDto);
    }

    public SupplierDto map(final Supplier supplier) {
        return new SupplierDto(new SupplierIdDto(supplier.getSupplierId().value()),
                new SupplierCodeDto(supplier.getSupplierCode().value()));
    }

    public ReturnPackageResponseDto map(final ReturnPackageResponse returnPackageResponse) {
        final ShipmentIdDto shipmentId = map(returnPackageResponse.shipmentId());
        final ReturnTokenDto returnToken = new ReturnTokenDto(returnPackageResponse.code(), shipmentId,
                returnPackageResponse.returnToken().getExpiresAt());
        return new ReturnPackageResponseDto(returnToken, shipmentId);
    }

    public ReturnTokenStatusDto map(final ReturnToken returnToken) {
        return new ReturnTokenStatusDto(map(returnToken.getShipmentId()), returnToken.getStatus().name(),
                returnToken.getExpiresAt());
    }

    public ShipmentIdDto map(final ShipmentId shipmentId) {
        return new ShipmentIdDto(shipmentId.getValue());
    }

    public ReturnTokenVerifyDto map(final ReturnTokenVerification verification) {
        return new ReturnTokenVerifyDto(ReturnTokenVerification.VALID.equals(verification), verification.name());
    }
}
