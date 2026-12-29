package com.warehouse.delivery.api.event;

import java.time.Instant;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.warehouse.commonassets.enumeration.delivery.DeliveryDerivationType;
import com.warehouse.commonassets.identificator.DepartmentId;
import com.warehouse.delivery.api.dto.DeliveryTargetDto;
import com.warehouse.eventoutbox.integration.annotation.IntegrationEventType;

@JsonIgnoreProperties(ignoreUnknown = true)
@IntegrationEventType(value = "delivery.derivation-requested", version = 1, topic = DeliveryTopics.REQUESTS)
public class DeliveryDerivationRequestedIntegrationEvent extends DeliveryRequestedIntegrationEvent {

    private final DeliveryTargetDto source;
    private final DeliveryDerivationType derivationType;
    private final DepartmentId destinationDepartmentId;
    private final boolean signatureRequired;

    @JsonCreator
    public DeliveryDerivationRequestedIntegrationEvent(
            @JsonProperty("target") final DeliveryTargetDto target,
            @JsonProperty("source") final DeliveryTargetDto source,
            @JsonProperty("derivationType") final DeliveryDerivationType derivationType,
            @JsonProperty("destinationDepartmentId") final DepartmentId destinationDepartmentId,
            @JsonProperty("signatureRequired") final boolean signatureRequired,
            @JsonProperty("requestedAt") final Instant requestedAt) {
        super(target, requestedAt);
        this.source = source;
        this.derivationType = derivationType;
        this.destinationDepartmentId = destinationDepartmentId;
        this.signatureRequired = signatureRequired;
    }

    @JsonProperty("source")
    public DeliveryTargetDto source() {
        return this.source;
    }

    @JsonProperty("derivationType")
    public DeliveryDerivationType derivationType() {
        return this.derivationType;
    }

    @JsonProperty("destinationDepartmentId")
    public DepartmentId destinationDepartmentId() {
        return this.destinationDepartmentId;
    }

    @JsonProperty("signatureRequired")
    public boolean signatureRequired() {
        return this.signatureRequired;
    }
}
