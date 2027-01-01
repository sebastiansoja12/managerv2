package com.warehouse.delivery.infrastructure.adapter.secondary;

import java.util.Optional;

import com.warehouse.commonassets.identificator.SignatureId;
import com.warehouse.delivery.application.port.secondary.SignatureRepository;
import com.warehouse.delivery.domain.model.Signature;
import com.warehouse.delivery.infrastructure.adapter.secondary.entity.SignatureEntity;

public class SignatureRepositoryImpl implements SignatureRepository {

    private final DeliverySignatureReadRepository repository;

    public SignatureRepositoryImpl(final DeliverySignatureReadRepository repository) {
        this.repository = repository;
    }

    @Override
    public Optional<Signature> findById(final SignatureId signatureId) {
        return this.repository.findById(signatureId)
                .map(entity -> new Signature(entity.getSignatureId(), entity.getSignerName(), entity.getSignedAt(),
                        entity.getSignatureMethod(), entity.getDocumentReference(), entity.getSignature()));
    }

    @Override
    public void save(final Signature signature) {
        this.repository.save(new SignatureEntity(signature.getSignatureId(), signature.getSignerName(),
                signature.getSignedAt(), signature.getSignatureMethod(), signature.getDocumentReference(),
                signature.getSignature()));
    }
}
