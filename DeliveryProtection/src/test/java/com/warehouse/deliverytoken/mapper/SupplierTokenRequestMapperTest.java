package com.warehouse.deliverytoken.mapper;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.util.List;

import org.junit.jupiter.api.Test;

import com.warehouse.deliverytoken.domain.vo.DeliveryPackageRequest;
import com.warehouse.deliverytoken.domain.model.DeliveryTokenRequest;
import com.warehouse.deliverytoken.infrastructure.adapter.primary.api.dto.*;
import com.warehouse.deliverytoken.infrastructure.adapter.primary.mapper.SupplierTokenRequestMapper;

public class SupplierTokenRequestMapperTest {

    private final SupplierTokenRequestMapper mapper = new SupplierTokenRequestMapper();

    @Test
    void shouldMap() {
        final DeliveryPackageRequestDto request = createDeliveryPackageRequestDto();
        final DeliveryPackageRequest deliveryPackageRequest = mapper.map(request);
        assertEquals(request.delivery().id(), deliveryPackageRequest.delivery().id());
        assertEquals(request.parcelId().value(), deliveryPackageRequest.parcel().id());
    }

    @Test
    void shouldMapDeliveryTokenRequest() {
        final DeliveryTokenRequestDto request = new DeliveryTokenRequestDto(
                List.of(createDeliveryPackageRequestDto()), new SupplierDto("abc"));
        final DeliveryTokenRequest deliveryTokenRequest = mapper.map(request);
        assertEquals(request.deliveryPackageRequests().get(0).delivery().id(),
                deliveryTokenRequest.getDeliveryPackageRequests().get(0).delivery().id());
    }

    private DeliveryPackageRequestDto createDeliveryPackageRequestDto() {
        return new DeliveryPackageRequestDto(
                new DeliveryDto("1"), new ParcelIdDto(1L)
        );
    }
}
