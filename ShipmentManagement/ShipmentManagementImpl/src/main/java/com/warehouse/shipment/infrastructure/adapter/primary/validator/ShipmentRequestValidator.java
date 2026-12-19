package com.warehouse.shipment.infrastructure.adapter.primary.validator;

import com.warehouse.shipment.infrastructure.adapter.primary.api.*;

public interface ShipmentRequestValidator {
    void validateRequest(final ShipmentCreateRequestApi shipmentRequest);
    void validateBody(final ShipmentIdDto parcelId);
    void validateBody(final ShipmentStatusRequestApi shipmentStatusRequest);
}
