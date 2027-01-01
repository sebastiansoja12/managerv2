package com.warehouse.delivery.application.port.secondary;

import java.util.Optional;

import com.warehouse.commonassets.identificator.SignatureId;
import com.warehouse.delivery.domain.model.Signature;

public interface SignatureRepository {

    Optional<Signature> findById(final SignatureId signatureId);

    void save(final Signature signature);
}
