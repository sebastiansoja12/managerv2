package com.warehouse.returntoken.domain.vo;

import java.time.Duration;

public record ReturnTokenLookupPolicy(int maxFailures, Duration window) {
}
