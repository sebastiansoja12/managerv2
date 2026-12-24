package com.warehouse.commonassets.logging;

import com.warehouse.commonassets.model.UsernameTenantPasswordAuthenticationToken;

public class TenantLogConverter extends SecurityContextLogConverter {

    @Override
    protected String fromToken(final UsernameTenantPasswordAuthenticationToken token) {
        return token.getTenantId() == null ? NOT_AVAILABLE : String.valueOf(token.getTenantId().value());
    }

    @Override
    protected String mdcKey() {
        return "tenant";
    }
}
