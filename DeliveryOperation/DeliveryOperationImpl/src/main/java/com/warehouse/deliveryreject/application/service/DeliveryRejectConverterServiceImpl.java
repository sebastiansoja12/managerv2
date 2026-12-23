package com.warehouse.deliveryreject.application.service;

import com.warehouse.commonassets.identificator.DepartmentCode;
import com.warehouse.commonassets.identificator.ShipmentId;
import com.warehouse.commonassets.identificator.TrackingNumber;
import com.warehouse.deliveryreject.domain.model.DeliveryReject;
import com.warehouse.deliveryreject.domain.vo.DeliveryRejectDetails;
import com.warehouse.deliveryreject.domain.vo.DeliveryRejectResponseDetails;
import com.warehouse.deliveryreject.domain.vo.ShipmentRejectResponse;

public class DeliveryRejectConverterServiceImpl implements DeliveryRejectConverterService {

    @Override
    public DeliveryRejectResponseDetails convertToDeliveryRejectResponseDetails(final DeliveryReject deliveryReject,
                                                                                final ShipmentRejectResponse response,
                                                                                final DeliveryRejectDetails details,
                                                                                final DepartmentCode departmentCode) {
        final ShipmentId shipmentId = deliveryReject.shipmentId();
        final ShipmentId newShipmentId = response == null || response.newShipmentId() == null
                ? shipmentId
                : response.newShipmentId();
        final TrackingNumber newTrackingNumber = response != null && response.newTrackingNumber() != null
                ? response.newTrackingNumber()
                : newShipmentId.equals(shipmentId) ? details.trackingNumber() : null;
        return new DeliveryRejectResponseDetails(
                deliveryReject.deliveryRejectId(),
                shipmentId,
                newShipmentId,
                details.supplierCode(),
                departmentCode,
                deliveryReject.rejectReason(),
                deliveryReject.deliveryStatus(),
                response == null ? null : response.success(),
                response == null ? null : response.errorMessage(),
                details.trackingNumber(),
                newTrackingNumber);
    }
}
