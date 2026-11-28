package com.warehouse.deliverytoken.domain.port.primary;

import com.warehouse.deliverytoken.domain.exception.MissingParcelIdException;
import com.warehouse.deliverytoken.domain.vo.Parcel;
import com.warehouse.deliverytoken.domain.vo.ParcelId;
import com.warehouse.deliverytoken.domain.model.DeliveryTokenRequest;
import com.warehouse.deliverytoken.domain.vo.DeliveryTokenResponse;
import com.warehouse.deliverytoken.domain.port.secondary.ParcelServicePort;
import com.warehouse.deliverytoken.domain.service.DeliveryService;

import java.util.List;

public class DeliveryTokenPortImpl implements DeliveryTokenPort {

    private final DeliveryService service;

    private final ParcelServicePort parcelServicePort;

    public DeliveryTokenPortImpl(final DeliveryService service, final ParcelServicePort parcelServicePort) {
        this.service = service;
        this.parcelServicePort = parcelServicePort;
    }

    @Override
    public DeliveryTokenResponse protect(DeliveryTokenRequest request) {


        final boolean requestValidation = request.validateDeliveryPackage();

        if (requestValidation) {
            throw new MissingParcelIdException("Missing parcel in request");
        }

        final List<ParcelId> parcelIds = request.extractParcelIds();

        final List<Parcel> parcels = parcelIds.stream()
                .map(parcelServicePort::downloadParcel)
                .toList();

        return service.protect(request, parcels);
    }
}
