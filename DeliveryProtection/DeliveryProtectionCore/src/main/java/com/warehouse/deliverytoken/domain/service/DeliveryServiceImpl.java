package com.warehouse.deliverytoken.domain.service;

import com.warehouse.deliverytoken.domain.model.*;
import com.warehouse.deliverytoken.domain.port.secondary.DeliveryTokenServicePort;
import com.warehouse.deliverytoken.domain.vo.DeliveryTokenResponse;
import com.warehouse.deliverytoken.domain.vo.Parcel;

import java.util.List;

public class DeliveryServiceImpl implements DeliveryService {

    private final DeliveryTokenServicePort deliveryTokenServicePort;

    public DeliveryServiceImpl(final DeliveryTokenServicePort deliveryTokenServicePort) {
        this.deliveryTokenServicePort = deliveryTokenServicePort;
    }

    @Override
    public DeliveryTokenResponse protect(DeliveryTokenRequest request, List<Parcel> parcels) {
        request.assignParcelValuesToDeliveryPackages(parcels);
        return deliveryTokenServicePort.protect(request);
    }
}
