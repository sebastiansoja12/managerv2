package com.warehouse.commonassets.security;

public interface RequestRateLimiter {

    boolean tryAcquire(final String key);
}
