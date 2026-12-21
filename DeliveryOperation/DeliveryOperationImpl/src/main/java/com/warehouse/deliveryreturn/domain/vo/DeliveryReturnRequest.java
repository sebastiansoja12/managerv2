package com.warehouse.deliveryreturn.domain.vo;

import java.util.List;

import com.warehouse.commonassets.enumeration.ProcessType;
import com.warehouse.commonassets.identificator.ProcessId;
import com.warehouse.commonassets.identificator.SupplierCode;
import com.warehouse.terminal.DeviceInformation;

public record DeliveryReturnRequest(ProcessId processId,
                                    ProcessType processType,
                                    DeviceInformation deviceInformation,
                                    List<ReturnItemDetails> items) {

    public ReturnCourier deviceCourier() {
        return deviceInformation == null ? null : new ReturnCourier(deviceInformation.getDepartmentCode(),
                new SupplierCode(deviceInformation.getUsername()));
    }
}
