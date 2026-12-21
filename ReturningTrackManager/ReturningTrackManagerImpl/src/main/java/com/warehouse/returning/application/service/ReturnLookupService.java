package com.warehouse.returning.application.service;

import java.util.Set;

import com.warehouse.returning.domain.enumeration.ReturnLookupOutcome;
import com.warehouse.returning.domain.model.ReturnPackage;
import com.warehouse.returning.domain.model.ReturnStatus;
import com.warehouse.returning.domain.port.secondary.ReturnRepository;
import com.warehouse.returning.domain.port.secondary.ReturnTokenServicePort;
import com.warehouse.returning.domain.vo.ReturnLookupQuery;
import com.warehouse.returning.domain.vo.ReturnLookupResult;
import com.warehouse.returning.domain.vo.ReturnTokenLookup;

public class ReturnLookupService {

    private static final Set<ReturnStatus> PICKABLE_STATUSES = Set.of(ReturnStatus.CREATED, ReturnStatus.PROCESSING);

    private final ReturnTokenServicePort returnTokenServicePort;
    private final ReturnRepository returnRepository;

    public ReturnLookupService(final ReturnTokenServicePort returnTokenServicePort,
                               final ReturnRepository returnRepository) {
        this.returnTokenServicePort = returnTokenServicePort;
        this.returnRepository = returnRepository;
    }

    public ReturnLookupResult lookup(final ReturnLookupQuery query) {
        final ReturnTokenLookup tokenLookup = returnTokenServicePort.lookup(query.returnToken(), query.deviceId());
        if (tokenLookup.outcome() != ReturnLookupOutcome.FOUND) {
            return new ReturnLookupResult(tokenLookup.outcome(), null);
        }
        return returnRepository.findLatestByReturnShipmentIdAndOperatorId(
                        tokenLookup.returnShipmentId(), query.operatorId())
                .filter(returnPackage -> isVisibleTo(returnPackage, query))
                .map(returnPackage -> new ReturnLookupResult(ReturnLookupOutcome.FOUND, returnPackage))
                .orElseGet(() -> new ReturnLookupResult(ReturnLookupOutcome.NOT_FOUND, null));
    }

    private boolean isVisibleTo(final ReturnPackage returnPackage, final ReturnLookupQuery query) {
        return PICKABLE_STATUSES.contains(returnPackage.getReturnStatus())
                && query.departmentId().equals(returnPackage.getAssignedDepartmentId())
                && (query.scannedShipmentId() == null
                || query.scannedShipmentId().equals(returnPackage.getShipmentId()));
    }
}
