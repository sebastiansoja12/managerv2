package com.warehouse.returntoken.infrastructure.adapter.primary;

import org.springframework.data.repository.query.Param;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import com.warehouse.deliveryprotection.identificator.ShipmentId;
import com.warehouse.security.domain.vo.UserContext;
import com.warehouse.returntoken.domain.enumeration.ReturnTokenVerification;
import com.warehouse.returntoken.domain.exception.ReturnTokenNotFoundException;
import com.warehouse.returntoken.domain.exception.ReturnTokenRedemptionException;
import com.warehouse.returntoken.application.port.primary.ReturnTokenPort;
import com.warehouse.returntoken.domain.model.ReturnToken;
import com.warehouse.returntoken.domain.vo.ReturnTokenLookup;
import com.warehouse.returntoken.application.port.primary.command.ReturnTokenRequest;
import com.warehouse.returntoken.application.port.primary.result.ReturnTokenResponse;
import com.warehouse.returntoken.infrastructure.adapter.primary.dto.ReturnTokenIssuanceRequestDto;
import com.warehouse.returntoken.infrastructure.adapter.primary.dto.ReturnTokenLookupDto;
import com.warehouse.returntoken.infrastructure.adapter.primary.dto.ReturnTokenLookupRequestDto;
import com.warehouse.returntoken.infrastructure.adapter.primary.dto.ReturnTokenIssuanceResponseDto;
import com.warehouse.returntoken.infrastructure.adapter.primary.dto.ReturnTokenRevocationRequestDto;
import com.warehouse.returntoken.infrastructure.adapter.primary.dto.ReturnTokenResponseDto;
import com.warehouse.returntoken.infrastructure.adapter.primary.dto.ReturnTokenStatusDto;
import com.warehouse.returntoken.infrastructure.adapter.primary.dto.ReturnTokenRequestDto;
import com.warehouse.returntoken.infrastructure.adapter.primary.dto.ReturnTokenVerifyDto;
import com.warehouse.returntoken.infrastructure.adapter.primary.dto.ReturnTokenVerifyRequestDto;
import com.warehouse.returntoken.infrastructure.adapter.primary.mapper.ReturnTokenRequestMapper;
import com.warehouse.returntoken.infrastructure.adapter.primary.mapper.ReturnTokenResponseMapper;

@RestController
@RequestMapping("/return-tokens")
public class ReturnTokenController {

    private final ReturnTokenPort returnTokenPort;
    private final ReturnTokenRequestMapper requestMapper = new ReturnTokenRequestMapper();
    private final ReturnTokenResponseMapper responseMapper = new ReturnTokenResponseMapper();

    public ReturnTokenController(final ReturnTokenPort returnTokenPort) {
        this.returnTokenPort = returnTokenPort;
    }

    @PostMapping
    public ResponseEntity<ReturnTokenResponseDto> processReturnToken(@AuthenticationPrincipal final UserContext userContext,
                                                                    @RequestBody final ReturnTokenRequestDto returnTokenRequest) {
        final ReturnTokenRequest request = requestMapper.map(returnTokenRequest, userContext.operatorId(), userContext.userId());
        final ReturnTokenResponse response = returnTokenPort.signWith(request);
        return ResponseEntity.ok(responseMapper.map(response));
    }

    @GetMapping
    public ResponseEntity<ReturnTokenStatusDto> getReturnToken(@AuthenticationPrincipal final UserContext userContext,
                                                         @Param("shipment_id") final Long value) {
        final ShipmentId shipmentId = new ShipmentId(value);
        final ReturnToken returnToken = returnTokenPort.getReturnToken(shipmentId, userContext.operatorId());
        return ResponseEntity.ok(responseMapper.map(returnToken));
    }

    @PostMapping("/verify")
    public ResponseEntity<ReturnTokenVerifyDto> verifyReturnToken(
            @AuthenticationPrincipal final UserContext userContext,
            @RequestBody final ReturnTokenVerifyRequestDto verifyRequest) {
        final ReturnTokenVerification verification = returnTokenPort.verify(
                requestMapper.map(verifyRequest, userContext.operatorId(), userContext.userId()));
        return ResponseEntity.ok(responseMapper.map(verification));
    }

    @PostMapping("/lookup")
    public ResponseEntity<ReturnTokenLookupDto> lookupReturnToken(
            @AuthenticationPrincipal final UserContext userContext,
            @RequestBody final ReturnTokenLookupRequestDto lookupRequest) {
        final ReturnTokenLookup lookup = returnTokenPort.lookup(requestMapper.map(lookupRequest, userContext));
        return switch (lookup.outcome()) {
            case FOUND -> ResponseEntity.ok(responseMapper.map(lookup));
            case ALREADY_REDEEMED -> ResponseEntity.status(HttpStatus.CONFLICT).build();
            case TOO_MANY_ATTEMPTS -> ResponseEntity.status(HttpStatus.TOO_MANY_REQUESTS).build();
            case NOT_FOUND -> ResponseEntity.notFound().build();
        };
    }

    @PostMapping("/redeem")
    public ResponseEntity<Void> redeemReturnToken(@AuthenticationPrincipal final UserContext userContext,
                                                  @RequestBody final ReturnTokenVerifyRequestDto redeemRequest) {
        returnTokenPort.redeem(requestMapper.map(redeemRequest, userContext.operatorId(), userContext.userId()));
        return ResponseEntity.noContent().build();
    }

    @PostMapping("/issuances")
    public ResponseEntity<ReturnTokenIssuanceResponseDto> issueReturnTokens(
            @AuthenticationPrincipal final UserContext userContext,
            @RequestBody final ReturnTokenIssuanceRequestDto issuanceRequest) {
        return ResponseEntity.ok(responseMapper.map(returnTokenPort.issue(
                requestMapper.map(issuanceRequest, userContext.operatorId(), userContext.userId()))));
    }

    @PostMapping("/revocations")
    public ResponseEntity<Void> revokeReturnTokens(@AuthenticationPrincipal final UserContext userContext,
                                                   @RequestBody final ReturnTokenRevocationRequestDto revocationRequest) {
        returnTokenPort.revoke(requestMapper.map(revocationRequest, userContext.operatorId(), userContext.userId()));
        return ResponseEntity.noContent().build();
    }

    @ExceptionHandler(ReturnTokenRedemptionException.class)
    public ResponseEntity<ReturnTokenVerifyDto> handleReturnTokenRedemptionException(
            final ReturnTokenRedemptionException exception) {
        return ResponseEntity.status(HttpStatus.CONFLICT).body(responseMapper.map(exception.getVerification()));
    }

    @ExceptionHandler(ReturnTokenNotFoundException.class)
    public ResponseEntity<String> handleReturnTokenNotFoundException(final ReturnTokenNotFoundException exception) {
        return ResponseEntity.notFound().build();
    }
}
