package com.warehouse.shipment.infrastructure.adapter.secondary;

import com.warehouse.commonassets.identificator.ShipmentId;
import com.warehouse.commonassets.resilience.ServiceUnavailableException;
import com.warehouse.exceptionhandler.exception.RestException;
import com.warehouse.returning.api.ReturningApiService;
import com.warehouse.returning.api.dto.ReturnDetailsDto;
import com.warehouse.shipment.application.port.secondary.ReturningServicePort;
import com.warehouse.shipment.domain.exception.ReturnDetailsUnavailableException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.web.client.RestClientException;

import java.util.Optional;

public class ReturningServiceClient implements ReturningServicePort {
    private static final Logger log = LoggerFactory.getLogger(ReturningServiceClient.class);

    private final ReturningApiService returningApiService;

    public ReturningServiceClient(final ReturningApiService returningApiService) {
        this.returningApiService = returningApiService;
    }

    @Override
    public Optional<ReturnDetailsDto> findReturnByShipmentId(final ShipmentId shipmentId) {
        try {
            return returningApiService.findByShipmentId(shipmentId);
        } catch (final RestException | RestClientException | ServiceUnavailableException exception) {
            log.warn("Return details unavailable for shipment {}: {}", shipmentId.getValue(), exception.getMessage());
            throw new ReturnDetailsUnavailableException("Return details are unavailable", exception);
        }
    }
}
