package com.warehouse.commonassets.exception;

import java.util.LinkedHashMap;
import java.util.Map;

public class ProblemDetailsException extends RuntimeException {

    private static final String CODE_PROPERTY = "code";

    private final ProblemCode code;
    private final int status;
    private final String detail;
    private final Map<String, Object> properties;

    public ProblemDetailsException(final ProblemCode code, final int status, final String detail) {
        this(code, status, detail, null);
    }

    public ProblemDetailsException(final ProblemCode code,
                                   final int status,
                                   final String detail,
                                   final Map<String, Object> properties) {
        super(detail);
        this.code = code;
        this.status = status;
        this.detail = detail;
        this.properties = new LinkedHashMap<>();
        this.properties.put(CODE_PROPERTY, code.name());
        if (properties != null) {
            properties.forEach((key, value) -> {
                if (!CODE_PROPERTY.equals(key)) {
                    this.properties.put(key, value);
                }
            });
        }
    }

    public ProblemDetailsException withProperty(final String key, final Object value) {
        final Map<String, Object> merged = new LinkedHashMap<>(this.properties);
        merged.put(key, value);
        return new ProblemDetailsException(this.code, this.status, this.detail, merged);
    }

    public ProblemCode getCode() {
        return code;
    }

    public int getStatus() {
        return status;
    }

    public String getDetail() {
        return detail;
    }

    public Map<String, Object> getProperties() {
        return properties;
    }
}
