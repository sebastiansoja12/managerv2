package com.warehouse.handovertoken.application.port.primary;

import com.warehouse.handovertoken.application.port.primary.command.IssueHandoverTokenCommand;
import com.warehouse.handovertoken.application.port.primary.command.RedeemHandoverTokenCommand;
import com.warehouse.handovertoken.application.service.HandoverTokenService;
import com.warehouse.handovertoken.domain.enumeration.HandoverTokenVerification;

public class HandoverTokenPortImpl implements HandoverTokenPort {

    private final HandoverTokenService handoverTokenService;

    public HandoverTokenPortImpl(final HandoverTokenService handoverTokenService) {
        this.handoverTokenService = handoverTokenService;
    }

    @Override
    public void issue(final IssueHandoverTokenCommand command) {
        handoverTokenService.issue(command);
    }

    @Override
    public HandoverTokenVerification redeem(final RedeemHandoverTokenCommand command) {
        return handoverTokenService.redeem(command);
    }
}
