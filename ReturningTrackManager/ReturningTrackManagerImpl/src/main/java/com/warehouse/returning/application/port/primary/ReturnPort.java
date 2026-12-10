package com.warehouse.returning.application.port.primary;

import java.util.Optional;

import com.warehouse.returning.domain.vo.DepartmentId;
import com.warehouse.returning.domain.vo.OperatorId;
import com.warehouse.returning.domain.model.ReturnPackage;
import com.warehouse.returning.domain.model.ReturnRequest;
import com.warehouse.returning.domain.vo.*;

public interface ReturnPort {
    ReturnResponse process(final ReturnRequest request);

    void changeReasonCode(final ChangeReasonCodeRequest request, final OperatorId operatorId);

    void assign(final ReturnPackageId returnPackageId, final UserId assignee, final OperatorId operatorId);

    void startProcessing(final ReturnPackageId returnPackageId, final OperatorId operatorId);

    void complete(final ReturnPackageId returnPackageId, final OperatorId operatorId);

    ReturnPackage getReturn(final ReturnPackageId returnId, final OperatorId operatorId);

    Optional<ReturnPackage> findLatestReturn(final ShipmentId shipmentId, final OperatorId operatorId);

    ReturnPage getReturns(final DepartmentId departmentId, final OperatorId operatorId, final int page, final int size);

    ReturnTokenValidation validateReturnToken(final ProcessId processId, final ShipmentId shipmentId,
                                              final ReturnToken returnToken);

    ReturnLookupResult lookup(final ReturnLookupQuery query);

    void authorize(final ShipmentId shipmentId, final OperatorId operatorId);

    void delete(final ReturnPackageId returnPackageId, final OperatorId operatorId);
}
