package com.warehouse.handovertoken.domain.service;

import com.warehouse.deliveryprotection.identificator.ShipmentId;
import com.warehouse.handovertoken.domain.vo.HandoverTokenCode;

public interface HandoverTokenCodeHasher {
    String hash(final ShipmentId shipmentId, final HandoverTokenCode code);
}
