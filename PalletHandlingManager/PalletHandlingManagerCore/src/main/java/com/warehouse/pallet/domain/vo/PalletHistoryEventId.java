package com.warehouse.pallet.domain.vo;

import java.util.UUID;

public record PalletHistoryEventId(UUID value) {

    public static PalletHistoryEventId nextId() {
        return new PalletHistoryEventId(UUID.randomUUID());
    }
}
