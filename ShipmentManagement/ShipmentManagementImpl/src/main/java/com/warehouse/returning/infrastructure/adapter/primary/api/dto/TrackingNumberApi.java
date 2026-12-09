package com.warehouse.returning.infrastructure.adapter.primary.api.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record TrackingNumberApi(@NotBlank @Size(max = 64) String value) {
}
