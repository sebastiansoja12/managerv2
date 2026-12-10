package com.warehouse.tracking.domain.exception;

import java.util.LinkedHashMap;
import java.util.Map;

import com.warehouse.commonassets.exception.ProblemCode;
import com.warehouse.commonassets.exception.ProblemDetailsException;

public class TrackingException extends ProblemDetailsException {

    public TrackingException(final TrackingErrorCode errorCode,
                             final int status,
                             final String detail,
                             final String requestId) {
        super(ProblemCode.valueOf(errorCode.name()), status, detail, properties(requestId));
    }

    private static Map<String, Object> properties(final String requestId) {
        final Map<String, Object> properties = new LinkedHashMap<>();
        if (requestId != null) {
            properties.put("requestId", requestId);
        }
        return properties;
    }
}
