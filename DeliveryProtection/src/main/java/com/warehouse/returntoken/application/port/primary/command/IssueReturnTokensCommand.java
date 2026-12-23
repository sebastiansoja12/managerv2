package com.warehouse.returntoken.application.port.primary.command;

import java.util.List;

import com.warehouse.deliveryprotection.identificator.TenantId;
import com.warehouse.deliveryprotection.identificator.UserId;

public record IssueReturnTokensCommand(List<IssueReturnTokenCommand> returns, TenantId tenantId,
                                       UserId issuedBy) {
}
