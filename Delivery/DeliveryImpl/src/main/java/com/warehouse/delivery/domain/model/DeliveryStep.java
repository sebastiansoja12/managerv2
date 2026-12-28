package com.warehouse.delivery.domain.model;

import com.warehouse.commonassets.enumeration.delivery.DeliveryStepStatus;
import com.warehouse.commonassets.identificator.*;
import com.warehouse.delivery.domain.enumeration.DeliveryCommentCode;
import com.warehouse.delivery.domain.enumeration.DeliveryStepOutcome;
import com.warehouse.delivery.domain.vo.HandoverReceipt;

import java.time.LocalDateTime;

public class DeliveryStep {

	private DeliveryStepId id;
	private DeliveryId deliveryId;
	private LocalDateTime attemptedAt;
	private DeliveryStepOutcome outcome;
	private DeliveryStepStatus deliveryStatus;
	private SignatureId signatureId;
	private UserId currentUserId;
	private SupplierId currentSupplierId;
	private DepartmentId currentDepartmentId;
	private VehicleId vehicleId;
	private String comment;
	private DeliveryCommentCode commentCode;
	private String failureReason;
	private HandoverReceipt handoverReceipt;
	private int deliveryStep;


    public LocalDateTime attemptedAt() {
        return attemptedAt;
    }

    public DepartmentId currentDepartmentId() {
        return currentDepartmentId;
    }
}
