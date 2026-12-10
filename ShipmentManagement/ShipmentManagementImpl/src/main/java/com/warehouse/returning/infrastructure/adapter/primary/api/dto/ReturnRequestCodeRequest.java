package com.warehouse.returning.infrastructure.adapter.primary.api.dto;

import jakarta.validation.Valid;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record ReturnRequestCodeRequest(
        @NotNull @Valid OperatorIdApi operatorId,
        @NotNull @Valid TrackingNumberApi trackingNumber,
        @NotBlank @Email @Size(max = 255) String email
) {
}
