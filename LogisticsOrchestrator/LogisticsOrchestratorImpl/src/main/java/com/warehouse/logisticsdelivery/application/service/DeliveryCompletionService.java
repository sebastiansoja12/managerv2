package com.warehouse.logisticsdelivery.application.service;

import com.warehouse.logisticsdelivery.domain.vo.HandoverReceipt;
import com.warehouse.commonassets.identificator.SignatureId;
import com.warehouse.commonassets.repository.OperatorContextProvider;
import com.warehouse.logisticsdelivery.application.port.secondary.ShipmentServicePort;
import com.warehouse.logisticsdelivery.application.port.secondary.SignatureRepository;
import com.warehouse.logisticsdelivery.domain.enumeration.DeliveryTargetType;
import com.warehouse.logisticsdelivery.domain.enumeration.SignatureMethod;
import com.warehouse.logisticsdelivery.domain.event.DeliveryCompleted;
import com.warehouse.logisticsdelivery.domain.exception.DeliveryModificationException;
import com.warehouse.logisticsdelivery.domain.model.Delivery;
import com.warehouse.logisticsdelivery.domain.model.Signature;
import com.warehouse.logisticsdelivery.domain.vo.DeliverySnapshot;

import java.nio.charset.StandardCharsets;
import java.time.Instant;

public class DeliveryCompletionService {

    private final OperatorContextProvider operatorContextProvider;

    private final ShipmentServicePort shipmentServicePort;

    private final SignatureRepository signatureRepository;

    private final DeliveryChangeService deliveryChangeService;

    public DeliveryCompletionService(final OperatorContextProvider operatorContextProvider,
                                     final ShipmentServicePort shipmentServicePort,
                                     final SignatureRepository signatureRepository,
                                     final DeliveryChangeService deliveryChangeService) {
        this.operatorContextProvider = operatorContextProvider;
        this.shipmentServicePort = shipmentServicePort;
        this.signatureRepository = signatureRepository;
        this.deliveryChangeService = deliveryChangeService;
    }

    public DeliverySnapshot finish(final Delivery delivery, final SignatureId signatureId,
                                   final HandoverReceipt handoverReceipt) {
        delivery.complete(delivery.getSupplierId(), this.operatorContextProvider.currentUserId(),
                this.operatorContextProvider.currentDepartmentId(), signatureId, handoverReceipt);
        if (delivery.getTarget().type() == DeliveryTargetType.SHIPMENT && delivery.getShipmentId() != null) {
            this.shipmentServicePort.markDelivered(delivery.getShipmentId(), handoverReceipt);
        }
        return this.deliveryChangeService.save(delivery, DeliveryCompleted::new);
    }

    public void saveRecipientSignature(final SignatureId signatureId, final String signerName,
                                       final String signature) {
        if (signature == null || signature.isBlank()) {
            throw new DeliveryModificationException("Recipient signature content is required");
        }
        this.signatureRepository.save(new Signature(signatureId, signerName, Instant.now(),
                SignatureMethod.HANDWRITTEN, null, signature.getBytes(StandardCharsets.UTF_8)));
    }
}
