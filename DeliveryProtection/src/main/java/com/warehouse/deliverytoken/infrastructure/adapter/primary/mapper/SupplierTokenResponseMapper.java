package com.warehouse.deliverytoken.infrastructure.adapter.primary.mapper;

import java.util.List;
import java.util.UUID;

import com.warehouse.deliverytoken.domain.vo.DeliveryPackageResponse;
import com.warehouse.deliverytoken.domain.vo.DeliveryTokenResponse;
import com.warehouse.deliverytoken.infrastructure.adapter.primary.api.dto.DeliveryTokenResponseDto;
import com.warehouse.deliverytoken.infrastructure.adapter.primary.api.dto.SupplierSignatureDto;

public class SupplierTokenResponseMapper {

    public DeliveryTokenResponseDto map(final DeliveryTokenResponse response) {
        return new DeliveryTokenResponseDto(map(response.packageResponses()), response.supplierCode());
    }

    public List<SupplierSignatureDto> map(final List<DeliveryPackageResponse> deliveryPackageResponses) {
        return deliveryPackageResponses.stream()
                .map(this::map)
                .toList();
    }

    public SupplierSignatureDto map(final DeliveryPackageResponse deliveryPackageResponse) {
        return new SupplierSignatureDto(
                UUID.fromString(deliveryPackageResponse.protectedDelivery().deliveryId()),
                deliveryPackageResponse.parcel().id(),
                deliveryPackageResponse.protectedDelivery().protectionToken());
    }
}
