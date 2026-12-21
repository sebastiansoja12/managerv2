package com.warehouse.shipment.application.port.secondary;

import com.warehouse.shipment.api.event.snapshot.HandoverReceiptData;
import com.warehouse.shipment.api.event.snapshot.ShipmentDeliveryData;
import com.warehouse.shipment.api.event.snapshot.ShipmentEventData;
import com.warehouse.shipment.domain.vo.HandoverReceipt;
import com.warehouse.shipment.domain.vo.ShipmentDeliveryPlan;
import com.warehouse.shipment.domain.vo.ShipmentSnapshot;

public interface ShipmentEventDataMapperPort {

    ShipmentEventData map(final ShipmentSnapshot shipment);

    HandoverReceiptData map(final HandoverReceipt handoverReceipt);

    ShipmentDeliveryData map(final ShipmentDeliveryPlan deliveryPlan);
}
