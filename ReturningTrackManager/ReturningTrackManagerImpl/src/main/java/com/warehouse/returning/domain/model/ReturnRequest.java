package com.warehouse.returning.domain.model;

import java.util.List;

import com.warehouse.returning.domain.vo.DepartmentId;
import com.warehouse.returning.domain.vo.TenantId;
import com.warehouse.returning.domain.vo.UserId;


public class ReturnRequest {
    private List<ReturnPackageRequest> requests;
    private DepartmentId issuerDepartmentId;
    private UserId issuerUserId;
    private TenantId tenantId;

    public ReturnRequest() {
    }

    public ReturnRequest(final DepartmentId issuerDepartmentId, final UserId issuerUserId,
                         final List<ReturnPackageRequest> requests) {
        this(issuerDepartmentId, issuerUserId, null, requests);
    }

    public ReturnRequest(final DepartmentId issuerDepartmentId, final UserId issuerUserId,
                         final TenantId tenantId, final List<ReturnPackageRequest> requests) {
        this.issuerDepartmentId = issuerDepartmentId;
        this.issuerUserId = issuerUserId;
        this.tenantId = tenantId;
        this.requests = requests;
    }

    public DepartmentId getIssuerDepartmentId() {
        return issuerDepartmentId;
    }

    public void setIssuerDepartmentId(final DepartmentId issuerDepartmentId) {
        this.issuerDepartmentId = issuerDepartmentId;
    }

    public UserId getIssuerUserId() {
        return issuerUserId;
    }

    public void setIssuerUserId(final UserId issuerUserId) {
        this.issuerUserId = issuerUserId;
    }

    public TenantId getTenantId() {
        return tenantId;
    }

    public void setTenantId(final TenantId tenantId) {
        this.tenantId = tenantId;
    }

    public List<ReturnPackageRequest> getRequests() {
        return requests;
    }

    public void setRequests(final List<ReturnPackageRequest> requests) {
        this.requests = requests;
    }
}
