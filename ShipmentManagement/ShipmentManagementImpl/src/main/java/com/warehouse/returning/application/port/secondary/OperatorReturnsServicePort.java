package com.warehouse.returning.application.port.secondary;

import java.util.List;

import com.warehouse.commonassets.identificator.TenantId;
import com.warehouse.returning.domain.vo.ReturnRequestOperator;

public interface OperatorReturnsServicePort {

    boolean acceptsReturns(final TenantId operatorId);

    List<ReturnRequestOperator> findOperatorsAcceptingReturns();
}
