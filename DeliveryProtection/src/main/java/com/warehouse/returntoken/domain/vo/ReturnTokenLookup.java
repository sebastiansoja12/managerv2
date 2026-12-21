package com.warehouse.returntoken.domain.vo;

import com.warehouse.deliveryprotection.identificator.ShipmentId;
import com.warehouse.returntoken.domain.enumeration.ReturnTokenLookupOutcome;

public record ReturnTokenLookup(ReturnTokenLookupOutcome outcome, ShipmentId shipmentId) {
}
