package com.warehouse.deliverymissed.dto;

import java.util.List;

import com.warehouse.commonassets.identificator.ProcessId;
import com.warehouse.delivery.dto.*;

public class DeliveryMissedRequestDto {
    private ProcessId processId;
    private DeliveryIdDto deliveryId;
    private List<DeliveryMissedDetailsDto> deliveryMissedDetails;
    private DeviceInformationDto deviceInformation;

    public DeliveryMissedRequestDto() {
    }

    public DeliveryMissedRequestDto(final ProcessId processId,
                                    final DeliveryIdDto deliveryId,
                                    final List<DeliveryMissedDetailsDto> deliveryMissedDetails,
                                    final DeviceInformationDto deviceInformation) {
        this.processId = processId;
        this.deliveryId = deliveryId;
        this.deliveryMissedDetails = deliveryMissedDetails;
        this.deviceInformation = deviceInformation;
    }

    public ProcessId getProcessId() {
        return processId;
    }

    public List<DeliveryMissedDetailsDto> getDeliveryMissedDetails() {
        return deliveryMissedDetails;
    }

    public DeviceInformationDto getDeviceInformation() {
        return deviceInformation;
    }

    public DeliveryIdDto getDeliveryId() {
        return deliveryId;
    }
}
