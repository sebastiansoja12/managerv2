package com.warehouse.deliverymissed.domain.vo;

import java.util.List;

import com.warehouse.terminal.DeviceInformation;

public class DeliveryMissedResponse {
    private List<DeliveryMissedResponseDetails> deliveryMissedResponseDetails;
    private DeviceInformation deviceInformation;

    public DeliveryMissedResponse(final List<DeliveryMissedResponseDetails> deliveryMissedResponseDetails,
                                  final DeviceInformation deviceInformation) {
        this.deliveryMissedResponseDetails = deliveryMissedResponseDetails;
        this.deviceInformation = deviceInformation;
    }

    public List<DeliveryMissedResponseDetails> getDeliveryMissedResponseDetails() {
        return deliveryMissedResponseDetails;
    }

    public DeviceInformation getDeviceInformation() {
        return deviceInformation;
    }

    public static DeliveryMissedResponseBuilder builder() {
        return new DeliveryMissedResponseBuilder();
    }

    public static class DeliveryMissedResponseBuilder {

        private List<DeliveryMissedResponseDetails> deliveryMissedResponseDetails;
        private DeviceInformation deviceInformation;

        DeliveryMissedResponseBuilder() {
        }

        public DeliveryMissedResponseBuilder deliveryMissedResponseDetails(final List<DeliveryMissedResponseDetails> deliveryMissedResponseDetails) {
            this.deliveryMissedResponseDetails = deliveryMissedResponseDetails;
            return this;
        }

        public DeliveryMissedResponseBuilder deviceInformation(final DeviceInformation deviceInformation) {
            this.deviceInformation = deviceInformation;
            return this;
        }

        public DeliveryMissedResponse build() {
            return new DeliveryMissedResponse(deliveryMissedResponseDetails, deviceInformation);
        }
    }
}
