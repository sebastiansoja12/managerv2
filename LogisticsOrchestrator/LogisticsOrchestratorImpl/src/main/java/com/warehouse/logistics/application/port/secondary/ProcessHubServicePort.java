package com.warehouse.logistics.application.port.secondary;

import com.warehouse.commonassets.identificator.ProcessId;
import com.warehouse.logistics.domain.vo.ProcessCommunication;
import com.warehouse.terminal.DeviceInformation;

public interface ProcessHubServicePort {
    ProcessId initialize(final DeviceInformation deviceInformation, final String request);
    void registerDeliveryCollect(final ProcessCommunication communication);

    void registerSupplierAssignment(final ProcessCommunication communication);

    void registerShipmentOutForDelivery(final ProcessCommunication communication);

    void registerDeliveryCompletion(final ProcessCommunication communication);

    void registerShipmentAcceptance(final ProcessCommunication communication);
}
