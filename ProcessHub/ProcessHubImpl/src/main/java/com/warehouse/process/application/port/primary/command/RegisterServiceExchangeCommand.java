package com.warehouse.process.application.port.primary.command;

import com.warehouse.commonassets.identificator.ProcessId;
import com.warehouse.process.domain.vo.ServiceExchange;

public record RegisterServiceExchangeCommand(ProcessId processId, ServiceExchange exchange) {
}
