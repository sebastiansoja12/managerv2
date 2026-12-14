package com.warehouse.deliveryhandover.application.port.secondary;

import com.warehouse.commonassets.identificator.ProcessId;

public interface SupplierConfigurationServicePort {
    boolean isRecipientSignatureRequired(final ProcessId processId);
}
