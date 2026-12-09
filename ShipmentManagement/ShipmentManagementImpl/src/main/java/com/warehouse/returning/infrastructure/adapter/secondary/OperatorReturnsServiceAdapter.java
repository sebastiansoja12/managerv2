package com.warehouse.returning.infrastructure.adapter.secondary;

import java.util.Comparator;
import java.util.List;

import com.warehouse.commonassets.context.OperatorContext;
import com.warehouse.commonassets.enumeration.Feature;
import com.warehouse.commonassets.identificator.OperatorId;
import com.warehouse.organisationstructure.api.OperatorApiService;
import com.warehouse.organisationstructure.api.OperatorConfigurationApiService;
import com.warehouse.returning.application.port.secondary.OperatorReturnsServicePort;
import com.warehouse.returning.domain.vo.ReturnRequestOperator;

public class OperatorReturnsServiceAdapter implements OperatorReturnsServicePort {

    private final OperatorApiService operatorApiService;
    private final OperatorConfigurationApiService operatorConfigurationApiService;
    private final OperatorContext operatorContext;

    public OperatorReturnsServiceAdapter(final OperatorApiService operatorApiService,
                                         final OperatorConfigurationApiService operatorConfigurationApiService,
                                         final OperatorContext operatorContext) {
        this.operatorApiService = operatorApiService;
        this.operatorConfigurationApiService = operatorConfigurationApiService;
        this.operatorContext = operatorContext;
    }

    @Override
    public boolean acceptsReturns(final OperatorId operatorId) {
        return operatorApiService.isActive(operatorId) && operatorContext.runAs(operatorId,
                () -> operatorConfigurationApiService.getCurrentFeatures().contains(Feature.RETURN_SHIPMENTS));
    }

    @Override
    public List<ReturnRequestOperator> findOperatorsAcceptingReturns() {
        return operatorApiService.findActiveOperators().stream()
                .map(operator -> new OperatorId(operator.value()))
                .filter(this::acceptsReturns)
                .map(operatorId -> new ReturnRequestOperator(operatorId,
                        operatorApiService.getById(operatorId).companyName()))
                .sorted(Comparator.comparing(ReturnRequestOperator::name, String.CASE_INSENSITIVE_ORDER))
                .toList();
    }
}
