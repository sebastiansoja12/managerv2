package com.warehouse.commonassets.enumeration;

public enum ProcessType {
    CREATED, RETURN, ROUTE, REJECT, REROUTE, REDIRECT, MISS, CANCELED, COLLECT, PALLET_SCAN, PALLET_UNLOAD, HANDOVER, ACCEPT, OUT_FOR_DELIVERY;

    public boolean isUpdateProcessType() {
        return this.equals(REROUTE) || this.equals(REDIRECT);
    }

    public boolean isCreateProcessType() {
        return this.equals(CREATED);
    }

    public boolean isDeliveryProcessType() {
        return this.equals(ROUTE) || this.equals(MISS);
    }

    public boolean isReturnProcessType() {
        return this.equals(RETURN) || this.equals(REJECT);
    }
}
