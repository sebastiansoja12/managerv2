package com.warehouse.logistics.infrastructure.adapter.primary;

import com.warehouse.commonassets.enumeration.ProcessType;
import com.warehouse.terminal.jaxb.ProcessResponseType;
import com.warehouse.terminal.jaxb.TerminalProcessRequestType;

public interface TerminalProcessHandler<R extends TerminalProcessRequestType, S extends ProcessResponseType> {

    ProcessType processType();

    S handle(final TerminalProcessContext context, final R request);
}
