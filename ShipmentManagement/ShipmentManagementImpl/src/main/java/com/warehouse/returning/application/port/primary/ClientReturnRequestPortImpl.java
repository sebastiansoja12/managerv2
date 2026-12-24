package com.warehouse.returning.application.port.primary;

import java.time.Clock;
import java.util.List;

import org.springframework.transaction.annotation.Transactional;

import com.warehouse.commonassets.context.TenantContext;
import com.warehouse.returning.application.port.primary.command.ConfirmReturnRequestCommand;
import com.warehouse.returning.application.port.primary.command.RequestReturnCodeCommand;
import com.warehouse.returning.application.port.primary.result.ClientReturnCreated;
import com.warehouse.returning.application.port.secondary.TenantReturnsServicePort;
import com.warehouse.returning.application.port.secondary.ReturnRequestCodeRepository;
import com.warehouse.returning.application.port.secondary.ShipmentServicePort;
import com.warehouse.returning.application.service.ClientReturnRegistrar;
import com.warehouse.returning.application.service.ReturnRequestCodeIssuer;
import com.warehouse.returning.domain.exception.ReturnRequestCodeAttemptsExceededException;
import com.warehouse.returning.domain.exception.ReturnRequestCodeInvalidException;
import com.warehouse.returning.domain.vo.ClientReturnRequester;
import com.warehouse.returning.domain.vo.ReturnRequestTenant;
import com.warehouse.returning.domain.vo.ReturnRequestShipment;

public class ClientReturnRequestPortImpl implements ClientReturnRequestPort {

    private final ShipmentServicePort shipmentServicePort;
    private final TenantReturnsServicePort tenantReturnsServicePort;
    private final ReturnRequestCodeRepository returnRequestCodeRepository;
    private final ReturnRequestCodeIssuer returnRequestCodeIssuer;
    private final ClientReturnRegistrar clientReturnRegistrar;
    private final TenantContext tenantContext;
    private final Clock clock;

    public ClientReturnRequestPortImpl(final ShipmentServicePort shipmentServicePort,
                                       final TenantReturnsServicePort tenantReturnsServicePort,
                                       final ReturnRequestCodeRepository returnRequestCodeRepository,
                                       final ReturnRequestCodeIssuer returnRequestCodeIssuer,
                                       final ClientReturnRegistrar clientReturnRegistrar,
                                       final TenantContext tenantContext,
                                       final Clock clock) {
        this.shipmentServicePort = shipmentServicePort;
        this.tenantReturnsServicePort = tenantReturnsServicePort;
        this.returnRequestCodeRepository = returnRequestCodeRepository;
        this.returnRequestCodeIssuer = returnRequestCodeIssuer;
        this.clientReturnRegistrar = clientReturnRegistrar;
        this.tenantContext = tenantContext;
        this.clock = clock;
    }

    @Override
    @Transactional
    public void requestCode(final RequestReturnCodeCommand command) {
        if (!tenantReturnsServicePort.acceptsReturns(command.tenantId())) {
            return;
        }
        shipmentServicePort.findForReturnRequest(command.tenantId(), command.trackingNumber())
                .filter(shipment -> shipment.canBeReturnedBy(command.email()))
                .ifPresent(shipment -> tenantContext.runAs(command.tenantId(), ClientReturnRequester.USER_ID,
                        shipment.destinationDepartmentId(),
                        () -> returnRequestCodeIssuer.issue(shipment, command.tenantId())));
    }

    @Override
    @Transactional(noRollbackFor = {
            ReturnRequestCodeInvalidException.class,
            ReturnRequestCodeAttemptsExceededException.class
    })
    public ClientReturnCreated confirm(final ConfirmReturnRequestCommand command) {
        final ReturnRequestShipment shipment = shipmentServicePort
                .findForReturnRequest(command.tenantId(), command.trackingNumber())
                .orElseThrow(ReturnRequestCodeInvalidException::new);
        return tenantContext.runAs(command.tenantId(), ClientReturnRequester.USER_ID,
                shipment.destinationDepartmentId(),
                () -> clientReturnRegistrar.register(shipment, command.code(), command.reasonCode()));
    }

    @Override
    public List<ReturnRequestTenant> findTenants() {
        return tenantReturnsServicePort.findTenantsAcceptingReturns();
    }

    @Override
    @Transactional
    public void removeExpiredCodes() {
        returnRequestCodeRepository.deleteExpiredBefore(clock.instant());
    }
}
