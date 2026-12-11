package com.warehouse.deliveryreturn.application.port.primary;

import com.warehouse.deliveryreturn.application.port.primary.result.ReturnPickupResult;
import com.warehouse.deliveryreturn.application.port.primary.command.ReturnPickupLookupCommand;

public interface ReturnPickupLookupPort {

    ReturnPickupResult lookup(final ReturnPickupLookupCommand command);
}
