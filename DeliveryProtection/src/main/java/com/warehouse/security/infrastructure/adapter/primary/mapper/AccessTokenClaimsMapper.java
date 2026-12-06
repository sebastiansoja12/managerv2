package com.warehouse.security.infrastructure.adapter.primary.mapper;

import com.warehouse.deliveryprotection.identificator.DepartmentId;
import com.warehouse.deliveryprotection.identificator.OperatorId;
import com.warehouse.deliveryprotection.identificator.UserId;
import com.warehouse.jwtsecurity.AccessTokenClaims;
import com.warehouse.jwtsecurity.AccessTokenPrincipalMapper;
import com.warehouse.security.domain.vo.UserContext;

public class AccessTokenClaimsMapper implements AccessTokenPrincipalMapper {

    @Override
    public UserContext map(final AccessTokenClaims accessTokenClaims) {
        return new UserContext(new UserId(accessTokenClaims.userId().value()),
                new OperatorId(accessTokenClaims.operatorId().value()),
                new DepartmentId(accessTokenClaims.departmentId().value()));
    }
}
