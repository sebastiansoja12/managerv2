package com.warehouse.delivery.domain.model;

import java.nio.charset.StandardCharsets;
import java.time.Instant;

import com.warehouse.commonassets.identificator.SignatureId;
import com.warehouse.delivery.domain.enumeration.DeliveryFailure;
import com.warehouse.delivery.domain.enumeration.SignatureMethod;
import com.warehouse.delivery.domain.exception.DeliveryModificationException;

public class Signature {

    private final SignatureId signatureId;
    private final String signerName;
    private final Instant signedAt;
    private final SignatureMethod signatureMethod;
    private final String documentReference;
    private final byte[] signature;

    public Signature(final SignatureId signatureId,
                     final String signerName,
                     final Instant signedAt,
                     final SignatureMethod signatureMethod,
                     final String documentReference,
                     final byte[] signature) {
        this.signatureId = signatureId;
        this.signerName = signerName;
        this.signedAt = signedAt;
        this.signatureMethod = signatureMethod;
        this.documentReference = documentReference;
        this.signature = signature;
    }

    public Signature(final String signerName,
                     final SignatureMethod signatureMethod,
                     final String documentReference,
                     final byte[] signature) {
        this(SignatureId.nextId(), signerName, Instant.now(), signatureMethod, documentReference, signature);
    }

    public static Signature handwritten(final SignatureId signatureId, final String signerName,
                                        final String content) {
        if (content == null || content.isBlank()) {
            throw new DeliveryModificationException(DeliveryFailure.SIGNATURE_CONTENT_REQUIRED.message());
        }
        return new Signature(signatureId, signerName, Instant.now(), SignatureMethod.HANDWRITTEN, null,
                content.getBytes(StandardCharsets.UTF_8));
    }

    public SignatureId getSignatureId() {
        return signatureId;
    }

    public String getSignerName() {
        return signerName;
    }

    public Instant getSignedAt() {
        return signedAt;
    }

    public SignatureMethod getSignatureMethod() {
        return signatureMethod;
    }

    public String getDocumentReference() {
        return documentReference;
    }

    public byte[] getSignature() {
        return signature;
    }
}
