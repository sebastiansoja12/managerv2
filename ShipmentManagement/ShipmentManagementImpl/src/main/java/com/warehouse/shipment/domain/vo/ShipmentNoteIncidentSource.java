package com.warehouse.shipment.domain.vo;

import com.warehouse.commonassets.enumeration.ShipmentExceptionType;
import com.warehouse.commonassets.identificator.IncidentId;
import com.warehouse.shipment.domain.enumeration.IncidentNoteType;

import java.util.Objects;
import java.util.Optional;

public record ShipmentNoteIncidentSource(IncidentId incidentId, IncidentNoteType type, String reason) {

    public ShipmentNoteIncidentSource {
        Objects.requireNonNull(incidentId, "Incident ID cannot be null");
        Objects.requireNonNull(type, "Incident note type cannot be null");
    }

    public Optional<ShipmentExceptionType> exceptionType() {
        return switch (reason) {
            case "DAMAGED" -> Optional.of(ShipmentExceptionType.DAMAGED);
            case "INVALID_ADDRESS" -> Optional.of(ShipmentExceptionType.INVALID_ADDRESS);
            case null, default -> Optional.empty();
        };
    }
}
