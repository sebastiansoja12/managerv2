package com.warehouse.delivery.application.port.primary;

import com.warehouse.commonassets.enumeration.delivery.DeliveryAttemptResult;
import com.warehouse.commonassets.enumeration.delivery.DeliveryCancelReason;
import com.warehouse.commonassets.identificator.DeliveryId;
import com.warehouse.commonassets.identificator.DepartmentId;
import com.warehouse.commonassets.identificator.SignatureId;
import com.warehouse.delivery.domain.model.CreateDeliveryCommand;
import com.warehouse.delivery.domain.model.DeriveDeliveryCommand;
import com.warehouse.delivery.domain.vo.*;

import java.time.Instant;
import java.util.Optional;

public interface DeliveryPort {

    DeliverySnapshot createDelivery(final CreateDeliveryCommand command);

    DeliverySnapshot createReturnDelivery(final DeriveDeliveryCommand command);

    DeliverySnapshot createFollowingDelivery(final DeriveDeliveryCommand command);

    DeliverySnapshot notifyCollected(final DeliveryId deliveryId, final DeliveryStepContext context);

    DeliverySnapshot notifyAcceptedAtDepartment(final DeliveryId deliveryId, final DepartmentId departmentId,
                                                final DeliveryStepContext context);

    DeliverySnapshot notifySentOut(final DeliveryId deliveryId, final DeliveryStepContext context);

    DeliverySnapshot notifyAttemptFailed(final DeliveryId deliveryId, final DeliveryAttemptResult result,
                                         final String comment, final DeliveryStepContext context);

    DeliverySnapshot notifyDelivered(final DeliveryId deliveryId, final SignatureId signatureId,
                                     final HandoverReceipt handoverReceipt, final DeliveryStepContext context);

    DeliverySnapshot notifyCanceled(final DeliveryId deliveryId, final DeliveryCancelReason reason);

    DeliverySnapshot assignCourier(final DeliveryId deliveryId, final DeliveryCarrier carrier);

    DeliverySnapshot unassignCourier(final DeliveryId deliveryId);

    DeliverySnapshot changePlan(final DeliveryId deliveryId, final DeliveryOrigin origin,
                                final DeliveryDestination destination, final DeliveryConditions conditions);

    DeliverySnapshot changeDestinationDepartment(final DeliveryId deliveryId, final DepartmentId departmentId);

    DeliverySnapshot correctAttemptResult(final DeliveryId deliveryId, final int stepNumber,
                                          final DeliveryAttemptResult result);

    DeliverySnapshot changeStepComment(final DeliveryId deliveryId, final int stepNumber, final String comment);

    DeliverySnapshot attachSignature(final DeliveryId deliveryId, final int stepNumber,
                                     final SignatureId signatureId);

    DeliverySnapshot reassignStepCarrier(final DeliveryId deliveryId, final int stepNumber,
                                         final DeliveryCarrier carrier);

    DeliverySnapshot findDelivery(final DeliveryId deliveryId);

    Optional<DeliverySnapshot> findActiveDelivery(final DeliveryTarget target);

    void changeActiveDestinationDepartment(final DeliveryTarget target, final DepartmentId departmentId,
                                           final Instant requestedAt);

    void notifyActiveCollected(final DeliveryTarget target, final DeliveryStepContext context,
                               final Instant requestedAt);

    void notifyActiveAcceptedAtDepartment(final DeliveryTarget target, final DepartmentId departmentId,
                                          final DeliveryStepContext context, final Instant requestedAt);

    void notifyActiveSentOut(final DeliveryTarget target, final DeliveryStepContext context, final Instant requestedAt);

    void notifyActiveDelivered(final DeliveryTarget target, final SignatureId signatureId,
                               final HandoverReceipt handoverReceipt, final DeliveryStepContext context,
                               final Instant requestedAt);

    void notifyActiveCanceled(final DeliveryTarget target, final DeliveryCancelReason reason,
                              final Instant requestedAt);

    void changeActiveDepartments(final DeliveryTarget target, final DepartmentId originDepartmentId,
                                 final DepartmentId destinationDepartmentId, final Instant requestedAt);
}
