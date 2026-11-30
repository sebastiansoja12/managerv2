package com.warehouse.returning.application.port.primary;

import com.warehouse.returning.domain.port.primary.ReturnPort;
import com.warehouse.returning.application.service.ReturnProcessingService;

import com.warehouse.returning.domain.vo.DepartmentId;
import com.warehouse.returning.domain.vo.OperatorId;
import com.warehouse.returning.domain.model.ReturnPackage;
import com.warehouse.returning.domain.model.ReturnPackageRequest;
import com.warehouse.returning.domain.model.ReturnRequest;
import com.warehouse.returning.domain.service.ReturnService;
import com.warehouse.returning.domain.service.ReturnTokenGeneratorService;
import com.warehouse.returning.domain.vo.*;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class ReturnPortImpl implements ReturnPort {

    private final ReturnService returnService;

    private final ReturnProcessingService returnProcessingService;
    
    private final ReturnTokenGeneratorService returnTokenGeneratorService;

    private final Logger log = LoggerFactory.getLogger(ReturnPort.class);

    public ReturnPortImpl(final ReturnService returnService,
                          final ReturnTokenGeneratorService returnTokenGeneratorService,
                          final ReturnProcessingService returnProcessingService) {
        this.returnService = returnService;
        this.returnProcessingService = returnProcessingService;
        this.returnTokenGeneratorService = returnTokenGeneratorService;
    }

    @Override
    public ReturnResponse process(final ReturnRequest request) {
        final List<ProcessReturn> processReturns = new ArrayList<>();
        final List<ReturnPackageRequest> returnPackageRequests = request.getRequests();

        for (final ReturnPackageRequest returnPackageRequest : returnPackageRequests) {
            final ReturnPackage existingPackage = this.returnService.findByShipmentId(returnPackageRequest.getShipmentId());
            if (existingPackage != null) {
                log.info("Return for shipment {} already exists", returnPackageRequest.getShipmentId().value());
                processReturns.add(ProcessReturn.from(existingPackage));
                continue;
            }
            final ReturnPackageId returnPackageId = this.returnService.nextReturnPackageId();
			final ReturnToken returnToken = this.returnTokenGeneratorService.generateToken(
					returnPackageRequest.getShipmentId(), returnPackageRequest.getDepartmentId(),
					returnPackageRequest.getUserId());
			final ReturnPackage returnPackage = new ReturnPackage(returnPackageId, returnPackageRequest.getShipmentId(),
					returnPackageRequest.getReturnShipmentId(), returnPackageRequest.getReason(), returnToken, returnPackageRequest.getDepartmentId(),
					request.getIssuerDepartmentId(), returnPackageRequest.getUserId(), request.getIssuerUserId(),
					returnPackageRequest.getReasonCode(), request.getOperatorId());
            this.returnProcessingService.register(returnPackage);

            processReturns.add(ProcessReturn.from(returnPackage));
        }

        return new ReturnResponse(processReturns);
    }

    @Override
    public void changeReasonCode(final ChangeReasonCodeRequest request, final OperatorId operatorId) {
        this.returnProcessingService.changeReasonCode(request.returnPackageId(), request.reasonCode(), operatorId);
    }

    @Override
    public void startProcessing(final ReturnPackageId returnPackageId, final OperatorId operatorId) {
        this.returnProcessingService.startProcessing(returnPackageId, operatorId);
    }

    @Override
    public void complete(final ReturnPackageId returnPackageId, final OperatorId operatorId) {
        this.returnProcessingService.complete(returnPackageId, operatorId);
    }

    @Override
    public Optional<ReturnPackage> findLatestReturn(final ShipmentId shipmentId, final OperatorId operatorId) {
        return this.returnService.findLatestReturn(shipmentId, operatorId);
    }

    @Override
    public ReturnPackage getReturn(final ReturnPackageId returnId, final OperatorId operatorId) {
        return this.returnService.getReturn(returnId, operatorId);
    }

    @Override
    public ReturnPage getReturns(
            final DepartmentId departmentId, final OperatorId operatorId, final int page, final int size) {
        return this.returnService.getReturns(departmentId, operatorId, page, size);
    }

    @Override
    public ReturnTokenValidation validateReturnToken(final ShipmentId shipmentId, final ReturnToken returnToken) {
        final ReturnPackage returnPackage = this.returnService.findByShipmentId(shipmentId);
        if (returnPackage == null || returnPackage.getReturnToken() == null) {
            return ReturnTokenValidation.invalid(shipmentId);
        }
        if (returnPackage.getReturnToken().value().equals(returnToken.value())) {
            return ReturnTokenValidation.valid(shipmentId);
        }
        return ReturnTokenValidation.invalid(shipmentId);
    }

    @Override
    public void delete(final ReturnPackageId returnPackageId, final OperatorId operatorId) {
        returnProcessingService.cancel(returnPackageId, operatorId);
    }
}
