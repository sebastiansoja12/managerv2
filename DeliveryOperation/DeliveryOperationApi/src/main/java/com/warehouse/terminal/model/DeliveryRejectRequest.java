package com.warehouse.terminal.model;

import java.util.List;
import java.util.Objects;

import jakarta.xml.bind.annotation.*;

@XmlRootElement(name = "DeliveryRejectRequest")
@XmlAccessorType(XmlAccessType.FIELD)
public class DeliveryRejectRequest {

    @XmlElementWrapper(name = "DeliveryRejectDetails")
    @XmlElement(name = "DeliveryRejectDetail")
    private List<DeliveryRejectDetail> deliveryRejectDetails;

    public DeliveryRejectRequest() {
    }

    public DeliveryRejectRequest(final List<DeliveryRejectDetail> deliveryRejectDetails) {
        this.deliveryRejectDetails = deliveryRejectDetails;
    }

    public List<DeliveryRejectDetail> getDeliveryRejectDetails() {
        return deliveryRejectDetails;
    }

    public void setDeliveryRejectDetails(final List<DeliveryRejectDetail> deliveryRejectDetails) {
        this.deliveryRejectDetails = deliveryRejectDetails;
    }

    @Override
    public boolean equals(final Object o) {
        if (this == o) {
            return true;
        }
        if (!(o instanceof DeliveryRejectRequest other)) {
            return false;
        }
        return Objects.equals(deliveryRejectDetails, other.deliveryRejectDetails);
    }

    @Override
    public int hashCode() {
        return Objects.hash(deliveryRejectDetails);
    }

    @Override
    public String toString() {
        return "DeliveryRejectRequest(deliveryRejectDetails=" + deliveryRejectDetails + ")";
    }
}