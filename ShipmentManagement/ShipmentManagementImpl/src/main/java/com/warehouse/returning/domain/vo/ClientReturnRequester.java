package com.warehouse.returning.domain.vo;

import com.warehouse.commonassets.identificator.UserId;

public final class ClientReturnRequester {

    public static final UserId USER_ID = new UserId(0L);

    public static final String REASON = "Requested by recipient";

    private ClientReturnRequester() {
    }
}
