package com.warehouse.deliveryreturn.application.port.secondary;

import com.warehouse.commonassets.identificator.ProcessId;
import com.warehouse.deliveryreturn.domain.vo.ReturnShipmentIdentity;
import com.warehouse.deliveryreturn.domain.vo.ShipmentReturnResult;

public interface ReturnShipmentServicePort {

    ShipmentReturnResult returnShipment(final ProcessId processId, final ReturnShipmentIdentity identity);
}
