package com.warehouse.returntoken.domain.event;

import com.warehouse.returntoken.domain.vo.ReturnTokenSnapshot;

import java.time.Instant;

public class ReturnTokenRevoked extends ReturnTokenChanged {

    public ReturnTokenRevoked(final ReturnTokenSnapshot snapshot, final Instant timestamp) {
        super(snapshot, timestamp);
    }
}
