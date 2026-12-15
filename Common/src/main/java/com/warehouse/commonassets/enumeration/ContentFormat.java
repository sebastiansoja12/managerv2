package com.warehouse.commonassets.enumeration;

public enum ContentFormat {
    XML,
    JSON,
    TEXT;

    public static ContentFormat of(final String request, final String response) {
        final String content = request != null && !request.isBlank() ? request : response;
        if (content == null || content.isBlank()) {
            return null;
        }
        final String trimmed = content.strip();
        if (trimmed.startsWith("<")) {
            return XML;
        }
        if (trimmed.startsWith("{") || trimmed.startsWith("[")) {
            return JSON;
        }
        return TEXT;
    }
}
