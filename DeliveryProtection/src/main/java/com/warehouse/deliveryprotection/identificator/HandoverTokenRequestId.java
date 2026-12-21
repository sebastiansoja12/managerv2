package com.warehouse.deliveryprotection.identificator;

import java.util.UUID;

import jakarta.persistence.Embeddable;

@Embeddable
public record HandoverTokenRequestId(UUID value) {
}
