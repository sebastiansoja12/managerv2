package com.warehouse.deliveryreturn.infrastructure.adapter.secondary;

import java.time.LocalDateTime;

import org.springframework.http.MediaType;
import org.springframework.web.client.RestClient;

import com.warehouse.auth.CurrentUserApiService;
import com.warehouse.commonassets.enumeration.ProcessType;
import com.warehouse.commonassets.enumeration.ServiceType;
import com.warehouse.deliveryreturn.application.port.secondary.ReturnTokenServicePort;
import com.warehouse.deliveryreturn.domain.vo.ReturnTokenValidationRequest;
import com.warehouse.deliveryreturn.domain.vo.ReturnTokenValidationResult;
import com.warehouse.deliveryreturn.infrastructure.adapter.secondary.api.dto.ReturnTokenValidationRequestDto;
import com.warehouse.deliveryreturn.infrastructure.adapter.secondary.api.dto.ReturnTokenValidationResponseDto;
import com.warehouse.process.ProcessHubEventPublisher;
import com.warehouse.process.infrastructure.event.ReturnTokenValidationCommunicationEvent;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class ReturnTokenServiceAdapter implements ReturnTokenServicePort {

    private static final Logger log = LoggerFactory.getLogger(ReturnTokenServiceAdapter.class);

    private final RestClient returningTrackManagerClient;

    private final ProcessHubEventPublisher processHubEventPublisher;

    private final CurrentUserApiService currentUserApiService;

    public ReturnTokenServiceAdapter(final RestClient returningTrackManagerClient,
                                     final ProcessHubEventPublisher processHubEventPublisher,
                                     final CurrentUserApiService currentUserApiService) {
        this.returningTrackManagerClient = returningTrackManagerClient;
        this.processHubEventPublisher = processHubEventPublisher;
        this.currentUserApiService = currentUserApiService;
    }

    @Override
    public ReturnTokenValidationResult validate(final ReturnTokenValidationRequest request) {
        final ReturnTokenValidationRequestDto requestDto = new ReturnTokenValidationRequestDto(
                request.shipmentId().getValue(),
                request.returnToken() != null ? request.returnToken().value() : null,
                request.processId() != null ? request.processId().value() : null
        );
        final String requestLog = formatValidationRequest(requestDto);
        try {
            final ReturnTokenValidationResponseDto response = returningTrackManagerClient
                    .post()
                    .uri("/v1/api/returns/token/validate")
                    .body(requestDto)
                    .header("Authorization", "Bearer " + currentUserApiService.getCurrentUserAuthentication().jwtToken())
                    .contentType(MediaType.APPLICATION_JSON)
                    .retrieve()
                    .body(ReturnTokenValidationResponseDto.class);
            final ReturnTokenValidationResult result = map(response, request);
            publishCommunication(request, requestLog, formatValidationResponse(response), null);
            return result;
        } catch (final RuntimeException ex) {
            log.error("Error while validating return token for shipment {}", request.shipmentId().getValue(), ex);
            publishCommunication(request, requestLog, null, ex.getMessage());
            return ReturnTokenValidationResult.invalid(request.shipmentId());
        }
    }

    private ReturnTokenValidationResult map(final ReturnTokenValidationResponseDto response,
                                            final ReturnTokenValidationRequest request) {
        if (response == null) {
            return ReturnTokenValidationResult.invalid(request.shipmentId());
        }
        return new ReturnTokenValidationResult(request.shipmentId(), response.valid(), response.message());
    }

    private void publishCommunication(final ReturnTokenValidationRequest request,
                                      final String requestLog,
                                      final String responseLog,
                                      final String faultDescription) {
        processHubEventPublisher.publish(new ReturnTokenValidationCommunicationEvent(
                request.processId(),
                ServiceType.DELIVERY_OPERATION,
                ServiceType.RETURNING_TRACK_MANAGER,
                ProcessType.RETURN,
                LocalDateTime.now(),
                requestLog,
                responseLog,
                faultDescription
        ));
    }

    private String formatValidationRequest(final ReturnTokenValidationRequestDto request) {
        return "ReturnTokenValidationRequest{processId=%s, shipmentId=%s, returnToken=******}"
                .formatted(request.processId(), request.shipmentId());
    }

    private String formatValidationResponse(final ReturnTokenValidationResponseDto response) {
        if (response == null) {
            return null;
        }
        return "ReturnTokenValidationResponse{shipmentId=%s, valid=%s, message=%s}"
                .formatted(response.shipmentId(), response.valid(), response.message());
    }
}
