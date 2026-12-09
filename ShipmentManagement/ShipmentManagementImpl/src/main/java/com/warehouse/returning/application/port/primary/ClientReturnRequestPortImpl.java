package com.warehouse.returning.application.port.primary;

import java.time.Clock;
import java.util.List;

import org.springframework.transaction.annotation.Transactional;

import com.warehouse.commonassets.context.OperatorContext;
import com.warehouse.returning.application.port.primary.command.ConfirmReturnRequestCommand;
import com.warehouse.returning.application.port.primary.command.RequestReturnCodeCommand;
import com.warehouse.returning.application.port.primary.result.ClientReturnCreated;
import com.warehouse.returning.application.port.secondary.OperatorReturnsServicePort;
import com.warehouse.returning.application.port.secondary.ReturnRequestCodeRepository;
import com.warehouse.returning.application.port.secondary.ShipmentServicePort;
import com.warehouse.returning.application.service.ClientReturnRegistrar;
import com.warehouse.returning.application.service.ReturnRequestCodeIssuer;
import com.warehouse.returning.domain.exception.ReturnRequestCodeAttemptsExceededException;
import com.warehouse.returning.domain.exception.ReturnRequestCodeInvalidException;
import com.warehouse.returning.domain.vo.ClientReturnRequester;
import com.warehouse.returning.domain.vo.ReturnRequestOperator;
import com.warehouse.returning.domain.vo.ReturnRequestShipment;

public class ClientReturnRequestPortImpl implements ClientReturnRequestPort {

    private final ShipmentServicePort shipmentServicePort;
    private final OperatorReturnsServicePort operatorReturnsServicePort;
    private final ReturnRequestCodeRepository returnRequestCodeRepository;
    private final ReturnRequestCodeIssuer returnRequestCodeIssuer;
    private final ClientReturnRegistrar clientReturnRegistrar;
    private final OperatorContext operatorContext;
    private final Clock clock;

    public ClientReturnRequestPortImpl(final ShipmentServicePort shipmentServicePort,
                                       final OperatorReturnsServicePort operatorReturnsServicePort,
                                       final ReturnRequestCodeRepository returnRequestCodeRepository,
                                       final ReturnRequestCodeIssuer returnRequestCodeIssuer,
                                       final ClientReturnRegistrar clientReturnRegistrar,
                                       final OperatorContext operatorContext,
                                       final Clock clock) {
        this.shipmentServicePort = shipmentServicePort;
        this.operatorReturnsServicePort = operatorReturnsServicePort;
        this.returnRequestCodeRepository = returnRequestCodeRepository;
        this.returnRequestCodeIssuer = returnRequestCodeIssuer;
        this.clientReturnRegistrar = clientReturnRegistrar;
        this.operatorContext = operatorContext;
        this.clock = clock;
    }

    @Override
    @Transactional
    public void requestCode(final RequestReturnCodeCommand command) {
        if (!operatorReturnsServicePort.acceptsReturns(command.operatorId())) {
            return;
        }
        shipmentServicePort.findForReturnRequest(command.operatorId(), command.trackingNumber())
                .filter(shipment -> shipment.canBeReturnedBy(command.email()))
                .ifPresent(shipment -> operatorContext.runAs(command.operatorId(), ClientReturnRequester.USER_ID,
                        shipment.destinationDepartmentId(),
                        () -> returnRequestCodeIssuer.issue(shipment, command.operatorId())));
    }

    @Override
    @Transactional(noRollbackFor = {
            ReturnRequestCodeInvalidException.class,
            ReturnRequestCodeAttemptsExceededException.class
    })
    public ClientReturnCreated confirm(final ConfirmReturnRequestCommand command) {
        final ReturnRequestShipment shipment = shipmentServicePort
                .findForReturnRequest(command.operatorId(), command.trackingNumber())
                .orElseThrow(ReturnRequestCodeInvalidException::new);
        return operatorContext.runAs(command.operatorId(), ClientReturnRequester.USER_ID,
                shipment.destinationDepartmentId(),
                () -> clientReturnRegistrar.register(shipment, command.code(), command.reasonCode()));
    }

    @Override
    public List<ReturnRequestOperator> findOperators() {
        return operatorReturnsServicePort.findOperatorsAcceptingReturns();
    }

    @Override
    @Transactional
    public void removeExpiredCodes() {
        returnRequestCodeRepository.deleteExpiredBefore(clock.instant());
    }
}
