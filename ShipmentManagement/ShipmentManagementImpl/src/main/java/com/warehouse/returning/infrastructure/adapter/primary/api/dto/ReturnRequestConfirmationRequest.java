package com.warehouse.returning.infrastructure.adapter.primary.api.dto;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;

public record ReturnRequestConfirmationRequest(
        @NotNull @Valid OperatorIdApi operatorId,
        @NotNull @Valid TrackingNumberApi trackingNumber,
        @NotBlank @Pattern(regexp = "\\d{6}", message = "Code must have 6 digits") String code,
        @Pattern(
                regexp = "DAMAGED|WRONG_ITEM|NO_LONGER_NEEDED|RECIPIENT_REFUSED|RECIPIENT_UNAVAILABLE|INVALID_ADDRESS|UNCLAIMED|SENDER_REQUESTED|OTHER",
                message = "Unsupported return reason code"
        )
        String reasonCode
) {
}
