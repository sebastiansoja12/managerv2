package com.warehouse.terminal.response;

import java.util.Objects;

import com.warehouse.terminal.information.Device;
import com.warehouse.terminal.model.DeliveryRejectResponse;
import com.warehouse.terminal.model.DeliveryReturnResponse;

import jakarta.xml.bind.annotation.*;

@XmlRootElement(name = "TerminalResponse")
@XmlAccessorType(XmlAccessType.FIELD)
public class TerminalResponse {

    @XmlElement(name = "Device")
    private Device device;

    @XmlElement(name = "ProcessId")
    private String processId;

    @XmlElement(name = "DeliveryRejectResponse")
    private DeliveryRejectResponse deliveryRejectResponse;

    @XmlElement(name = "DeliveryReturnResponse")
    private DeliveryReturnResponse deliveryReturnResponse;

    public TerminalResponse() {
    }

    public TerminalResponse(final Device device,
                            final String processId,
                            final DeliveryRejectResponse deliveryRejectResponse,
                            final DeliveryReturnResponse deliveryReturnResponse) {
        this.device = device;
        this.processId = processId;
        this.deliveryRejectResponse = deliveryRejectResponse;
        this.deliveryReturnResponse = deliveryReturnResponse;
    }

    public Device getDevice() {
        return device;
    }

    public String getProcessId() {
        return processId;
    }

    public DeliveryRejectResponse getDeliveryRejectResponse() {
        return deliveryRejectResponse;
    }

    public DeliveryReturnResponse getDeliveryReturnResponse() {
        return deliveryReturnResponse;
    }

    public void setDevice(final Device device) {
        this.device = device;
    }

    public void setProcessId(final String processId) {
        this.processId = processId;
    }

    public void setDeliveryRejectResponse(final DeliveryRejectResponse deliveryRejectResponse) {
        this.deliveryRejectResponse = deliveryRejectResponse;
    }

    public void setDeliveryReturnResponse(final DeliveryReturnResponse deliveryReturnResponse) {
        this.deliveryReturnResponse = deliveryReturnResponse;
    }

    @Override
    public boolean equals(final Object o) {
        if (this == o) {
            return true;
        }
        if (!(o instanceof TerminalResponse other)) {
            return false;
        }
        return Objects.equals(device, other.device)
                && Objects.equals(processId, other.processId)
                && Objects.equals(deliveryRejectResponse, other.deliveryRejectResponse)
                && Objects.equals(deliveryReturnResponse, other.deliveryReturnResponse);
    }

    @Override
    public int hashCode() {
        return Objects.hash(device, processId, deliveryRejectResponse, deliveryReturnResponse);
    }

    @Override
    public String toString() {
        return "TerminalResponse(device=" + device
                + ", processId=" + processId
                + ", deliveryRejectResponse=" + deliveryRejectResponse
                + ", deliveryReturnResponse=" + deliveryReturnResponse + ")";
    }
}