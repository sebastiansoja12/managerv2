package com.warehouse.auth.application.service;

import com.warehouse.auth.domain.vo.DecodedApiTenant;

public interface JwtDecodeService {
    DecodedApiTenant decodeJwt(final String token);
}
