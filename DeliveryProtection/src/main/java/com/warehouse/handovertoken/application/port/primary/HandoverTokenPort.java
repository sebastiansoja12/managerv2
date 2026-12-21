package com.warehouse.handovertoken.application.port.primary;

import com.warehouse.handovertoken.application.port.primary.command.IssueHandoverTokenCommand;
import com.warehouse.handovertoken.application.port.primary.command.RedeemHandoverTokenCommand;
import com.warehouse.handovertoken.domain.enumeration.HandoverTokenVerification;

public interface HandoverTokenPort {
    void issue(final IssueHandoverTokenCommand command);

    HandoverTokenVerification redeem(final RedeemHandoverTokenCommand command);
}
