package com.warehouse.auth.infrastructure.adapter.primary;

import com.warehouse.auth.ServiceTokenApiService;
import com.warehouse.auth.application.service.JwtService;
import com.warehouse.commonassets.identificator.DepartmentId;
import com.warehouse.commonassets.identificator.OperatorId;

public class ServiceTokenApiServiceAdapter implements ServiceTokenApiService {

    private static final String RETURN_REQUEST_PRINCIPAL = "public-return-request";
    private static final long RETURN_REQUEST_TOKEN_EXPIRATION_MILLIS = 60_000L;

    private final JwtService jwtService;

    public ServiceTokenApiServiceAdapter(final JwtService jwtService) {
        this.jwtService = jwtService;
    }

    @Override
    public String issueReturnRequestToken(final OperatorId operatorId, final DepartmentId departmentId) {
        return jwtService.generateServiceToken(operatorId, departmentId, RETURN_REQUEST_PRINCIPAL,
                RETURN_REQUEST_TOKEN_EXPIRATION_MILLIS);
    }
}
