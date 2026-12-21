package com.warehouse.returning;

import java.time.Instant;
import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;

import com.warehouse.returning.domain.enumeration.ReturnLookupOutcome;
import com.warehouse.returning.domain.model.ReturnPackage;
import com.warehouse.returning.domain.port.secondary.ReturnTokenServicePort;
import com.warehouse.returning.domain.vo.DeviceId;
import com.warehouse.returning.domain.vo.IssuedReturnToken;
import com.warehouse.returning.domain.vo.ReturnToken;
import com.warehouse.returning.domain.vo.ReturnTokenLookup;
import com.warehouse.returning.domain.vo.ReturnTokenValidation;
import com.warehouse.returning.domain.vo.ShipmentId;

public class ReturnTokenServiceStub implements ReturnTokenServicePort {

    public static final ReturnToken RETURN_TOKEN = new ReturnToken("123456");
    public static final Instant EXPIRES_AT = Instant.parse("2026-12-10T10:00:00Z");

    private final List<ShipmentId> revokedShipmentIds = new CopyOnWriteArrayList<>();

    @Override
    public List<IssuedReturnToken> issue(final List<ReturnPackage> returnPackages) {
        return returnPackages.stream()
                .map(returnPackage -> new IssuedReturnToken(returnPackage.getReturnShipmentId(), RETURN_TOKEN, EXPIRES_AT))
                .toList();
    }

    @Override
    public void revoke(final List<ShipmentId> shipmentIds) {
        revokedShipmentIds.addAll(shipmentIds);
    }

    public List<ShipmentId> revokedShipmentIds() {
        return List.copyOf(revokedShipmentIds);
    }

    @Override
    public ReturnTokenLookup lookup(final ReturnToken returnToken, final DeviceId deviceId) {
        return new ReturnTokenLookup(ReturnLookupOutcome.NOT_FOUND, null);
    }

    @Override
    public ReturnTokenValidation redeem(final ShipmentId shipmentId, final ReturnToken returnToken) {
        return RETURN_TOKEN.equals(returnToken)
                ? ReturnTokenValidation.valid(shipmentId)
                : ReturnTokenValidation.invalid(shipmentId, "Wrong return token");
    }
}
