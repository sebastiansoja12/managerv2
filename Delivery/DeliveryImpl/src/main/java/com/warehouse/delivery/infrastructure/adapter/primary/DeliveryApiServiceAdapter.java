package com.warehouse.delivery.infrastructure.adapter.primary;

import java.util.Optional;

import com.warehouse.delivery.api.DeliveryApiService;
import com.warehouse.delivery.api.dto.DeliveryDto;
import com.warehouse.delivery.api.dto.DeliveryTargetDto;
import com.warehouse.delivery.api.dto.RecipientSignatureDto;
import com.warehouse.delivery.application.port.primary.DeliveryPort;
import com.warehouse.delivery.application.port.primary.DeliverySignaturePort;
import com.warehouse.delivery.infrastructure.adapter.primary.mapper.DeliveryApiDtoMapper;

public class DeliveryApiServiceAdapter implements DeliveryApiService {

    private final DeliveryPort deliveryPort;
    private final DeliverySignaturePort deliverySignaturePort;
    private final DeliveryApiDtoMapper mapper;

    public DeliveryApiServiceAdapter(final DeliveryPort deliveryPort,
                                     final DeliverySignaturePort deliverySignaturePort,
                                     final DeliveryApiDtoMapper mapper) {
        this.deliveryPort = deliveryPort;
        this.deliverySignaturePort = deliverySignaturePort;
        this.mapper = mapper;
    }

    @Override
    public Optional<DeliveryDto> findActiveDelivery(final DeliveryTargetDto target) {
        return this.deliveryPort.findActiveDelivery(this.mapper.map(target)).map(this.mapper::map);
    }

    @Override
    public Optional<DeliveryDto> findLatestDelivery(final DeliveryTargetDto target) {
        return this.deliveryPort.findLatestDeliveryIfPresent(this.mapper.map(target)).map(this.mapper::map);
    }

    @Override
    public DeliveryDto getLatestDelivery(final DeliveryTargetDto target) {
        return this.mapper.map(this.deliveryPort.findLatestDelivery(this.mapper.map(target)));
    }

    @Override
    public void registerRecipientSignature(final RecipientSignatureDto recipientSignature) {
        this.deliverySignaturePort.registerRecipientSignature(this.mapper.map(recipientSignature));
    }
}
