package com.warehouse.deliveryprotection.identificator;

import jakarta.persistence.Embeddable;

@Embeddable
public record ShipmentId(Long value) {
}
