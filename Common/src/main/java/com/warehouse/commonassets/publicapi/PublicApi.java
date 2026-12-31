package com.warehouse.commonassets.publicapi;

import jakarta.servlet.http.HttpServletRequest;

public final class PublicApi {

    public static final String V1_PATH = "/external/v1";

    private static final String ROOT_PATH = "/external/";

    private PublicApi() {
    }

    public static boolean isPublicApi(final HttpServletRequest request) {
        return request.getRequestURI().startsWith(request.getContextPath() + ROOT_PATH);
    }
}
