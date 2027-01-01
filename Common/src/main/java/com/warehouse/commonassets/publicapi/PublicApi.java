package com.warehouse.commonassets.publicapi;

import jakarta.servlet.http.HttpServletRequest;

public final class PublicApi {

    private static final String ROOT_PATH = "/external";

    public static final String V1_PATH = ROOT_PATH + "/v1";

    private PublicApi() {
    }

    public static boolean isPublicApi(final HttpServletRequest request) {
        return request.getRequestURI().startsWith(request.getContextPath() + ROOT_PATH + "/");
    }
}
