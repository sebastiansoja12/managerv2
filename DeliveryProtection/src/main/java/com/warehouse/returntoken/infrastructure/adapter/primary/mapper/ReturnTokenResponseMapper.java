package com.warehouse.returntoken.infrastructure.adapter.primary.mapper;

import com.warehouse.deliveryprotection.identificator.ShipmentId;
import com.warehouse.returntoken.domain.enumeration.ReturnTokenVerification;
import com.warehouse.returntoken.application.port.primary.result.ReturnPackageResponse;
import com.warehouse.returntoken.application.port.primary.result.ReturnTokenResponse;
import com.warehouse.returntoken.domain.model.ReturnToken;
import com.warehouse.deliveryprotection.identificator.SupplierId;
import com.warehouse.returntoken.infrastructure.adapter.primary.dto.*;

import java.util.List;

public class ReturnTokenResponseMapper {

    public ReturnTokenResponseDto map(final ReturnTokenResponse returnTokenResponse) {
        final List<ReturnPackageResponseDto> returnPackageResponses = returnTokenResponse.returnPackageResponses()
                .stream()
                .map(this::map)
                .toList();
        return new ReturnTokenResponseDto(returnPackageResponses, map(returnTokenResponse.supplierId()));
    }

    public SupplierIdDto map(final SupplierId supplierId) {
        return new SupplierIdDto(supplierId.value());
    }

    public ReturnPackageResponseDto map(final ReturnPackageResponse returnPackageResponse) {
        final ShipmentIdDto shipmentId = map(returnPackageResponse.shipmentId());
        final ReturnTokenDto returnToken = new ReturnTokenDto(returnPackageResponse.code().value(), shipmentId,
                returnPackageResponse.returnToken().getExpiresAt());
        return new ReturnPackageResponseDto(returnToken, shipmentId);
    }

    public ReturnTokenStatusDto map(final ReturnToken returnToken) {
        return new ReturnTokenStatusDto(map(returnToken.getShipmentId()), returnToken.getStatus().name(),
                returnToken.getExpiresAt());
    }

    public ShipmentIdDto map(final ShipmentId shipmentId) {
        return new ShipmentIdDto(shipmentId.value());
    }

    public ReturnTokenVerifyDto map(final ReturnTokenVerification verification) {
        return new ReturnTokenVerifyDto(ReturnTokenVerification.VALID.equals(verification), verification.name());
    }
}
