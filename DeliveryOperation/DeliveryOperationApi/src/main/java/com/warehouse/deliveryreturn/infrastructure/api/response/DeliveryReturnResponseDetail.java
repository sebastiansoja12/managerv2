package com.warehouse.deliveryreturn.infrastructure.api.response;

import java.util.UUID;

import jakarta.xml.bind.annotation.XmlAccessType;
import jakarta.xml.bind.annotation.XmlAccessorType;
import jakarta.xml.bind.annotation.XmlElement;
import jakarta.xml.bind.annotation.XmlRootElement;

@XmlRootElement(name = "DeliveryReturnResponseDetail")
@XmlAccessorType(XmlAccessType.FIELD)
public class DeliveryReturnResponseDetail {

    @XmlElement(name = "DeliveryID")
    private UUID id;
    @XmlElement(name = "ParcelID")
    private Long parcelId;
    @XmlElement(name = "DeliveryStatus")
    private String deliveryStatus;
    @XmlElement(name = "ReturnToken")
    private String returnToken;
    @XmlElement(name = "UpdateStatus")
    private UpdateStatus updateStatus;

    public DeliveryReturnResponseDetail() {
    }

    public DeliveryReturnResponseDetail(final UUID id,
                                        final Long parcelId,
                                        final String deliveryStatus,
                                        final String returnToken,
                                        final UpdateStatus updateStatus) {
        this.id = id;
        this.parcelId = parcelId;
        this.deliveryStatus = deliveryStatus;
        this.returnToken = returnToken;
        this.updateStatus = updateStatus;
    }

    public UUID getId() {
        return id;
    }

    public Long getParcelId() {
        return parcelId;
    }

    public String getDeliveryStatus() {
        return deliveryStatus;
    }

    public String getReturnToken() {
        return returnToken;
    }

    public UpdateStatus getUpdateStatus() {
        return updateStatus;
    }

    public void setId(final UUID id) {
        this.id = id;
    }

    public void setParcelId(final Long parcelId) {
        this.parcelId = parcelId;
    }

    public void setDeliveryStatus(final String deliveryStatus) {
        this.deliveryStatus = deliveryStatus;
    }

    public void setReturnToken(final String returnToken) {
        this.returnToken = returnToken;
    }

    public void setUpdateStatus(final UpdateStatus updateStatus) {
        this.updateStatus = updateStatus;
    }
}
