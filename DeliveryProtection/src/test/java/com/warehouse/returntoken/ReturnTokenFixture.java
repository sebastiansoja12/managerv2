package com.warehouse.returntoken;

import java.time.Duration;
import java.time.Instant;

import com.warehouse.deliveryprotection.identificator.DepartmentId;
import com.warehouse.deliveryprotection.identificator.OperatorId;
import com.warehouse.deliveryprotection.identificator.ReturnTokenId;
import com.warehouse.deliveryprotection.identificator.ShipmentId;
import com.warehouse.deliveryprotection.identificator.UserId;
import com.warehouse.returntoken.domain.enumeration.ReturnTokenStatus;
import com.warehouse.returntoken.domain.model.ReturnToken;
import com.warehouse.returntoken.domain.service.ReturnTokenCodeHasher;
import com.warehouse.returntoken.domain.vo.ReturnTokenCode;
import com.warehouse.returntoken.domain.vo.ReturnTokenState;

public final class ReturnTokenFixture {

    public static final Instant NOW = Instant.parse("2026-12-04T10:00:00Z");
    public static final ShipmentId SHIPMENT_ID = new ShipmentId(1L);
    public static final ShipmentId OTHER_SHIPMENT_ID = new ShipmentId(2L);
    public static final DepartmentId DEPARTMENT_ID = new DepartmentId(5L);
    public static final OperatorId OPERATOR_ID = new OperatorId(7L);
    public static final UserId USER_ID = new UserId(11L);
    public static final ReturnTokenCode CODE = new ReturnTokenCode("123456");
    public static final ReturnTokenCode OTHER_CODE = new ReturnTokenCode("654321");
    public static final Duration LIFETIME = Duration.ofHours(200);
    public static final int MAX_FAILED_ATTEMPTS = 3;
    public static final ReturnTokenCodeHasher CODE_HASHER = code -> "digest-" + code.value();

    private ReturnTokenFixture() {
    }

    public static String digest(final ReturnTokenCode code) {
        return CODE_HASHER.hash(code);
    }

    public static ReturnToken issued() {
        return issued(SHIPMENT_ID, CODE, NOW.plus(Duration.ofHours(1)));
    }

    public static ReturnToken issued(final ShipmentId shipmentId, final ReturnTokenCode code, final Instant expiresAt) {
        final Instant createdAt = NOW.minusSeconds(60);
        return ReturnToken.rehydrate(new ReturnTokenState(new ReturnTokenId(10L), digest(code), shipmentId,
                DEPARTMENT_ID, OPERATOR_ID, ReturnTokenStatus.ISSUED, 0, expiresAt, createdAt, createdAt, null, null, null, null, USER_ID, null,
                null, 0L));
    }
}
