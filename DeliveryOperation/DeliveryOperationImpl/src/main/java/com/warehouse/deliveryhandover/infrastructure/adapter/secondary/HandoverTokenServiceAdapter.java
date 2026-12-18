package com.warehouse.deliveryhandover.infrastructure.adapter.secondary;

import java.time.Instant;
import java.util.Map;
import java.util.Optional;

import org.springframework.http.MediaType;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.HttpServerErrorException;
import org.springframework.web.client.ResourceAccessException;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;

import com.warehouse.auth.CurrentUserApiService;
import com.warehouse.commonassets.enumeration.ProcessType;
import com.warehouse.commonassets.enumeration.ServiceType;
import com.warehouse.commonassets.identificator.ProcessId;
import com.warehouse.commonassets.identificator.ShipmentId;
import com.warehouse.commonassets.resilience.ResilientCallExecutor;
import com.warehouse.commonassets.resilience.ServiceUnavailableException;
import com.warehouse.deliveryhandover.application.port.secondary.HandoverTokenServicePort;
import com.warehouse.deliveryhandover.domain.enumeration.HandoverTokenCheck;
import com.warehouse.deliveryhandover.domain.vo.HandoverCode;
import com.warehouse.deliveryhandover.infrastructure.adapter.secondary.api.HandoverTokenRedeemRequestDto;
import com.warehouse.deliveryhandover.infrastructure.adapter.secondary.api.HandoverTokenRedeemResponseDto;
import com.warehouse.deliveryhandover.infrastructure.adapter.secondary.api.HandoverTokenVerificationRequestLogDto;
import com.warehouse.deliveryhandover.infrastructure.adapter.secondary.api.HandoverTokenVerificationResponseLogDto;
import com.warehouse.process.ProcessHubEventPublisher;
import com.warehouse.process.infrastructure.event.ServiceCall;
import com.warehouse.process.infrastructure.event.HandoverTokenVerificationCommunicationEvent;
import com.warehouse.xmlconverter.ObjectConvertToStringService;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class HandoverTokenServiceAdapter implements HandoverTokenServicePort {

    private static final Logger log = LoggerFactory.getLogger(HandoverTokenServiceAdapter.class);

    private static final String REDEEM_PATH = "/v1/api/handover-tokens/redeem";

    private static final Map<String, HandoverTokenCheck> DELIVERY_PROTECTION_RESULTS = Map.of(
            "CONFIRMED", HandoverTokenCheck.CONFIRMED,
            "NOT_ISSUED", HandoverTokenCheck.NOT_ISSUED,
            "CODE_REQUIRED", HandoverTokenCheck.CODE_REQUIRED,
            "INVALID", HandoverTokenCheck.INVALID,
            "EXPIRED", HandoverTokenCheck.EXPIRED,
            "LOCKED", HandoverTokenCheck.LOCKED);

    private final RestClient deliveryProtectionClient;

    private final ResilientCallExecutor resilientCallExecutor;

    private final ProcessHubEventPublisher processHubEventPublisher;

    private final CurrentUserApiService currentUserApiService;

    private final ObjectConvertToStringService objectConvertToStringService;

    public HandoverTokenServiceAdapter(final RestClient deliveryProtectionClient,
                                       final ResilientCallExecutor resilientCallExecutor,
                                       final ProcessHubEventPublisher processHubEventPublisher,
                                       final CurrentUserApiService currentUserApiService,
                                       final ObjectConvertToStringService objectConvertToStringService) {
        this.deliveryProtectionClient = deliveryProtectionClient;
        this.resilientCallExecutor = resilientCallExecutor;
        this.processHubEventPublisher = processHubEventPublisher;
        this.currentUserApiService = currentUserApiService;
        this.objectConvertToStringService = objectConvertToStringService;
    }

    @Override
    public HandoverTokenCheck redeem(final ProcessId processId,
                                     final ShipmentId shipmentId,
                                     final HandoverCode code,
                                     final boolean registeredOffline) {
        final HandoverTokenRedeemRequestDto requestDto = new HandoverTokenRedeemRequestDto(
                new HandoverTokenRedeemRequestDto.ShipmentIdDto(shipmentId.getValue()),
                code == null ? null : code.value());
        final Instant startedAt = Instant.now();
        final Outcome outcome = redeemInDeliveryProtection(requestDto);
        if (outcome.fault() != null) {
            log.warn("Handover code check for shipment {} in process {} gave {}: {}", shipmentId.getValue(),
                    processId.value(), outcome.check(), outcome.fault());
        }
        publishCommunication(processId, shipmentId, code != null, registeredOffline, startedAt, outcome);
        return outcome.check();
    }

    private Outcome redeemInDeliveryProtection(final HandoverTokenRedeemRequestDto requestDto) {
        final String bearerToken;
        try {
            bearerToken = currentUserApiService.getCurrentUserAuthentication().jwtToken();
        } catch (final RuntimeException exception) {
            return Outcome.refused(exception.getClass().getSimpleName());
        }
        try {
            return resilientCallExecutor.execute(() -> post(requestDto, bearerToken));
        } catch (final HttpServerErrorException exception) {
            return Outcome.unavailable("HTTP " + exception.getStatusCode().value());
        } catch (final ResourceAccessException | ServiceUnavailableException exception) {
            return Outcome.unavailable(exception.getClass().getSimpleName());
        } catch (final RestClientException exception) {
            return Outcome.refused("Unreadable response: " + exception.getClass().getSimpleName());
        }
    }

    private Outcome post(final HandoverTokenRedeemRequestDto requestDto, final String bearerToken) {
        try {
            final HandoverTokenRedeemResponseDto response = deliveryProtectionClient
                    .post()
                    .uri(REDEEM_PATH)
                    .header("Authorization", "Bearer " + bearerToken)
                    .contentType(MediaType.APPLICATION_JSON)
                    .body(requestDto)
                    .retrieve()
                    .body(HandoverTokenRedeemResponseDto.class);
            return Optional.ofNullable(response)
                    .map(HandoverTokenRedeemResponseDto::result)
                    .map(DELIVERY_PROTECTION_RESULTS::get)
                    .map(Outcome::answered)
                    .orElseGet(() -> Outcome.refused("Unreadable response: no known result"));
        } catch (final HttpClientErrorException exception) {
            return Outcome.refused("HTTP " + exception.getStatusCode().value());
        }
    }

    private void publishCommunication(final ProcessId processId,
                                      final ShipmentId shipmentId,
                                      final boolean codeProvided,
                                      final boolean registeredOffline,
                                      final Instant startedAt,
                                      final Outcome outcome) {
        try {
            processHubEventPublisher.publish(new HandoverTokenVerificationCommunicationEvent(
                    processId,
                    ServiceType.DELIVERY_OPERATION,
                    ServiceType.DELIVERY_PROTECTION,
                    ProcessType.HANDOVER,
                    ServiceCall.responded(startedAt,
                            objectConvertToStringService.convertToString(new HandoverTokenVerificationRequestLogDto(
                                    processId, shipmentId, codeProvided, registeredOffline)),
                            objectConvertToStringService.convertToString(new HandoverTokenVerificationResponseLogDto(
                                    outcome.check(), registeredOffline)),
                            outcome.fault())));
        } catch (final RuntimeException exception) {
            log.warn("Process log entry for the handover code check in process {} could not be published: {}",
                    processId.value(), exception.getClass().getSimpleName());
        }
    }

    private record Outcome(HandoverTokenCheck check, String fault) {

        static Outcome answered(final HandoverTokenCheck check) {
            return new Outcome(check, null);
        }

        static Outcome refused(final String fault) {
            return new Outcome(HandoverTokenCheck.REFUSED, fault);
        }

        static Outcome unavailable(final String fault) {
            return new Outcome(HandoverTokenCheck.UNAVAILABLE, fault);
        }
    }
}
