package com.warehouse.routetracker.infrastructure.adapter.primary.mapper;

import com.warehouse.jwtsecurity.AccessTokenClaims;
import com.warehouse.jwtsecurity.AccessTokenPrincipalMapper;
import com.warehouse.routetracker.domain.vo.UserContext;
import com.warehouse.routetracker.domain.vo.identifier.DepartmentId;
import com.warehouse.routetracker.domain.vo.identifier.OperatorId;
import com.warehouse.routetracker.domain.vo.identifier.UserId;

public class AccessTokenClaimsMapper implements AccessTokenPrincipalMapper {

    @Override
    public UserContext map(final AccessTokenClaims accessTokenClaims) {
        return new UserContext(new UserId(accessTokenClaims.userId().value()),
                new OperatorId(accessTokenClaims.operatorId().value()),
                new DepartmentId(accessTokenClaims.departmentId().value()));
    }
}
