package com.warehouse.commonassets.model;

import com.warehouse.commonassets.identificator.DepartmentId;
import com.warehouse.commonassets.identificator.TenantId;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.GrantedAuthority;

import java.util.Collection;

public class UsernameTenantPasswordAuthenticationToken extends UsernamePasswordAuthenticationToken {
    
    private final TenantId tenantId;

    private final DepartmentId departmentId;
    
	public UsernameTenantPasswordAuthenticationToken(final Object principal, final Object tenantId,
			final Object credentials, final Collection<? extends GrantedAuthority> authorities) {
        this(principal, tenantId, null, credentials, authorities);
    }

	public UsernameTenantPasswordAuthenticationToken(final Object principal, final Object tenantId,
			final DepartmentId departmentId, final Object credentials,
			final Collection<? extends GrantedAuthority> authorities) {
        super(principal, credentials, authorities);
        this.tenantId = (TenantId) tenantId;
        this.departmentId = departmentId;
    }
    
    public TenantId getTenantId() {
        return tenantId;
    }

    public DepartmentId getDepartmentId() {
        return departmentId;
    }
}
