package com.warehouse.deliverymissed.infrastructure.adapter.secondary;

import java.time.Instant;
import java.util.HashMap;
import java.util.Map;

import com.warehouse.commonassets.identificator.DeliveryId;
import com.warehouse.commonassets.identificator.ShipmentId;
import com.warehouse.deliverymissed.domain.enumeration.DeliveryInstruction;
import com.warehouse.deliverymissed.domain.port.secondary.DeliveryInstructionServicePort;
import com.warehouse.deliverymissed.domain.vo.DeliveryMissedInstruction;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class DeliveryInstructionServiceMockAdapter implements DeliveryInstructionServicePort {

	private static final Logger log = LoggerFactory.getLogger(DeliveryInstructionServiceMockAdapter.class);

	@Override
	public Map<ShipmentId, DeliveryMissedInstruction> getDeliveryInstruction(final DeliveryId deliveryId) {
		final Map<ShipmentId, DeliveryMissedInstruction> deliveryMissedInstructions = new HashMap<>();
		deliveryMissedInstructions.put(new ShipmentId(1L),
				new DeliveryMissedInstruction(DeliveryInstruction.NO_DELIVERY, "", new ShipmentId(1L),
				Instant.now().plusSeconds(3600)));
		return deliveryMissedInstructions;
	}
}
