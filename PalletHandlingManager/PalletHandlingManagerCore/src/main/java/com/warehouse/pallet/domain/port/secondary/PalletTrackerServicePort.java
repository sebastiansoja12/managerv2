package com.warehouse.pallet.domain.port.secondary;

import com.warehouse.pallet.domain.model.PalletHistoryEntry;

public interface PalletTrackerServicePort {

    void publish(final PalletHistoryEntry entry);
}
