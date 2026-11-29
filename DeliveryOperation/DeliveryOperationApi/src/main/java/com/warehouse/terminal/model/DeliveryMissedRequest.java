package com.warehouse.terminal.model;

import java.util.List;
import java.util.Objects;

import jakarta.xml.bind.annotation.*;

@XmlRootElement(name = "DeliveryMissedRequest")
@XmlAccessorType(XmlAccessType.FIELD)
public class DeliveryMissedRequest {

    @XmlElementWrapper(name = "DeliveryMissedDetails")
    @XmlElement(name = "DeliveryMissedDetail")
    private List<DeliveryMissedDetail> deliveryMissedDetails;

    public DeliveryMissedRequest() {
    }

    public DeliveryMissedRequest(final List<DeliveryMissedDetail> deliveryMissedDetails) {
        this.deliveryMissedDetails = deliveryMissedDetails;
    }

    public List<DeliveryMissedDetail> getDeliveryMissedDetails() {
        return deliveryMissedDetails;
    }

    public void setDeliveryMissedDetails(final List<DeliveryMissedDetail> deliveryMissedDetails) {
        this.deliveryMissedDetails = deliveryMissedDetails;
    }

    @Override
    public boolean equals(final Object o) {
        if (this == o) {
            return true;
        }
        if (!(o instanceof DeliveryMissedRequest other)) {
            return false;
        }
        return Objects.equals(deliveryMissedDetails, other.deliveryMissedDetails);
    }

    @Override
    public int hashCode() {
        return Objects.hash(deliveryMissedDetails);
    }

    @Override
    public String toString() {
        return "DeliveryMissedRequest(deliveryMissedDetails=" + deliveryMissedDetails + ")";
    }
}
