package com.warehouse.returning.api.event;

public final class ReturnPackageTopics {

    public static final String STATUS_CHANGED = "return.package.status.changed";

    public static final String CLIENT_RETURN_CREATED = "return.client.created";

    public static final String RETURN_REQUEST_CODE_ISSUED = "return.request.code.issued";

    private ReturnPackageTopics() {
    }
}
