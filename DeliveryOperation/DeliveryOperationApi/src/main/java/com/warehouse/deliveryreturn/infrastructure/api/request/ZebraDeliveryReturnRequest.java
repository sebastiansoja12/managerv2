package com.warehouse.deliveryreturn.infrastructure.api.request;

import java.util.List;

import com.warehouse.terminal.model.DeliveryReturnDetail;
import com.warehouse.deliveryreturn.infrastructure.api.zebradevice.ZebraDeviceInformation;

import jakarta.xml.bind.annotation.*;

@XmlRootElement(name = "ZebraDeliveryReturnRequest")
@XmlAccessorType(XmlAccessType.FIELD)
public class ZebraDeliveryReturnRequest {

    @XmlElement(name = "ProcessType")
    private ProcessType processType;

    @XmlElement(name = "ZebraDeviceInformation")
    private ZebraDeviceInformation zebraDeviceInformation;

    @XmlElementWrapper(name = "DeliveryReturnDetails")
    @XmlElement(name = "DeliveryReturnDetail")
    private List<DeliveryReturnDetail> deliveryReturnDetails;

    public ZebraDeliveryReturnRequest() {
    }

    public ZebraDeliveryReturnRequest(final ProcessType processType,
                                      final ZebraDeviceInformation zebraDeviceInformation,
                                      final List<DeliveryReturnDetail> deliveryReturnDetails) {
        this.processType = processType;
        this.zebraDeviceInformation = zebraDeviceInformation;
        this.deliveryReturnDetails = deliveryReturnDetails;
    }

    public ProcessType getProcessType() {
        return processType;
    }

    public ZebraDeviceInformation getZebraDeviceInformation() {
        return zebraDeviceInformation;
    }

    public List<DeliveryReturnDetail> getDeliveryReturnDetails() {
        return deliveryReturnDetails;
    }

    public void setProcessType(final ProcessType processType) {
        this.processType = processType;
    }

    public void setZebraDeviceInformation(final ZebraDeviceInformation zebraDeviceInformation) {
        this.zebraDeviceInformation = zebraDeviceInformation;
    }

    public void setDeliveryReturnDetails(final List<DeliveryReturnDetail> deliveryReturnDetails) {
        this.deliveryReturnDetails = deliveryReturnDetails;
    }
}
