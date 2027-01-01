package com.warehouse.delivery.application.port.primary;

import java.util.Objects;
import java.util.Optional;

import org.springframework.transaction.annotation.Transactional;

import com.warehouse.commonassets.identificator.DeliveryId;
import com.warehouse.delivery.application.port.primary.command.RegisterRecipientSignatureCommand;
import com.warehouse.delivery.application.port.secondary.SignatureRepository;
import com.warehouse.delivery.application.service.DeliveryFinder;
import com.warehouse.delivery.domain.model.Signature;
import com.warehouse.delivery.domain.vo.DeliveryStepSnapshot;

public class DeliverySignaturePortImpl implements DeliverySignaturePort {

    private final DeliveryFinder deliveryFinder;

    private final SignatureRepository signatureRepository;

    public DeliverySignaturePortImpl(final DeliveryFinder deliveryFinder,
                                     final SignatureRepository signatureRepository) {
        this.deliveryFinder = deliveryFinder;
        this.signatureRepository = signatureRepository;
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<Signature> findSignature(final DeliveryId deliveryId) {
        return this.deliveryFinder.get(deliveryId).snapshot().steps().reversed().stream()
                .map(DeliveryStepSnapshot::signatureId)
                .filter(Objects::nonNull)
                .findFirst()
                .flatMap(this.signatureRepository::findById);
    }

    @Override
    @Transactional
    public void registerRecipientSignature(final RegisterRecipientSignatureCommand command) {
        this.deliveryFinder.getLatest(command.target()).ensureRecipientSignature(command.signed());
        if (command.signed()) {
            this.signatureRepository.save(Signature.handwritten(command.signatureId(), command.signerName(),
                    command.signature()));
        }
    }
}
