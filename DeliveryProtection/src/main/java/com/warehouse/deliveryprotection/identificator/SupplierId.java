package com.warehouse.deliveryprotection.identificator;

import jakarta.persistence.Embeddable;

@Embeddable
public record SupplierId(Long value) {
}
