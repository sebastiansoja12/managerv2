package com.warehouse.delivery.domain.model;

import com.warehouse.commonassets.enumeration.delivery.DeliveryAttemptResult;
import com.warehouse.commonassets.enumeration.delivery.DeliveryStepStatus;
import com.warehouse.commonassets.identificator.DeliveryStepId;
import com.warehouse.commonassets.identificator.DepartmentId;
import com.warehouse.commonassets.identificator.SignatureId;
import com.warehouse.commonassets.identificator.UserId;
import com.warehouse.delivery.domain.enumeration.DeliveryFailure;
import com.warehouse.delivery.domain.exception.DeliveryModificationException;
import com.warehouse.delivery.domain.vo.*;

import java.time.LocalDateTime;

public class DeliveryStep {

    private final DeliveryStepId id;
    private final int stepNumber;
    private final DeliveryStepStatus status;
    private final DeliveryLocation location;
    private final LocalDateTime occurredAt;
    private final UserId userId;
    private final HandoverReceipt handoverReceipt;
    private DeliveryAttemptResult attemptResult;
    private DeliveryCarrier carrier;
    private String comment;
    private SignatureId signatureId;

    private DeliveryStep(final DeliveryStepId id, final int stepNumber, final DeliveryStepStatus status,
                         final DeliveryLocation location, final LocalDateTime occurredAt, final UserId userId,
                         final DeliveryCarrier carrier, final DeliveryAttemptResult attemptResult,
                         final String comment, final SignatureId signatureId,
                         final HandoverReceipt handoverReceipt) {
        this.id = id;
        this.stepNumber = stepNumber;
        this.status = status;
        this.location = location;
        this.occurredAt = occurredAt;
        this.userId = userId;
        this.carrier = carrier;
        this.attemptResult = attemptResult;
        this.comment = comment;
        this.signatureId = signatureId;
        this.handoverReceipt = handoverReceipt;
    }

    static DeliveryStep of(final int stepNumber, final DeliveryStepStatus status, final DeliveryLocation location,
                           final DeliveryStepContext context) {
        return new DeliveryStep(DeliveryStepId.generate(), stepNumber, status, location, context.occurredAt(),
                context.userId(), context.carrier(), null, null, null, null);
    }

    static DeliveryStep failedAttempt(final int stepNumber, final DeliveryLocation location,
                                      final DeliveryAttemptResult attemptResult, final String comment,
                                      final DeliveryStepContext context) {
        if (attemptResult == null) {
            throw new DeliveryModificationException(DeliveryFailure.ATTEMPT_RESULT_REQUIRED.message());
        }
        return new DeliveryStep(DeliveryStepId.generate(), stepNumber, DeliveryStepStatus.ATTEMPT_FAILED, location,
                context.occurredAt(), context.userId(), context.carrier(), attemptResult, comment, null, null);
    }

    static DeliveryStep delivered(final int stepNumber, final DeliveryLocation location,
                                  final SignatureId signatureId, final HandoverReceipt handoverReceipt,
                                  final DeliveryStepContext context) {
        return new DeliveryStep(DeliveryStepId.generate(), stepNumber, DeliveryStepStatus.DELIVERED, location,
                context.occurredAt(), context.userId(), context.carrier(), null, null, signatureId, handoverReceipt);
    }

    static DeliveryStep rehydrate(final DeliveryStepSnapshot snapshot) {
        return new DeliveryStep(snapshot.id(), snapshot.stepNumber(), snapshot.status(), snapshot.location(),
                snapshot.occurredAt(), snapshot.userId(), snapshot.carrier(), snapshot.attemptResult(),
                snapshot.comment(), snapshot.signatureId(), snapshot.handoverReceipt());
    }

    DeliveryStepSnapshot snapshot() {
        return new DeliveryStepSnapshot(id, stepNumber, status, location, attemptResult, occurredAt, userId, carrier,
                comment, signatureId, handoverReceipt);
    }

    DepartmentId currentDepartmentId() {
        return location.departmentId();
    }

    LocalDateTime occurredAt() {
        return occurredAt;
    }

    boolean hasStatus(final DeliveryStepStatus expected) {
        return status == expected;
    }

    boolean hasId(final DeliveryStepId stepId) {
        return id.equals(stepId);
    }

    void correctAttemptResult(final DeliveryAttemptResult correctedResult) {
        if (status != DeliveryStepStatus.ATTEMPT_FAILED || correctedResult == null) {
            throw new DeliveryModificationException(DeliveryFailure.NOT_A_FAILED_ATTEMPT.message());
        }
        this.attemptResult = correctedResult;
    }

    void attachSignature(final SignatureId newSignatureId) {
        if (status != DeliveryStepStatus.DELIVERED) {
            throw new DeliveryModificationException(DeliveryFailure.NOT_DELIVERED.message());
        }
        this.signatureId = newSignatureId;
    }

    void changeComment(final String newComment) {
        this.comment = newComment;
    }

    void reassignCarrier(final DeliveryCarrier newCarrier) {
        this.carrier = newCarrier;
    }
}
