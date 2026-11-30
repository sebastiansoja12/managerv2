package com.warehouse.terminal.model;

import jakarta.xml.bind.annotation.XmlAccessType;
import jakarta.xml.bind.annotation.XmlAccessorType;
import jakarta.xml.bind.annotation.XmlElement;
import jakarta.xml.bind.annotation.XmlRootElement;

@XmlRootElement(name = "DeliveryReturnRequest")
@XmlAccessorType(XmlAccessType.FIELD)
public class DeliveryReturnRequestDto {

    @XmlElement(name = "DeliveryReturnDetail")
    private DeliveryReturnDetail deliveryReturnDetail;

    public DeliveryReturnRequestDto() {
    }

    public DeliveryReturnRequestDto(final DeliveryReturnDetail deliveryReturnDetail) {
        this.deliveryReturnDetail = deliveryReturnDetail;
    }

    public DeliveryReturnDetail getDeliveryReturnDetail() {
        return deliveryReturnDetail;
    }

    public void setDeliveryReturnDetail(final DeliveryReturnDetail deliveryReturnDetail) {
        this.deliveryReturnDetail = deliveryReturnDetail;
    }
}
