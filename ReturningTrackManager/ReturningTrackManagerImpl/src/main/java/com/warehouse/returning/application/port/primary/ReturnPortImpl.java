package com.warehouse.returning.application.port.primary;

import com.warehouse.returning.application.service.ReturnLookupService;
import com.warehouse.returning.application.service.ReturnProcessingService;
import com.warehouse.returning.application.service.ReturnRegistrationService;

import com.warehouse.returning.domain.vo.DepartmentId;
import com.warehouse.returning.domain.vo.OperatorId;
import com.warehouse.returning.domain.model.ReturnPackage;
import com.warehouse.returning.domain.model.ReturnPackageRequest;
import com.warehouse.returning.domain.model.ReturnRequest;
import com.warehouse.returning.domain.port.secondary.ProcessCommunicationServicePort;
import com.warehouse.returning.domain.port.secondary.ReturnRepository;
import com.warehouse.returning.domain.service.ReturnPackageIdGenerator;
import com.warehouse.returning.domain.port.secondary.ReturnTokenServicePort;
import com.warehouse.returning.domain.vo.*;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;
import java.util.Optional;

public class ReturnPortImpl implements ReturnPort {

    private final ReturnRepository returnRepository;

    private final ReturnPackageIdGenerator returnPackageIdGenerator;

    private final ReturnProcessingService returnProcessingService;

    private final ReturnTokenServicePort returnTokenServicePort;

    private final ReturnRegistrationService returnRegistrationService;

    private final ProcessCommunicationServicePort processCommunicationServicePort;

    private final ReturnLookupService returnLookupService;

    private final Logger log = LoggerFactory.getLogger(ReturnPort.class);

    public ReturnPortImpl(final ReturnRepository returnRepository,
                          final ReturnPackageIdGenerator returnPackageIdGenerator,
                          final ReturnProcessingService returnProcessingService,
                          final ReturnTokenServicePort returnTokenServicePort,
                          final ReturnRegistrationService returnRegistrationService,
                          final ProcessCommunicationServicePort processCommunicationServicePort,
                          final ReturnLookupService returnLookupService) {
        this.returnRepository = returnRepository;
        this.returnPackageIdGenerator = returnPackageIdGenerator;
        this.returnProcessingService = returnProcessingService;
        this.returnTokenServicePort = returnTokenServicePort;
        this.returnRegistrationService = returnRegistrationService;
        this.processCommunicationServicePort = processCommunicationServicePort;
        this.returnLookupService = returnLookupService;
    }

    @Override
    public ReturnResponse process(final ReturnRequest request) {
        final List<ProcessReturn> processReturns = new ArrayList<>();
        final List<ReturnPackage> newReturnPackages = new ArrayList<>();

        for (final ReturnPackageRequest returnPackageRequest : request.getRequests()) {
            final ReturnPackage existingPackage = this.returnRepository.findByShipmentId(returnPackageRequest.getShipmentId());
            if (existingPackage != null) {
                log.info("Return for shipment {} already exists", returnPackageRequest.getShipmentId().value());
                processReturns.add(ProcessReturn.from(existingPackage));
                continue;
            }
            newReturnPackages.add(new ReturnPackage(this.returnPackageIdGenerator.generate(),
                    returnPackageRequest.getShipmentId(), returnPackageRequest.getReturnShipmentId(),
                    returnPackageRequest.getReason(), null, returnPackageRequest.getDepartmentId(),
                    request.getIssuerDepartmentId(), returnPackageRequest.getUserId(), request.getIssuerUserId(),
                    returnPackageRequest.getReasonCode(), request.getOperatorId()));
        }

        final Map<ShipmentId, ReturnToken> returnTokens = this.returnRegistrationService.register(newReturnPackages)
                .stream()
                .collect(Collectors.toMap(IssuedReturnToken::shipmentId, IssuedReturnToken::returnToken));
        newReturnPackages.forEach(returnPackage -> processReturns.add(
                ProcessReturn.from(returnPackage, returnTokens.get(returnPackage.getReturnShipmentId()))));

        return new ReturnResponse(processReturns);
    }

    @Override
    public void changeReasonCode(final ChangeReasonCodeRequest request, final OperatorId operatorId) {
        this.returnProcessingService.changeReasonCode(request.returnPackageId(), request.reasonCode(), operatorId);
    }

    @Override
    public void assign(final ReturnPackageId returnPackageId, final UserId assignee, final OperatorId operatorId) {
        this.returnProcessingService.assign(returnPackageId, assignee, operatorId);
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
        return this.returnRepository.findLatestByShipmentIdAndOperatorId(shipmentId, operatorId);
    }

    @Override
    public ReturnPackage getReturn(final ReturnPackageId returnId, final OperatorId operatorId) {
        return this.returnRepository.findDetailsById(returnId, operatorId);
    }

    @Override
    public ReturnPage getReturns(
            final DepartmentId departmentId, final OperatorId operatorId, final int page, final int size) {
        return this.returnRepository.findByDepartmentIdAndOperatorId(departmentId, operatorId, page, size);
    }

    @Override
    public ReturnTokenValidation validateReturnToken(final ProcessId processId, final ShipmentId shipmentId,
                                                     final ReturnToken returnToken) {
        final ReturnTokenValidation validation = this.returnTokenServicePort.redeem(shipmentId, returnToken);
        this.processCommunicationServicePort.recordRedemption(processId, shipmentId, returnToken, validation);
        return validation;
    }

    @Override
    public ReturnLookupResult lookup(final ReturnLookupQuery query) {
        return this.returnLookupService.lookup(query);
    }

    @Override
    public void authorize(final ShipmentId shipmentId, final OperatorId operatorId) {
        this.returnProcessingService.authorize(shipmentId, operatorId);
    }

    @Override
    public void delete(final ReturnPackageId returnPackageId, final OperatorId operatorId) {
        returnProcessingService.cancel(returnPackageId, operatorId);
    }
}
