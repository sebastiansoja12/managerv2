package com.warehouse.returning.infrastructure.adapter.secondary;

import com.warehouse.returning.domain.enumeration.ReturnLookupOutcome;
import com.warehouse.returning.domain.exception.ReturnTokenIssuanceException;
import com.warehouse.returning.domain.model.ReturnPackage;
import com.warehouse.returning.domain.port.secondary.ReturnTokenServicePort;
import com.warehouse.returning.domain.vo.DeviceId;
import com.warehouse.returning.domain.vo.IssuedReturnToken;
import com.warehouse.returning.domain.vo.ReturnToken;
import com.warehouse.returning.domain.vo.ReturnTokenLookup;
import com.warehouse.returning.domain.vo.ReturnTokenValidation;
import com.warehouse.returning.domain.vo.ShipmentId;
import com.warehouse.returning.infrastructure.adapter.secondary.api.ReturnTokenIssuanceResponseApi;
import com.warehouse.returning.infrastructure.adapter.secondary.api.ReturnTokenLookupResponseApi;
import com.warehouse.returning.infrastructure.adapter.secondary.mapper.ReturnTokenRequestMapper;
import com.warehouse.returning.infrastructure.adapter.secondary.mapper.ReturnTokenResponseMapper;
import com.warehouse.returning.infrastructure.adapter.secondary.resilience.ResilientCallExecutor;
import com.warehouse.returning.infrastructure.adapter.secondary.security.CurrentUserService;
import io.github.resilience4j.circuitbreaker.CallNotPermittedException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.MediaType;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;

import java.util.List;

public class ReturnTokenServiceAdapter implements ReturnTokenServicePort {

    public static final String DELIVERY_PROTECTION = "delivery-protection";

    private static final Logger log = LoggerFactory.getLogger(ReturnTokenServiceAdapter.class);

    private final RestClient restClient;
    private final ResilientCallExecutor resilientCallExecutor;
    private final CurrentUserService currentUserService;

    public ReturnTokenServiceAdapter(final RestClient restClient,
                                     final ResilientCallExecutor resilientCallExecutor,
                                     final CurrentUserService currentUserService) {
        this.restClient = restClient;
        this.resilientCallExecutor = resilientCallExecutor;
        this.currentUserService = currentUserService;
    }

    @Override
    public List<IssuedReturnToken> issue(final List<ReturnPackage> returnPackages) {
        try {
            final ReturnTokenIssuanceResponseApi response = resilientCallExecutor.executeWithRetry(
                    DELIVERY_PROTECTION, () -> restClient.post()
                            .uri("/v1/api/return-tokens/issuances")
                            .contentType(MediaType.APPLICATION_JSON)
                            .headers(headers -> currentUserService.accessToken().ifPresent(headers::setBearerAuth))
                            .body(ReturnTokenRequestMapper.toIssuanceRequest(returnPackages))
                            .retrieve()
                            .body(ReturnTokenIssuanceResponseApi.class));
            if (response == null) {
                throw new ReturnTokenIssuanceException("Delivery protection returned no return tokens");
            }
            return ReturnTokenResponseMapper.toIssuedReturnTokens(response);
        } catch (final RestClientException | CallNotPermittedException exception) {
            throw new ReturnTokenIssuanceException("Return tokens could not be issued", exception);
        }
    }

    @Override
    public void revoke(final List<ShipmentId> shipmentIds) {
        resilientCallExecutor.executeWithRetry(DELIVERY_PROTECTION, () -> restClient.post()
                .uri("/v1/api/return-tokens/revocations")
                .contentType(MediaType.APPLICATION_JSON)
                .headers(headers -> currentUserService.accessToken().ifPresent(headers::setBearerAuth))
                .body(ReturnTokenRequestMapper.toRevocationRequest(shipmentIds))
                .retrieve()
                .toBodilessEntity());
    }

    @Override
    public ReturnTokenValidation redeem(final ShipmentId shipmentId, final ReturnToken returnToken) {
        try {
            resilientCallExecutor.execute(DELIVERY_PROTECTION, () -> restClient.post()
                    .uri("/v1/api/return-tokens/redeem")
                    .contentType(MediaType.APPLICATION_JSON)
                    .headers(headers -> currentUserService.accessToken().ifPresent(headers::setBearerAuth))
                    .body(ReturnTokenRequestMapper.toRedeemRequest(shipmentId, returnToken))
                    .retrieve()
                    .toBodilessEntity());
            return ReturnTokenValidation.valid(shipmentId);
        } catch (final HttpClientErrorException.Conflict exception) {
            log.info("Return token rejected for shipment {}", shipmentId.value());
            return ReturnTokenValidation.invalid(shipmentId, "Return token rejected by delivery protection");
        } catch (final RestClientException | CallNotPermittedException exception) {
            log.error("Return token could not be redeemed for shipment {}", shipmentId.value(), exception);
            return ReturnTokenValidation.invalid(shipmentId, exception.getMessage());
        }
    }

    @Override
    public ReturnTokenLookup lookup(final ReturnToken returnToken, final DeviceId deviceId) {
        try {
            final ReturnTokenLookupResponseApi response = resilientCallExecutor.execute(DELIVERY_PROTECTION,
                    () -> restClient.post()
                            .uri("/v1/api/return-tokens/lookup")
                            .contentType(MediaType.APPLICATION_JSON)
                            .headers(headers -> currentUserService.accessToken().ifPresent(headers::setBearerAuth))
                            .body(ReturnTokenRequestMapper.toLookupRequest(returnToken, deviceId))
                            .retrieve()
                            .body(ReturnTokenLookupResponseApi.class));
            if (response == null || response.shipmentId() == null) {
                log.error("Delivery protection returned no shipment for return token lookup");
                return new ReturnTokenLookup(ReturnLookupOutcome.UNAVAILABLE, null);
            }
            return new ReturnTokenLookup(ReturnLookupOutcome.FOUND, new ShipmentId(response.shipmentId().value()));
        } catch (final HttpClientErrorException.NotFound exception) {
            return new ReturnTokenLookup(ReturnLookupOutcome.NOT_FOUND, null);
        } catch (final HttpClientErrorException.Conflict exception) {
            return new ReturnTokenLookup(ReturnLookupOutcome.ALREADY_COLLECTED, null);
        } catch (final HttpClientErrorException.TooManyRequests exception) {
            return new ReturnTokenLookup(ReturnLookupOutcome.TOO_MANY_ATTEMPTS, null);
        } catch (final RestClientException | CallNotPermittedException exception) {
            log.error("Return token lookup unavailable: {}", exception.getClass().getSimpleName());
            return new ReturnTokenLookup(ReturnLookupOutcome.UNAVAILABLE, null);
        }
    }
}
