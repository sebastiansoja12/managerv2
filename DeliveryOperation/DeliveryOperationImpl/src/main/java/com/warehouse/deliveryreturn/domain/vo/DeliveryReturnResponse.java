package com.warehouse.deliveryreturn.domain.vo;

import java.util.List;

import com.warehouse.terminal.DeviceInformation;

public class DeliveryReturnResponse {
    private final List<DeliveryReturnResponseDetails> deliveryReturnResponseDetails;
    private final DeviceInformation deviceInformation;

    DeliveryReturnResponse(final List<DeliveryReturnResponseDetails> deliveryReturnResponseDetails, final DeviceInformation deviceInformation) {
        this.deliveryReturnResponseDetails = deliveryReturnResponseDetails;
        this.deviceInformation = deviceInformation;
    }

	public List<DeliveryReturnResponseDetails> getDeliveryReturnResponseDetails() {
		return deliveryReturnResponseDetails;
	}

	public DeviceInformation getDeviceInformation() {
		return deviceInformation;
	}

    public static DeliveryReturnResponseBuilder builder() {
        return new DeliveryReturnResponseBuilder();
    }

    public static class DeliveryReturnResponseBuilder {

        private List<DeliveryReturnResponseDetails> deliveryReturnResponseDetails;
        private DeviceInformation deviceInformation;

        DeliveryReturnResponseBuilder() {
        }

        public DeliveryReturnResponseBuilder deliveryReturnResponseDetails(final List<DeliveryReturnResponseDetails> deliveryReturnResponseDetails) {
            this.deliveryReturnResponseDetails = deliveryReturnResponseDetails;
            return this;
        }

        public DeliveryReturnResponseBuilder deviceInformation(final DeviceInformation deviceInformation) {
            this.deviceInformation = deviceInformation;
            return this;
        }

        public DeliveryReturnResponse build() {
            return new DeliveryReturnResponse(deliveryReturnResponseDetails, deviceInformation);
        }
    }
}
