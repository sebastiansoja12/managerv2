package com.warehouse.shipment.application.port.secondary;

import com.warehouse.commonassets.identificator.DepartmentId;
import com.warehouse.shipment.domain.exception.enumeration.ErrorCode;
import com.warehouse.shipment.domain.helper.Result;
import com.warehouse.shipment.domain.vo.Address;

public interface DestinationDepartmentResolverPort {

    Result<DepartmentId, ErrorCode> resolve(final Address recipientAddress);
}
