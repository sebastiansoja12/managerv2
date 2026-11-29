package com.warehouse.tools.routelog;

import org.springframework.boot.context.properties.ConfigurationProperties;

@ConfigurationProperties(prefix = "routelog")
public class RouteTrackerLogProperties {
    private String url;
    private String endpoint;
    private String initialize;
    private String returnTrackRequest;
    private String deliveryReturnRequest;
    private String terminalVersionInformation;
    private String terminalIdInformation;
    private String supplierCode;
    private String depotCode;
    private String username;
    private String delivery;
    private String terminalRequest;
    private String shipment;
    private String shipmentPerson;

    public String getUrl() {
        return url;
    }

    public String getEndpoint() {
        return endpoint;
    }

    public String getInitialize() {
        return initialize;
    }

    public String getReturnTrackRequest() {
        return returnTrackRequest;
    }

    public String getDeliveryReturnRequest() {
        return deliveryReturnRequest;
    }

    public String getTerminalVersionInformation() {
        return terminalVersionInformation;
    }

    public String getTerminalIdInformation() {
        return terminalIdInformation;
    }

    public String getSupplierCode() {
        return supplierCode;
    }

    public String getDepotCode() {
        return depotCode;
    }

    public String getUsername() {
        return username;
    }

    public String getDelivery() {
        return delivery;
    }

    public String getTerminalRequest() {
        return terminalRequest;
    }

    public String getShipment() {
        return shipment;
    }

    public String getShipmentPerson() {
        return shipmentPerson;
    }

    public void setUrl(final String url) {
        this.url = url;
    }

    public void setEndpoint(final String endpoint) {
        this.endpoint = endpoint;
    }

    public void setInitialize(final String initialize) {
        this.initialize = initialize;
    }

    public void setReturnTrackRequest(final String returnTrackRequest) {
        this.returnTrackRequest = returnTrackRequest;
    }

    public void setDeliveryReturnRequest(final String deliveryReturnRequest) {
        this.deliveryReturnRequest = deliveryReturnRequest;
    }

    public void setTerminalVersionInformation(final String terminalVersionInformation) {
        this.terminalVersionInformation = terminalVersionInformation;
    }

    public void setTerminalIdInformation(final String terminalIdInformation) {
        this.terminalIdInformation = terminalIdInformation;
    }

    public void setSupplierCode(final String supplierCode) {
        this.supplierCode = supplierCode;
    }

    public void setDepotCode(final String depotCode) {
        this.depotCode = depotCode;
    }

    public void setUsername(final String username) {
        this.username = username;
    }

    public void setDelivery(final String delivery) {
        this.delivery = delivery;
    }

    public void setTerminalRequest(final String terminalRequest) {
        this.terminalRequest = terminalRequest;
    }

    public void setShipment(final String shipment) {
        this.shipment = shipment;
    }

    public void setShipmentPerson(final String shipmentPerson) {
        this.shipmentPerson = shipmentPerson;
    }
}
