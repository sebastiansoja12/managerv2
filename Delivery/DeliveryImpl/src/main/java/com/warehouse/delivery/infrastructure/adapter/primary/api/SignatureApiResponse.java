package com.warehouse.delivery.infrastructure.adapter.primary.api;

import java.time.Instant;

import com.warehouse.delivery.domain.enumeration.SignatureMethod;

public record SignatureApiResponse(SignatureIdDto id,
                                   String signerName,
                                   Instant signedAt,
                                   SignatureMethod signatureMethod,
                                   String documentReference,
                                   String signature) {
}
