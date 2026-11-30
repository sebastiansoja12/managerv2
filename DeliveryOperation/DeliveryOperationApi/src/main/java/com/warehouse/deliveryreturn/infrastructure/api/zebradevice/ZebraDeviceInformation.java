package com.warehouse.deliveryreturn.infrastructure.api.zebradevice;

import jakarta.xml.bind.annotation.XmlAccessType;
import jakarta.xml.bind.annotation.XmlAccessorType;
import jakarta.xml.bind.annotation.XmlElement;
import jakarta.xml.bind.annotation.XmlRootElement;

@XmlRootElement(name = "ZebraDeviceInformation")
@XmlAccessorType(XmlAccessType.FIELD)
public class ZebraDeviceInformation {

    @XmlElement(name = "Version")
    private String version;

    @XmlElement(name = "ZebraID")
    private Long zebraId;

    @XmlElement(name = "ResponsibleUser")
    private String username;

    @XmlElement(name = "DepotCode")
    private String depotCode;

    public ZebraDeviceInformation() {
    }

    public ZebraDeviceInformation(final String version,
                                  final Long zebraId,
                                  final String username,
                                  final String depotCode) {
        this.version = version;
        this.zebraId = zebraId;
        this.username = username;
        this.depotCode = depotCode;
    }

    public String getVersion() {
        return version;
    }

    public Long getZebraId() {
        return zebraId;
    }

    public String getUsername() {
        return username;
    }

    public String getDepotCode() {
        return depotCode;
    }

    public void setVersion(final String version) {
        this.version = version;
    }

    public void setZebraId(final Long zebraId) {
        this.zebraId = zebraId;
    }

    public void setUsername(final String username) {
        this.username = username;
    }

    public void setDepotCode(final String depotCode) {
        this.depotCode = depotCode;
    }
}
