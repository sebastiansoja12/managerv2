package com.warehouse.deliveryhandover.application.port.secondary;

import java.util.Optional;

import com.warehouse.commonassets.identificator.ProcessId;
import com.warehouse.commonassets.identificator.ShipmentId;
import com.warehouse.commonassets.identificator.TrackingNumber;
import com.warehouse.deliveryhandover.domain.vo.HandoverResponse;
import com.warehouse.deliveryhandover.domain.vo.RecipientConfirmation;

public interface ShipmentHandoverServicePort {
    Optional<ShipmentId> findShipmentId(final TrackingNumber trackingNumber);

    HandoverResponse handOver(final ProcessId processId,
                              final TrackingNumber trackingNumber,
                              final RecipientConfirmation recipientConfirmation);
}
