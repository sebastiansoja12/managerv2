package com.warehouse.deliveryhandover.infrastructure.adapter.secondary.api;

import com.warehouse.deliveryhandover.domain.enumeration.HandoverTokenCheck;

public record HandoverTokenVerificationResponseLogDto(HandoverTokenCheck result, boolean registeredOffline) {
}
