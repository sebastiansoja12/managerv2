package com.warehouse.deliverymissed.application.port.secondary;

import java.util.Collection;
import java.util.Map;

import com.warehouse.commonassets.identificator.ProcessId;
import com.warehouse.commonassets.identificator.ShipmentId;
import com.warehouse.deliverymissed.domain.vo.DeliveryMissedInstruction;

public interface DeliveryInstructionServicePort {
    Map<ShipmentId, DeliveryMissedInstruction> getDeliveryInstructions(final ProcessId processId,
                                                                       final Collection<ShipmentId> shipmentIds);
}
