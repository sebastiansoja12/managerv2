package com.warehouse.returntoken.application.port.primary.command;

import java.util.List;

import com.warehouse.deliveryprotection.identificator.OperatorId;
import com.warehouse.deliveryprotection.identificator.UserId;

public record IssueReturnTokensCommand(List<IssueReturnTokenCommand> returns, OperatorId operatorId,
                                       UserId issuedBy) {
}
