package com.warehouse.returning.domain.port.secondary;

import java.util.List;

import com.warehouse.returning.domain.model.ReturnPackage;
import com.warehouse.returning.domain.vo.DeviceId;
import com.warehouse.returning.domain.vo.IssuedReturnToken;
import com.warehouse.returning.domain.vo.ReturnToken;
import com.warehouse.returning.domain.vo.ReturnTokenLookup;
import com.warehouse.returning.domain.vo.ReturnTokenValidation;
import com.warehouse.returning.domain.vo.ShipmentId;

public interface ReturnTokenServicePort {

    List<IssuedReturnToken> issue(final List<ReturnPackage> returnPackages);

    void revoke(final List<ShipmentId> shipmentIds);

    ReturnTokenValidation redeem(final ShipmentId shipmentId, final ReturnToken returnToken);

    ReturnTokenLookup lookup(final ReturnToken returnToken, final DeviceId deviceId);
}
