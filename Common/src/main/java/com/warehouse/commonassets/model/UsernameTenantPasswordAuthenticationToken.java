package com.warehouse.commonassets.model;

import com.warehouse.commonassets.identificator.DepartmentId;
import com.warehouse.commonassets.identificator.TenantId;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.GrantedAuthority;

import java.util.Collection;

public class UsernameTenantPasswordAuthenticationToken extends UsernamePasswordAuthenticationToken {
    
    private final TenantId operatorId;

    private final DepartmentId departmentId;
    
	public UsernameTenantPasswordAuthenticationToken(final Object principal, final Object operatorId,
			final Object credentials, final Collection<? extends GrantedAuthority> authorities) {
        this(principal, operatorId, null, credentials, authorities);
    }

	public UsernameTenantPasswordAuthenticationToken(final Object principal, final Object operatorId,
			final DepartmentId departmentId, final Object credentials,
			final Collection<? extends GrantedAuthority> authorities) {
        super(principal, credentials, authorities);
        this.operatorId = (TenantId) operatorId;
        this.departmentId = departmentId;
    }
    
    public TenantId getOperatorId() {
        return operatorId;
    }

    public DepartmentId getDepartmentId() {
        return departmentId;
    }
}
