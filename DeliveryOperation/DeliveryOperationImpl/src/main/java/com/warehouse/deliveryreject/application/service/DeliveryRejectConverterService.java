package com.warehouse.deliveryreject.application.service;

import com.warehouse.commonassets.identificator.DepartmentCode;
import com.warehouse.deliveryreject.domain.model.DeliveryReject;
import com.warehouse.deliveryreject.domain.vo.DeliveryRejectDetails;
import com.warehouse.deliveryreject.domain.vo.DeliveryRejectResponseDetails;
import com.warehouse.deliveryreject.domain.vo.ShipmentRejectResponse;

public interface DeliveryRejectConverterService {
    DeliveryRejectResponseDetails convertToDeliveryRejectResponseDetails(final DeliveryReject deliveryReject,
                                                                         final ShipmentRejectResponse response,
                                                                         final DeliveryRejectDetails details,
                                                                         final DepartmentCode departmentCode);
}
