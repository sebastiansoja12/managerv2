package com.warehouse.pallet.infrastructure.adapter.primary.mapper;

import com.warehouse.jwtsecurity.AccessTokenClaims;
import com.warehouse.jwtsecurity.AccessTokenPrincipalMapper;
import com.warehouse.pallet.configuration.identificator.DepartmentId;
import com.warehouse.pallet.configuration.identificator.OperatorId;
import com.warehouse.pallet.domain.vo.UserContext;
import com.warehouse.pallet.domain.vo.UserId;

public class AccessTokenClaimsMapper implements AccessTokenPrincipalMapper {

    @Override
    public UserContext map(final AccessTokenClaims accessTokenClaims) {
        return new UserContext(new UserId(accessTokenClaims.userId().value(), accessTokenClaims.username().value()),
                new OperatorId(accessTokenClaims.operatorId().value()),
                new DepartmentId(accessTokenClaims.departmentId().value()));
    }
}
