package com.warehouse.deliveryreturn.infrastructure.adapter.secondary;

import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientResponseException;

import com.warehouse.auth.CurrentUserApiService;
import com.warehouse.commonassets.identificator.DeviceId;
import com.warehouse.commonassets.identificator.ShipmentId;
import com.warehouse.deliveryreturn.domain.enumeration.ReturnPickupLookupFailure;
import com.warehouse.deliveryreturn.domain.exception.ReturnPickupLookupException;
import com.warehouse.deliveryreturn.application.port.secondary.ReturnLookupServicePort;
import com.warehouse.deliveryreturn.domain.vo.ReturnLookupResult;
import com.warehouse.deliveryreturn.domain.vo.ReturnToken;
import com.warehouse.deliveryreturn.infrastructure.adapter.secondary.api.dto.ReturnLookupRequestDto;
import com.warehouse.deliveryreturn.infrastructure.adapter.secondary.api.dto.ReturnLookupResponseDto;

public class ReturnLookupServiceAdapter implements ReturnLookupServicePort {

    private final RestClient returningTrackManagerClient;

    private final CurrentUserApiService currentUserApiService;

    public ReturnLookupServiceAdapter(final RestClient returningTrackManagerClient,
                                      final CurrentUserApiService currentUserApiService) {
        this.returningTrackManagerClient = returningTrackManagerClient;
        this.currentUserApiService = currentUserApiService;
    }

    @Override
    public ReturnLookupResult lookup(final ShipmentId originalShipmentId, final ReturnToken returnToken,
                                     final DeviceId deviceId) {
        final ReturnLookupRequestDto requestDto = new ReturnLookupRequestDto(
                originalShipmentId == null ? null : originalShipmentId.getValue(), returnToken.value(),
                deviceId == null ? null : deviceId.value());
        try {
            final ReturnLookupResponseDto response = returningTrackManagerClient
                    .post()
                    .uri("/v1/api/returns/lookup")
                    .body(requestDto)
                    .header("Authorization", "Bearer " + currentUserApiService.getCurrentUserAuthentication().jwtToken())
                    .contentType(MediaType.APPLICATION_JSON)
                    .retrieve()
                    .body(ReturnLookupResponseDto.class);
            return new ReturnLookupResult(new ShipmentId(response.shipmentId()),
                    new ShipmentId(response.returnShipmentId()));
        } catch (final RestClientResponseException exception) {
            throw new ReturnPickupLookupException(failureOf(exception.getStatusCode().value()));
        } catch (final RuntimeException exception) {
            throw new ReturnPickupLookupException(ReturnPickupLookupFailure.UNAVAILABLE);
        }
    }

    private ReturnPickupLookupFailure failureOf(final int status) {
        if (status == HttpStatus.NOT_FOUND.value()) {
            return ReturnPickupLookupFailure.NOT_FOUND;
        }
        if (status == HttpStatus.CONFLICT.value()) {
            return ReturnPickupLookupFailure.ALREADY_COLLECTED;
        }
        if (status == HttpStatus.TOO_MANY_REQUESTS.value()) {
            return ReturnPickupLookupFailure.TOO_MANY_ATTEMPTS;
        }
        return ReturnPickupLookupFailure.UNAVAILABLE;
    }
}
