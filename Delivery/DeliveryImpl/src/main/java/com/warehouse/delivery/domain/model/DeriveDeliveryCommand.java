package com.warehouse.delivery.domain.model;

import java.time.Instant;
import com.warehouse.commonassets.enumeration.delivery.DeliveryDerivationType;
import com.warehouse.commonassets.identificator.DepartmentId;
import com.warehouse.commonassets.identificator.UserId;
import com.warehouse.delivery.domain.vo.DeliveryTarget;

public record DeriveDeliveryCommand(DeliveryTarget target,
                                    DeliveryTarget source,
                                    DeliveryDerivationType derivationType,
                                    DepartmentId destinationDepartmentId,
                                    boolean signatureRequired,
                                    UserId userId,
                                    Instant requestedAt) {

    public boolean manual() {
        return this.requestedAt == null;
    }
}
