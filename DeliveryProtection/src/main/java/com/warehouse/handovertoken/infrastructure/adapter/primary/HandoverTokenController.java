package com.warehouse.handovertoken.infrastructure.adapter.primary;

import org.springframework.dao.OptimisticLockingFailureException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.warehouse.handovertoken.application.port.primary.HandoverTokenPort;
import com.warehouse.handovertoken.domain.enumeration.HandoverTokenVerification;
import com.warehouse.handovertoken.infrastructure.adapter.primary.dto.HandoverTokenRedeemRequestDto;
import com.warehouse.handovertoken.infrastructure.adapter.primary.dto.HandoverTokenRedeemResponseDto;
import com.warehouse.handovertoken.infrastructure.adapter.primary.mapper.HandoverTokenRequestMapper;
import com.warehouse.handovertoken.infrastructure.adapter.primary.mapper.HandoverTokenResponseMapper;
import com.warehouse.security.domain.vo.UserContext;

@RestController
@RequestMapping("/handover-tokens")
public class HandoverTokenController {

    private final HandoverTokenPort handoverTokenPort;
    private final HandoverTokenRequestMapper requestMapper = new HandoverTokenRequestMapper();
    private final HandoverTokenResponseMapper responseMapper = new HandoverTokenResponseMapper();

    public HandoverTokenController(final HandoverTokenPort handoverTokenPort) {
        this.handoverTokenPort = handoverTokenPort;
    }

    @PostMapping("/redeem")
    public ResponseEntity<HandoverTokenRedeemResponseDto> redeemHandoverToken(
            @AuthenticationPrincipal final UserContext userContext,
            @RequestBody final HandoverTokenRedeemRequestDto redeemRequest) {
        if (redeemRequest.shipmentId() == null || redeemRequest.shipmentId().value() == null) {
            return ResponseEntity.badRequest().build();
        }
        final HandoverTokenVerification verification = handoverTokenPort.redeem(
                requestMapper.map(redeemRequest, userContext.operatorId(), userContext.userId()));
        return ResponseEntity.ok(responseMapper.map(verification));
    }

    @ExceptionHandler(OptimisticLockingFailureException.class)
    public ResponseEntity<Void> handleOptimisticLockingFailure(final OptimisticLockingFailureException exception) {
        return ResponseEntity.status(HttpStatus.CONFLICT).build();
    }
}
