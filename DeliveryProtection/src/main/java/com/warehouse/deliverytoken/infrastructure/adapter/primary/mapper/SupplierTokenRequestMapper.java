package com.warehouse.deliverytoken.infrastructure.adapter.primary.mapper;

import com.warehouse.deliverytoken.domain.model.DeliveryTokenRequest;
import com.warehouse.deliverytoken.domain.vo.Delivery;
import com.warehouse.deliverytoken.domain.vo.DeliveryPackageRequest;
import com.warehouse.deliverytoken.domain.vo.Parcel;
import com.warehouse.deliverytoken.domain.vo.Supplier;
import com.warehouse.deliverytoken.infrastructure.adapter.primary.api.dto.DeliveryPackageRequestDto;
import com.warehouse.deliverytoken.infrastructure.adapter.primary.api.dto.DeliveryTokenRequestDto;
import com.warehouse.deliverytoken.infrastructure.adapter.primary.api.dto.SupplierDto;

public class SupplierTokenRequestMapper {

    public DeliveryPackageRequest map(final DeliveryPackageRequestDto request) {
        return new DeliveryPackageRequest(new Parcel(request.getParcelId().getValue(), null, null, null),
                new Delivery(request.getDelivery().getId()));
    }

    public DeliveryTokenRequest map(final DeliveryTokenRequestDto supplierTokenRequest) {
        return new DeliveryTokenRequest(supplierTokenRequest.getDeliveryPackageRequests()
                .stream()
                .map(this::map)
                .toList(), map(supplierTokenRequest.getSupplier()));
    }

    public Supplier map(final SupplierDto supplier) {
        return new Supplier(supplier.getSupplierCode());
    }
}
