package com.warehouse.organisationstructure.operator.domain.model;

import java.time.Instant;
import java.time.LocalDate;
import java.util.Objects;

import com.warehouse.commonassets.identificator.OperatorId;
import com.warehouse.commonassets.identificator.TaxId;
import com.warehouse.commonassets.identificator.UserId;
import com.warehouse.organisationstructure.operator.domain.enumeration.OperatorFailureReason;
import com.warehouse.organisationstructure.operator.domain.enumeration.OperatorStatus;
import com.warehouse.organisationstructure.operator.domain.vo.OperatorDetails;
import com.warehouse.organisationstructure.operator.domain.vo.OperatorProvisioningDetails;
import com.warehouse.organisationstructure.operator.domain.vo.OperatorSnapshot;
import com.warehouse.organisationstructure.operator.domain.vo.OperatorState;

public class Operator {

    private OperatorId operatorId;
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
    private OperatorProvisioningDetails provisioningDetails;
    private OperatorStatus status;
    private Instant createdAt;
    private Instant updatedAt;

    private Operator(final OperatorState state) {
        this.operatorId = Objects.requireNonNull(state.operatorId(), "OperatorId must not be null");
        this.registeringUserId = state.registeringUserId();
        applyDetails(Objects.requireNonNull(state.details(), "Operator details must not be null"));
        this.taxId = Objects.requireNonNull(taxId, "Tax id must not be null");
        this.companyName = Objects.requireNonNull(companyName, "Company name must not be null");
        this.provisioningDetails = state.provisioningDetails();
        this.status = Objects.requireNonNull(state.status(), "Operator status must not be null");
        this.createdAt = Objects.requireNonNull(state.createdAt(), "CreatedAt must not be null");
        this.updatedAt = Objects.requireNonNull(state.updatedAt(), "UpdatedAt must not be null");
    }

    static Operator issue(final OperatorId operatorId,
                          final OperatorDetails details,
                          final OperatorProvisioningDetails provisioningDetails,
                          final Instant now) {
        return new Operator(new OperatorState(operatorId, null, details, provisioningDetails,
                OperatorStatus.ACTIVE, now, now));
    }

    public static Operator rehydrate(final OperatorState state) {
        return new Operator(state);
    }

    public OperatorId getOperatorId() {
        return operatorId;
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

    public OperatorProvisioningDetails getProvisioningDetails() {
        return provisioningDetails;
    }

    public OperatorStatus getStatus() {
        return status;
    }

    public Instant getCreatedAt() {
        return createdAt;
    }

    public Instant getUpdatedAt() {
        return updatedAt;
    }

    public boolean isActive() {
        return OperatorStatus.ACTIVE.equals(status);
    }

    public void update(final OperatorDetails details, final OperatorStatus status, final Instant now) {
        if (details.taxId() == null) {
            throw new IllegalArgumentException(OperatorFailureReason.TAX_ID_REQUIRED.message());
        }
        if (details.companyName() == null || details.companyName().isBlank()) {
            throw new IllegalArgumentException(OperatorFailureReason.COMPANY_NAME_REQUIRED.message());
        }
        if (status == null) {
            throw new IllegalArgumentException(OperatorFailureReason.STATUS_REQUIRED.message());
        }
        applyDetails(details);
        this.status = status;
        this.updatedAt = now;
    }

    public void assignRegisteringUser(final UserId userId, final Instant now) {
        this.registeringUserId = userId;
        this.updatedAt = now;
    }

    public OperatorState state() {
        return new OperatorState(operatorId, registeringUserId, details(), provisioningDetails, status, createdAt,
                updatedAt);
    }

    public OperatorSnapshot snapshot() {
        return new OperatorSnapshot(
                operatorId,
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

    private OperatorDetails details() {
        return new OperatorDetails(taxId, supportsLockers, supportsInternationalShipping, supportsCashOnDelivery,
                contactPhone, contactEmail, companyName, contractStartDate, contractEndDate, foundedDate);
    }

    private void applyDetails(final OperatorDetails details) {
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
