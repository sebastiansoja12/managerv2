package com.warehouse.deliverymissed.infrastructure.adapter.secondary;

import java.util.Map;

import com.warehouse.commonassets.identificator.DeliveryId;
import com.warehouse.commonassets.identificator.ShipmentId;
import com.warehouse.deliverymissed.domain.port.secondary.DeliveryInstructionServicePort;
import com.warehouse.deliverymissed.domain.vo.DeliveryMissedInstruction;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class DeliveryInstructionServiceAdapter implements DeliveryInstructionServicePort {

    private static final Logger log = LoggerFactory.getLogger(DeliveryInstructionServiceAdapter.class);

    @Override
    public Map<ShipmentId, DeliveryMissedInstruction> getDeliveryInstruction(final DeliveryId deliveryId) {
        return Map.of();
    }
}
