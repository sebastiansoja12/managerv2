package com.warehouse.terminal.model;

import jakarta.xml.bind.annotation.*;

import java.util.List;
import java.util.Objects;

@XmlRootElement(name = "DeliveryReturnRequest")
@XmlAccessorType(XmlAccessType.FIELD)
public class DeliveryReturnRequest {

    @XmlElementWrapper(name = "DeliveryReturnDetails")
    @XmlElement(name = "DeliveryReturnDetail")
    private List<DeliveryReturnDetail> deliveryReturnDetails;

    public DeliveryReturnRequest() {
    }

    public DeliveryReturnRequest(final List<DeliveryReturnDetail> deliveryReturnDetails) {
        this.deliveryReturnDetails = deliveryReturnDetails;
    }

    public List<DeliveryReturnDetail> getDeliveryReturnDetails() {
        return deliveryReturnDetails;
    }

    public void setDeliveryReturnDetails(final List<DeliveryReturnDetail> deliveryReturnDetails) {
        this.deliveryReturnDetails = deliveryReturnDetails;
    }

    @Override
    public boolean equals(final Object o) {
        if (this == o) {
            return true;
        }
        if (!(o instanceof DeliveryReturnRequest other)) {
            return false;
        }
        return Objects.equals(deliveryReturnDetails, other.deliveryReturnDetails);
    }

    @Override
    public int hashCode() {
        return Objects.hash(deliveryReturnDetails);
    }

    @Override
    public String toString() {
        return "DeliveryReturnRequest(deliveryReturnDetails=" + deliveryReturnDetails + ")";
    }
}
