package com.warehouse.returning.infrastructure.adapter.secondary.mapper;

import org.springframework.http.HttpStatusCode;

import com.warehouse.returning.domain.enumeration.ErrorCode;

public final class ErrorCodeMapper {

    private ErrorCodeMapper() {
    }

    public static ErrorCode map(final HttpStatusCode statusCode) {
        if (statusCode.is4xxClientError()) {
            return ErrorCode.BAD_REQUEST;
        }
        return statusCode.is5xxServerError() ? ErrorCode.INTERNAL_SERVER_ERROR : ErrorCode.NOT_FOUND;
    }
}
