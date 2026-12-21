package com.warehouse.returning.domain.vo;

import com.warehouse.returning.domain.enumeration.ReturnLookupOutcome;

public record ReturnTokenLookup(ReturnLookupOutcome outcome, ShipmentId returnShipmentId) {
}
