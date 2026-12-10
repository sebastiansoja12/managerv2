package com.warehouse.returning.domain.vo;

import java.util.Locale;

import com.warehouse.commonassets.enumeration.ShipmentStatus;
import com.warehouse.commonassets.identificator.DepartmentId;
import com.warehouse.commonassets.identificator.ShipmentId;
import com.warehouse.commonassets.identificator.TrackingNumber;
import com.warehouse.returning.domain.model.ReturnableShipment;

public record ReturnRequestShipment(ShipmentId shipmentId,
                                    TrackingNumber trackingNumber,
                                    ShipmentStatus status,
                                    String recipientEmail,
                                    String recipientFirstName,
                                    String recipientCountryCode,
                                    DepartmentId destinationDepartmentId) {

    public boolean isReturnable() {
        return toReturnableShipment().isReturnable();
    }

    public boolean canBeReturnedBy(final String email) {
        return isReturnable() && isRecipientEmail(email);
    }

    public boolean isRecipientEmail(final String email) {
        return email != null && !email.isBlank() && recipientEmail != null
                && recipientEmail.trim().toLowerCase(Locale.ROOT).equals(email.trim().toLowerCase(Locale.ROOT));
    }

    public ReturnableShipment toReturnableShipment() {
        return new ReturnableShipment(shipmentId, trackingNumber, status, null);
    }
}
