package com.warehouse.deliverynetwork.application.exception;

public class MissingTenantContextException extends RuntimeException {

    public MissingTenantContextException() {
        super("Current tenant context is required for delivery network operations");
    }
}
