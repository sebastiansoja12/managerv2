package com.warehouse.returntoken.domain.event;

import java.time.Instant;

import com.warehouse.returntoken.domain.vo.ReturnTokenSnapshot;

public class ReturnTokenLocked extends ReturnTokenChanged {

    public ReturnTokenLocked(final ReturnTokenSnapshot snapshot, final Instant timestamp) {
        super(snapshot, timestamp);
    }
}
