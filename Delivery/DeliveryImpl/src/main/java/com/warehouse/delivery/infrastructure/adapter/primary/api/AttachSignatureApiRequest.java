package com.warehouse.delivery.infrastructure.adapter.primary.api;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;

public record AttachSignatureApiRequest(@NotNull @Valid SignatureIdDto signatureId) {
}
