package com.warehouse.organisationstructure.deliveryarea.domain.exception;

import com.warehouse.commonassets.exception.ProblemCode;

public class ManualDeliveryAreaEditDisabledException extends DeliveryAreaException {

    public ManualDeliveryAreaEditDisabledException() {
        super(409, ProblemCode.MANUAL_EDIT_DISABLED, "Manual delivery area editing is disabled in department configuration");
    }
}
