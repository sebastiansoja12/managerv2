package com.warehouse.returning.infrastructure.adapter.secondary.mapper;

import java.util.List;

import com.warehouse.returning.domain.model.ReturnPackage;
import com.warehouse.returning.domain.vo.DeviceId;
import com.warehouse.returning.domain.vo.ReturnToken;
import com.warehouse.returning.domain.vo.ShipmentId;
import com.warehouse.returning.infrastructure.adapter.secondary.api.DepartmentIdApi;
import com.warehouse.returning.infrastructure.adapter.secondary.api.ReturnTokenIssuanceRequestApi;
import com.warehouse.returning.infrastructure.adapter.secondary.api.ReturnTokenIssueApi;
import com.warehouse.returning.infrastructure.adapter.secondary.api.ReturnTokenLookupRequestApi;
import com.warehouse.returning.infrastructure.adapter.secondary.api.ReturnTokenRevocationRequestApi;
import com.warehouse.returning.infrastructure.adapter.secondary.api.ReturnTokenRedeemRequestApi;
import com.warehouse.returning.infrastructure.adapter.secondary.api.ShipmentIdApi;

public final class ReturnTokenRequestMapper {

    private ReturnTokenRequestMapper() {
    }

    public static ReturnTokenRedeemRequestApi toRedeemRequest(final ShipmentId shipmentId,
                                                              final ReturnToken returnToken) {
        return new ReturnTokenRedeemRequestApi(new ShipmentIdApi(shipmentId.value()), returnToken.value());
    }

    public static ReturnTokenLookupRequestApi toLookupRequest(final ReturnToken returnToken, final DeviceId deviceId) {
        return new ReturnTokenLookupRequestApi(returnToken.value(), deviceId == null ? null : deviceId.value());
    }

    public static ReturnTokenIssuanceRequestApi toIssuanceRequest(final List<ReturnPackage> returnPackages) {
        return new ReturnTokenIssuanceRequestApi(returnPackages.stream()
                .map(returnPackage -> new ReturnTokenIssueApi(
                        new ShipmentIdApi(returnPackage.getReturnShipmentId().value()),
                        new DepartmentIdApi(returnPackage.getAssignedDepartmentId().value())))
                .toList());
    }

    public static ReturnTokenRevocationRequestApi toRevocationRequest(final List<ShipmentId> shipmentIds) {
        return new ReturnTokenRevocationRequestApi(shipmentIds.stream()
                .map(shipmentId -> new ShipmentIdApi(shipmentId.value()))
                .toList());
    }
}
