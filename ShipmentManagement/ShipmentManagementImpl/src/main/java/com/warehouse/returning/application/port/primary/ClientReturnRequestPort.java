package com.warehouse.returning.application.port.primary;

import java.util.List;

import com.warehouse.returning.application.port.primary.command.ConfirmReturnRequestCommand;
import com.warehouse.returning.application.port.primary.command.RequestReturnCodeCommand;
import com.warehouse.returning.application.port.primary.result.ClientReturnCreated;
import com.warehouse.returning.domain.vo.ReturnRequestOperator;

public interface ClientReturnRequestPort {

    void requestCode(final RequestReturnCodeCommand command);

    ClientReturnCreated confirm(final ConfirmReturnRequestCommand command);

    void removeExpiredCodes();

    List<ReturnRequestOperator> findOperators();
}
