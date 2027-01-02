package com.warehouse.delivery.application.port.primary;

import java.time.Instant;
import java.util.List;

import com.warehouse.commonassets.enumeration.delivery.DeliveryCancelReason;
import com.warehouse.commonassets.identificator.DepartmentId;
import com.warehouse.commonassets.identificator.UserId;
import com.warehouse.delivery.domain.model.CreateDeliveryCommand;
import com.warehouse.delivery.domain.vo.DeliveryStepContext;
import com.warehouse.delivery.domain.vo.DeliveryTarget;

public interface DeliveryConsolidationPort {

    void consolidate(final CreateDeliveryCommand command, final List<DeliveryTarget> consolidatedTargets);

    void notifyConsolidationCanceled(final DeliveryTarget target, final DeliveryCancelReason reason,
                                     final List<DeliveryTarget> resumedTargets, final UserId userId,
                                     final Instant requestedAt);

    void notifyConsolidationCompleted(final DeliveryTarget target, final DepartmentId departmentId,
                                      final List<DeliveryTarget> resumedTargets,
                                      final DeliveryStepContext context, final Instant requestedAt);
}
