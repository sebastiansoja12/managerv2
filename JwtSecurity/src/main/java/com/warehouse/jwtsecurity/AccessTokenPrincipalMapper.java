package com.warehouse.jwtsecurity;

public interface AccessTokenPrincipalMapper {

    Object map(final AccessTokenClaims accessTokenClaims);
}
