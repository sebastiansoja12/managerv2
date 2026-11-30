package com.warehouse.terminal.model;

import java.util.List;
import java.util.Objects;

import jakarta.xml.bind.annotation.*;

@XmlRootElement(name = "DeliveryRejectResponse")
@XmlAccessorType(XmlAccessType.FIELD)
public class DeliveryRejectResponse {

    @XmlElementWrapper(name = "DeliveryRejectResponseDetails")
    @XmlElement(name = "DeliveryRejectResponseDetail")
    private List<DeliveryRejectResponseDetail> deliveryRejectResponseDetails;

    public DeliveryRejectResponse() {
    }

    public DeliveryRejectResponse(final List<DeliveryRejectResponseDetail> deliveryRejectResponseDetails) {
        this.deliveryRejectResponseDetails = deliveryRejectResponseDetails;
    }

    public List<DeliveryRejectResponseDetail> getDeliveryRejectResponseDetails() {
        return deliveryRejectResponseDetails;
    }

    public void setDeliveryRejectResponseDetails(final List<DeliveryRejectResponseDetail> deliveryRejectResponseDetails) {
        this.deliveryRejectResponseDetails = deliveryRejectResponseDetails;
    }

    @Override
    public boolean equals(final Object o) {
        if (this == o) {
            return true;
        }
        if (!(o instanceof DeliveryRejectResponse other)) {
            return false;
        }
        return Objects.equals(deliveryRejectResponseDetails, other.deliveryRejectResponseDetails);
    }

    @Override
    public int hashCode() {
        return Objects.hash(deliveryRejectResponseDetails);
    }

    @Override
    public String toString() {
        return "DeliveryRejectResponse(deliveryRejectResponseDetails=" + deliveryRejectResponseDetails + ")";
    }
}
