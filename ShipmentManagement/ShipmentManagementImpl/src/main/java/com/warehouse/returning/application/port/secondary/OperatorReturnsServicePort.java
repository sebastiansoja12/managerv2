package com.warehouse.returning.application.port.secondary;

import java.util.List;

import com.warehouse.commonassets.identificator.OperatorId;
import com.warehouse.returning.domain.vo.ReturnRequestOperator;

public interface OperatorReturnsServicePort {

    boolean acceptsReturns(final OperatorId operatorId);

    List<ReturnRequestOperator> findOperatorsAcceptingReturns();
}
