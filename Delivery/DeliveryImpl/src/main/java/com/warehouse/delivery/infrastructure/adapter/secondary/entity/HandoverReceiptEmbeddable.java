package com.warehouse.delivery.infrastructure.adapter.secondary.entity;

import com.warehouse.commonassets.enumeration.HandoverPlace;
import jakarta.persistence.Column;
import jakarta.persistence.Embeddable;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;

@Embeddable
public record HandoverReceiptEmbeddable(
        @Column(name = "handover_place")
        @Enumerated(EnumType.STRING)
        HandoverPlace handoverPlace,
        @Column(name = "handover_received_by")
        String receivedBy,
        @Column(name = "handover_note", length = 200)
        String note) {
}
