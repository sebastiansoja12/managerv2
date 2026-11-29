package com.warehouse.deliveryreturn.infrastructure.api.response;

import java.util.List;

import jakarta.xml.bind.annotation.*;

@XmlRootElement(name = "ZebraDeliveryReturnResponse")
@XmlAccessorType(XmlAccessType.FIELD)
public class ZebraDeliveryReturnResponse {

    @XmlElementWrapper(name = "DeliveryReturnResponses")
	@XmlElement(name = "DeliveryReturnResponse")
    private List<DeliveryReturnResponseDetail> deliveryReturnResponses;

    @XmlElement(name = "SupplierCode")
    private String supplierCode;

    @XmlElement(name = "DepotCode")
    private String depotCode;

    public ZebraDeliveryReturnResponse() {
    }

    public ZebraDeliveryReturnResponse(final List<DeliveryReturnResponseDetail> deliveryReturnResponses,
                                       final String supplierCode,
                                       final String depotCode) {
        this.deliveryReturnResponses = deliveryReturnResponses;
        this.supplierCode = supplierCode;
        this.depotCode = depotCode;
    }

    public List<DeliveryReturnResponseDetail> getDeliveryReturnResponses() {
        return deliveryReturnResponses;
    }

    public String getSupplierCode() {
        return supplierCode;
    }

    public String getDepotCode() {
        return depotCode;
    }

    public void setDeliveryReturnResponses(final List<DeliveryReturnResponseDetail> deliveryReturnResponses) {
        this.deliveryReturnResponses = deliveryReturnResponses;
    }

    public void setSupplierCode(final String supplierCode) {
        this.supplierCode = supplierCode;
    }

    public void setDepotCode(final String depotCode) {
        this.depotCode = depotCode;
    }
}
