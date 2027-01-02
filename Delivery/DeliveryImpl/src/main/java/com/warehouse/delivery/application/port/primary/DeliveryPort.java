package com.warehouse.delivery.application.port.primary;

import com.warehouse.commonassets.enumeration.delivery.DeliveryAttemptResult;
import com.warehouse.commonassets.enumeration.delivery.DeliveryCancelReason;
import com.warehouse.commonassets.identificator.DeliveryId;
import com.warehouse.commonassets.identificator.DeliveryStepId;
import com.warehouse.commonassets.identificator.DepartmentId;
import com.warehouse.commonassets.identificator.SignatureId;
import com.warehouse.commonassets.identificator.SupplierId;
import com.warehouse.commonassets.identificator.UserId;
import com.warehouse.delivery.domain.model.CreateDeliveryCommand;
import com.warehouse.delivery.domain.model.DeriveDeliveryCommand;
import com.warehouse.delivery.domain.vo.*;

import java.time.Instant;
import java.util.List;
import java.util.Optional;

public interface DeliveryPort {

    DeliveryId createDelivery(final CreateDeliveryCommand command);

    DeliveryId createDerivedDelivery(final DeriveDeliveryCommand command);

    void notifyAttemptFailed(final DeliveryId deliveryId, final DeliveryAttemptResult result,
                             final String comment, final DeliveryStepContext context);

    void notifyCompletedManually(final DeliveryId deliveryId, final DeliveryStepContext context);

    void notifyCanceledManually(final DeliveryId deliveryId);

    void assignCourier(final DeliveryId deliveryId, final DeliveryCarrier carrier);

    void unassignCourier(final DeliveryId deliveryId);

    void changePlan(final DeliveryId deliveryId, final DeliveryOrigin origin,
                    final DeliveryDestination destination, final DeliveryConditions conditions);

    void correctAttemptResult(final DeliveryId deliveryId, final DeliveryStepId stepId,
                              final DeliveryAttemptResult result);

    void changeStepComment(final DeliveryId deliveryId, final DeliveryStepId stepId, final String comment);

    void attachSignature(final DeliveryId deliveryId, final DeliveryStepId stepId,
                         final SignatureId signatureId);

    void reassignStepCarrier(final DeliveryId deliveryId, final DeliveryStepId stepId,
                             final DeliveryCarrier carrier);

    DeliverySnapshot findDelivery(final DeliveryId deliveryId);

    DeliverySnapshot findLatestDelivery(final DeliveryTarget target);

    Optional<DeliverySnapshot> findLatestDeliveryIfPresent(final DeliveryTarget target);

    List<DeliverySnapshot> findDeliveries(final DepartmentId departmentId, final SupplierId supplierId,
                                          final int offset, final int limit);

    List<DeliverySnapshot> findCollectedDeliveries(final SupplierId supplierId, final int offset, final int limit);

    List<DeliveryRelation> findRelations(final DeliveryId deliveryId);

    Optional<DeliverySnapshot> findActiveDelivery(final DeliveryTarget target);

    void changeDestinationDepartment(final DeliveryTarget target, final DepartmentId departmentId,
                                     final Instant requestedAt);

    void notifyCollected(final DeliveryTarget target, final DeliveryStepContext context,
                         final Instant requestedAt);

    void notifyAcceptedAtDepartment(final DeliveryTarget target, final DepartmentId departmentId,
                                    final DeliveryStepContext context, final Instant requestedAt);

    void notifySentOut(final DeliveryTarget target, final DeliveryStepContext context, final Instant requestedAt);

    void notifyAttemptFailed(final DeliveryTarget target, final DeliveryAttemptResult result, final String comment,
                             final DeliveryStepContext context, final Instant requestedAt);

    void notifyDelivered(final DeliveryTarget target, final SignatureId signatureId,
                         final HandoverReceipt handoverReceipt, final DeliveryStepContext context,
                         final Instant requestedAt);

    void notifyCanceled(final DeliveryTarget target, final DeliveryCancelReason reason,
                        final Instant requestedAt);

    void notifyReturnCanceled(final DeliveryTarget target, final UserId userId, final Instant requestedAt);

    void changeDepartments(final DeliveryTarget target, final DepartmentId originDepartmentId,
                           final DepartmentId destinationDepartmentId, final Instant requestedAt);
}
