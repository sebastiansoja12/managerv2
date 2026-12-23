package com.warehouse.returning.domain.vo;

import com.warehouse.commonassets.identificator.TenantId;

public record ReturnRequestOperator(TenantId operatorId, String name) {
}
