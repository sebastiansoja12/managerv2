package com.warehouse.delivery.infrastructure.adapter.secondary;

import org.springframework.data.jpa.repository.JpaRepository;

import com.warehouse.commonassets.identificator.SignatureId;
import com.warehouse.delivery.infrastructure.adapter.secondary.entity.SignatureEntity;

public interface DeliverySignatureReadRepository extends JpaRepository<SignatureEntity, SignatureId> {
}
