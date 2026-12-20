package com.warehouse.deliverymissed.infrastructure.adapter.primary;

import com.warehouse.commonassets.identificator.ProcessId;
import com.warehouse.commonassets.identificator.ShipmentId;
import com.warehouse.deliverymissed.DeliveryMissedService;
import com.warehouse.deliverymissed.application.port.primary.DeliveryMissedPort;
import com.warehouse.deliverymissed.application.port.primary.command.DeliveryMissedRequest;
import com.warehouse.deliverymissed.application.port.primary.result.DeliveryMissedResponse;
import com.warehouse.deliverymissed.dto.DeliveryMissedRequestDto;
import com.warehouse.deliverymissed.dto.DeliveryMissedResponseDto;
import com.warehouse.deliverymissed.infrastructure.adapter.primary.mapper.DeliveryMissedRequestMapper;
import com.warehouse.deliverymissed.infrastructure.adapter.primary.mapper.DeliveryMissedResponseMapper;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

import static org.mapstruct.factory.Mappers.getMapper;

@Component
public class DeliveryMissedAdapter implements DeliveryMissedService {

    private static final Logger log = LoggerFactory.getLogger(DeliveryMissedAdapter.class);

    private final DeliveryMissedRequestMapper requestMapper = getMapper(DeliveryMissedRequestMapper.class);

    private final DeliveryMissedResponseMapper responseMapper = getMapper(DeliveryMissedResponseMapper.class);

    private final DeliveryMissedPort deliveryMissedPort;

    public DeliveryMissedAdapter(final DeliveryMissedPort deliveryMissedPort) {
        this.deliveryMissedPort = deliveryMissedPort;
    }

    @Override
    public DeliveryMissedResponseDto processDeliveryMiss(final DeliveryMissedRequestDto deliveryMissedRequest) {
        final DeliveryMissedRequest request = requestMapper.map(deliveryMissedRequest);
        final DeliveryMissedResponse response = deliveryMissedPort.process(request);
        return responseMapper.map(response);
    }

    @Override
    public boolean isAttemptLimitReached(final ProcessId processId, final ShipmentId shipmentId) {
        return deliveryMissedPort.isAttemptLimitReached(processId, shipmentId);
    }
}
