package com.warehouse.delivery.api.event;

import java.time.Instant;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.warehouse.commonassets.identificator.SignatureId;
import com.warehouse.delivery.api.dto.DeliveryHandoverReceiptDto;
import com.warehouse.delivery.api.dto.DeliveryTargetDto;
import com.warehouse.eventoutbox.integration.annotation.IntegrationEventType;

@JsonIgnoreProperties(ignoreUnknown = true)
@IntegrationEventType(value = "delivery-target.delivered", version = 1, topic = DeliveryTopics.TARGETS)
public class DeliveryTargetDeliveredIntegrationEvent extends DeliveryTargetIntegrationEvent {

    private final SignatureId signatureId;
    private final DeliveryHandoverReceiptDto handoverReceipt;

    @JsonCreator
    public DeliveryTargetDeliveredIntegrationEvent(
            @JsonProperty("target") final DeliveryTargetDto target,
            @JsonProperty("signatureId") final SignatureId signatureId,
            @JsonProperty("handoverReceipt") final DeliveryHandoverReceiptDto handoverReceipt,
            @JsonProperty("reportedAt") final Instant reportedAt) {
        super(target, reportedAt);
        this.signatureId = signatureId;
        this.handoverReceipt = handoverReceipt;
    }

    @JsonProperty("signatureId")
    public SignatureId signatureId() {
        return this.signatureId;
    }

    @JsonProperty("handoverReceipt")
    public DeliveryHandoverReceiptDto handoverReceipt() {
        return this.handoverReceipt;
    }
}
