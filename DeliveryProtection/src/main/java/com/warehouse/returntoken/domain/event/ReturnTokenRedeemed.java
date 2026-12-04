package com.warehouse.returntoken.domain.event;

import java.time.Instant;

import com.warehouse.returntoken.domain.vo.ReturnTokenSnapshot;

public class ReturnTokenRedeemed extends ReturnTokenChanged {

    public ReturnTokenRedeemed(final ReturnTokenSnapshot snapshot, final Instant timestamp) {
        super(snapshot, timestamp);
    }
}
