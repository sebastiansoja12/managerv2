package com.warehouse.deliveryreturn.domain.vo;

import java.util.Objects;

import com.warehouse.deliveryreturn.domain.enumeration.ProcessType;

public final class SupplierCodeRequest {
    private final String supplierCode;
    private final Long parcelId;
    private final ProcessType processType;

    public SupplierCodeRequest(final String supplierCode,
                               final Long parcelId,
                               final ProcessType processType) {
        this.supplierCode = supplierCode;
        this.parcelId = parcelId;
        this.processType = processType;
    }

    public String getSupplierCode() {
        return supplierCode;
    }

    public Long getParcelId() {
        return parcelId;
    }

    public ProcessType getProcessType() {
        return processType;
    }

    @Override
    public boolean equals(final Object o) {
        if (this == o) {
            return true;
        }
        if (!(o instanceof SupplierCodeRequest other)) {
            return false;
        }
        return Objects.equals(supplierCode, other.supplierCode)
                && Objects.equals(parcelId, other.parcelId)
                && Objects.equals(processType, other.processType);
    }

    @Override
    public int hashCode() {
        return Objects.hash(supplierCode, parcelId, processType);
    }

    @Override
    public String toString() {
        return "SupplierCodeRequest(supplierCode=" + supplierCode
                + ", parcelId=" + parcelId
                + ", processType=" + processType + ")";
    }
}
