package com.warehouse.returning.infrastructure.adapter.primary.api.dto;

import com.warehouse.returning.domain.enumeration.ReasonCode;
import com.warehouse.returning.domain.vo.ReturnPackageId;
import jakarta.validation.constraints.NotNull;

public record ChangeReasonCodeRequest(@NotNull ReturnPackageId returnPackageId, @NotNull ReasonCode reasonCode) {
}
