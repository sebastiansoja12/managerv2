package com.warehouse.terminal.request;

import java.util.Objects;

import com.warehouse.terminal.enumeration.ProcessType;
import com.warehouse.terminal.information.Device;
import com.warehouse.terminal.model.DeliveryMissedRequest;
import com.warehouse.terminal.model.DeliveryRejectRequest;
import com.warehouse.terminal.model.DeliveryReturnRequest;

import jakarta.xml.bind.annotation.XmlAccessType;
import jakarta.xml.bind.annotation.XmlAccessorType;
import jakarta.xml.bind.annotation.XmlElement;
import jakarta.xml.bind.annotation.XmlRootElement;

@XmlRootElement(name = "TerminalRequest")
@XmlAccessorType(XmlAccessType.FIELD)
public class TerminalRequest {

    @XmlElement(name = "ProcessType")
    private ProcessType processType;

    @XmlElement(name = "Device")
    private Device device;

    @XmlElement(name = "DeliveryRejectRequest")
    private DeliveryRejectRequest deliveryRejectRequest;

    @XmlElement(name = "DeliveryReturnRequest")
    private DeliveryReturnRequest deliveryReturnRequest;

    @XmlElement(name = "DeliveryMissedRequest")
    private DeliveryMissedRequest deliveryMissedRequest;

    public TerminalRequest() {
    }

    public TerminalRequest(final ProcessType processType,
                           final Device device,
                           final DeliveryRejectRequest deliveryRejectRequest,
                           final DeliveryReturnRequest deliveryReturnRequest,
                           final DeliveryMissedRequest deliveryMissedRequest) {
        this.processType = processType;
        this.device = device;
        this.deliveryRejectRequest = deliveryRejectRequest;
        this.deliveryReturnRequest = deliveryReturnRequest;
        this.deliveryMissedRequest = deliveryMissedRequest;
    }

    public ProcessType getProcessType() {
        return processType;
    }

    public Device getDevice() {
        return device;
    }

    public DeliveryRejectRequest getDeliveryRejectRequest() {
        return deliveryRejectRequest;
    }

    public DeliveryReturnRequest getDeliveryReturnRequest() {
        return deliveryReturnRequest;
    }

    public DeliveryMissedRequest getDeliveryMissedRequest() {
        return deliveryMissedRequest;
    }

    public void setProcessType(final ProcessType processType) {
        this.processType = processType;
    }

    public void setDevice(final Device device) {
        this.device = device;
    }

    public void setDeliveryRejectRequest(final DeliveryRejectRequest deliveryRejectRequest) {
        this.deliveryRejectRequest = deliveryRejectRequest;
    }

    public void setDeliveryReturnRequest(final DeliveryReturnRequest deliveryReturnRequest) {
        this.deliveryReturnRequest = deliveryReturnRequest;
    }

    public void setDeliveryMissedRequest(final DeliveryMissedRequest deliveryMissedRequest) {
        this.deliveryMissedRequest = deliveryMissedRequest;
    }

    @Override
    public boolean equals(final Object o) {
        if (this == o) {
            return true;
        }
        if (!(o instanceof TerminalRequest other)) {
            return false;
        }
        return Objects.equals(processType, other.processType)
                && Objects.equals(device, other.device)
                && Objects.equals(deliveryRejectRequest, other.deliveryRejectRequest)
                && Objects.equals(deliveryReturnRequest, other.deliveryReturnRequest)
                && Objects.equals(deliveryMissedRequest, other.deliveryMissedRequest);
    }

    @Override
    public int hashCode() {
        return Objects.hash(processType, device, deliveryRejectRequest, deliveryReturnRequest, deliveryMissedRequest);
    }

    @Override
    public String toString() {
        return "TerminalRequest(processType=" + processType
                + ", device=" + device
                + ", deliveryRejectRequest=" + deliveryRejectRequest
                + ", deliveryReturnRequest=" + deliveryReturnRequest
                + ", deliveryMissedRequest=" + deliveryMissedRequest + ")";
    }
}
