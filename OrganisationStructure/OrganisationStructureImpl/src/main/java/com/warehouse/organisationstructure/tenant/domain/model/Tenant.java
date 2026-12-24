package com.warehouse.organisationstructure.tenant.domain.model;

import java.time.Instant;
import java.time.LocalDate;
import java.util.Objects;

import com.warehouse.commonassets.identificator.TenantId;
import com.warehouse.commonassets.identificator.TaxId;
import com.warehouse.commonassets.identificator.UserId;
import com.warehouse.organisationstructure.tenant.domain.enumeration.TenantFailureReason;
import com.warehouse.organisationstructure.tenant.domain.enumeration.TenantStatus;
import com.warehouse.organisationstructure.tenant.domain.vo.TenantDetails;
import com.warehouse.organisationstructure.tenant.domain.vo.TenantProvisioningDetails;
import com.warehouse.organisationstructure.tenant.domain.vo.TenantSnapshot;
import com.warehouse.organisationstructure.tenant.domain.vo.TenantState;

public class Tenant {

    private TenantId tenantId;
    private UserId registeringUserId;
    private TaxId taxId;
    private boolean supportsLockers;
    private boolean supportsInternationalShipping;
    private boolean supportsCashOnDelivery;
    private String contactPhone;
    private String contactEmail;
    private String companyName;
    private LocalDate contractStartDate;
    private LocalDate contractEndDate;
    private LocalDate foundedDate;
    private TenantProvisioningDetails provisioningDetails;
    private TenantStatus status;
    private Instant createdAt;
    private Instant updatedAt;

    private Tenant(final TenantState state) {
        this.tenantId = Objects.requireNonNull(state.tenantId(), "TenantId must not be null");
        this.registeringUserId = state.registeringUserId();
        applyDetails(Objects.requireNonNull(state.details(), "Tenant details must not be null"));
        this.taxId = Objects.requireNonNull(taxId, "Tax id must not be null");
        this.companyName = Objects.requireNonNull(companyName, "Company name must not be null");
        this.provisioningDetails = state.provisioningDetails();
        this.status = Objects.requireNonNull(state.status(), "Tenant status must not be null");
        this.createdAt = Objects.requireNonNull(state.createdAt(), "CreatedAt must not be null");
        this.updatedAt = Objects.requireNonNull(state.updatedAt(), "UpdatedAt must not be null");
    }

    static Tenant issue(final TenantId tenantId,
                          final TenantDetails details,
                          final TenantProvisioningDetails provisioningDetails,
                          final Instant now) {
        return new Tenant(new TenantState(tenantId, null, details, provisioningDetails,
                TenantStatus.ACTIVE, now, now));
    }

    public static Tenant rehydrate(final TenantState state) {
        return new Tenant(state);
    }

    public TenantId getTenantId() {
        return tenantId;
    }

    public UserId getRegisteringUserId() {
        return registeringUserId;
    }

    public TaxId getTaxId() {
        return taxId;
    }

    public boolean isSupportsLockers() {
        return supportsLockers;
    }

    public boolean isSupportsInternationalShipping() {
        return supportsInternationalShipping;
    }

    public boolean isSupportsCashOnDelivery() {
        return supportsCashOnDelivery;
    }

    public String getContactPhone() {
        return contactPhone;
    }

    public String getContactEmail() {
        return contactEmail;
    }

    public String getCompanyName() {
        return companyName;
    }

    public LocalDate getContractStartDate() {
        return contractStartDate;
    }

    public LocalDate getContractEndDate() {
        return contractEndDate;
    }

    public LocalDate getFoundedDate() {
        return foundedDate;
    }

    public TenantProvisioningDetails getProvisioningDetails() {
        return provisioningDetails;
    }

    public TenantStatus getStatus() {
        return status;
    }

    public Instant getCreatedAt() {
        return createdAt;
    }

    public Instant getUpdatedAt() {
        return updatedAt;
    }

    public boolean isActive() {
        return TenantStatus.ACTIVE.equals(status);
    }

    public void update(final TenantDetails details, final TenantStatus status, final Instant now) {
        if (details.taxId() == null) {
            throw new IllegalArgumentException(TenantFailureReason.TAX_ID_REQUIRED.message());
        }
        if (details.companyName() == null || details.companyName().isBlank()) {
            throw new IllegalArgumentException(TenantFailureReason.COMPANY_NAME_REQUIRED.message());
        }
        if (status == null) {
            throw new IllegalArgumentException(TenantFailureReason.STATUS_REQUIRED.message());
        }
        applyDetails(details);
        this.status = status;
        this.updatedAt = now;
    }

    public void assignRegisteringUser(final UserId userId, final Instant now) {
        this.registeringUserId = userId;
        this.updatedAt = now;
    }

    public TenantState state() {
        return new TenantState(tenantId, registeringUserId, details(), provisioningDetails, status, createdAt,
                updatedAt);
    }

    public TenantSnapshot snapshot() {
        return new TenantSnapshot(
                tenantId,
                registeringUserId,
                taxId,
                supportsLockers,
                supportsInternationalShipping,
                supportsCashOnDelivery,
                contactPhone,
                contactEmail,
                companyName,
                contractStartDate,
                contractEndDate,
                foundedDate,
                provisioningDetails,
                status,
                createdAt,
                updatedAt
        );
    }

    private TenantDetails details() {
        return new TenantDetails(taxId, supportsLockers, supportsInternationalShipping, supportsCashOnDelivery,
                contactPhone, contactEmail, companyName, contractStartDate, contractEndDate, foundedDate);
    }

    private void applyDetails(final TenantDetails details) {
        this.taxId = details.taxId();
        this.supportsLockers = details.supportsLockers();
        this.supportsInternationalShipping = details.supportsInternationalShipping();
        this.supportsCashOnDelivery = details.supportsCashOnDelivery();
        this.contactPhone = details.contactPhone();
        this.contactEmail = details.contactEmail();
        this.companyName = details.companyName();
        this.contractStartDate = details.contractStartDate();
        this.contractEndDate = details.contractEndDate();
        this.foundedDate = details.foundedDate();
    }
}
