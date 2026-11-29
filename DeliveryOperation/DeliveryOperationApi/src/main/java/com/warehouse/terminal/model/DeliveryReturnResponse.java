package com.warehouse.terminal.model;

import jakarta.xml.bind.annotation.*;

import java.util.List;
import java.util.Objects;

@XmlRootElement(name = "DeliveryReturnResponse")
@XmlAccessorType(XmlAccessType.FIELD)
public class DeliveryReturnResponse {
    
	@XmlElementWrapper(name = "DeliveryReturnResponseDetails")
	@XmlElement(name = "DeliveryReturnResponseDetail")
	private List<DeliveryReturnResponseDetail> deliveryReturnResponseDetails;

	public DeliveryReturnResponse() {
	}

	public DeliveryReturnResponse(final List<DeliveryReturnResponseDetail> deliveryReturnResponseDetails) {
		this.deliveryReturnResponseDetails = deliveryReturnResponseDetails;
	}

	public List<DeliveryReturnResponseDetail> getDeliveryReturnResponseDetails() {
		return deliveryReturnResponseDetails;
	}

	public void setDeliveryReturnResponseDetails(final List<DeliveryReturnResponseDetail> deliveryReturnResponseDetails) {
		this.deliveryReturnResponseDetails = deliveryReturnResponseDetails;
	}

	@Override
	public boolean equals(final Object o) {
		if (this == o) {
			return true;
		}
		if (!(o instanceof DeliveryReturnResponse other)) {
			return false;
		}
		return Objects.equals(deliveryReturnResponseDetails, other.deliveryReturnResponseDetails);
	}

	@Override
	public int hashCode() {
		return Objects.hash(deliveryReturnResponseDetails);
	}

	@Override
	public String toString() {
		return "DeliveryReturnResponse(deliveryReturnResponseDetails=" + deliveryReturnResponseDetails + ")";
	}
}
