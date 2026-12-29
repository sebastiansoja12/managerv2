package com.warehouse.delivery.application.port.primary;

import com.warehouse.commonassets.enumeration.delivery.DeliveryAttemptResult;
import com.warehouse.commonassets.enumeration.delivery.DeliveryCancelReason;
import com.warehouse.commonassets.identificator.DeliveryId;
import com.warehouse.commonassets.identificator.DepartmentId;
import com.warehouse.commonassets.identificator.SignatureId;
import com.warehouse.commonassets.identificator.UserId;
import com.warehouse.delivery.domain.model.CreateDeliveryCommand;
import com.warehouse.delivery.domain.model.DeriveDeliveryCommand;
import com.warehouse.delivery.domain.vo.*;

import java.time.Instant;
import java.util.List;
import java.util.Optional;

public interface DeliveryPort {

    DeliverySnapshot createDelivery(final CreateDeliveryCommand command);

    DeliverySnapshot createDerivedDelivery(final DeriveDeliveryCommand command);

    DeliverySnapshot notifyAttemptFailed(final DeliveryId deliveryId, final DeliveryAttemptResult result,
                                         final String comment, final DeliveryStepContext context);

    DeliverySnapshot assignCourier(final DeliveryId deliveryId, final DeliveryCarrier carrier);

    DeliverySnapshot unassignCourier(final DeliveryId deliveryId);

    DeliverySnapshot changePlan(final DeliveryId deliveryId, final DeliveryOrigin origin,
                                final DeliveryDestination destination, final DeliveryConditions conditions);

    DeliverySnapshot correctAttemptResult(final DeliveryId deliveryId, final int stepNumber,
                                          final DeliveryAttemptResult result);

    DeliverySnapshot changeStepComment(final DeliveryId deliveryId, final int stepNumber, final String comment);

    DeliverySnapshot attachSignature(final DeliveryId deliveryId, final int stepNumber,
                                     final SignatureId signatureId);

    DeliverySnapshot reassignStepCarrier(final DeliveryId deliveryId, final int stepNumber,
                                         final DeliveryCarrier carrier);

    DeliverySnapshot findDelivery(final DeliveryId deliveryId);

    List<DeliveryRelation> findRelations(final DeliveryId deliveryId);

    Optional<DeliverySnapshot> findActiveDelivery(final DeliveryTarget target);

    void changeDestinationDepartment(final DeliveryTarget target, final DepartmentId departmentId,
                                     final Instant requestedAt);

    void notifyCollected(final DeliveryTarget target, final DeliveryStepContext context,
                         final Instant requestedAt);

    void notifyAcceptedAtDepartment(final DeliveryTarget target, final DepartmentId departmentId,
                                    final DeliveryStepContext context, final Instant requestedAt);

    void notifySentOut(final DeliveryTarget target, final DeliveryStepContext context, final Instant requestedAt);

    void notifyDelivered(final DeliveryTarget target, final SignatureId signatureId,
                         final HandoverReceipt handoverReceipt, final DeliveryStepContext context,
                         final Instant requestedAt);

    void notifyCanceled(final DeliveryTarget target, final DeliveryCancelReason reason,
                        final Instant requestedAt);

    void notifyReturnCanceled(final DeliveryTarget target, final UserId userId, final Instant requestedAt);

    void changeDepartments(final DeliveryTarget target, final DepartmentId originDepartmentId,
                           final DepartmentId destinationDepartmentId, final Instant requestedAt);
}
