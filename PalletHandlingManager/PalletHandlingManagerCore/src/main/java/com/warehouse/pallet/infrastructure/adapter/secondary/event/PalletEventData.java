package com.warehouse.pallet.infrastructure.adapter.secondary.event;

import com.warehouse.pallet.configuration.identificator.PalletId;
import com.warehouse.pallet.domain.enumeration.PalletStatus;

public record PalletEventData(PalletId palletId, PalletStatus palletStatus, String details) {
}
