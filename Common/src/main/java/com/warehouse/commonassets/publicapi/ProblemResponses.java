package com.warehouse.commonassets.publicapi;

import com.warehouse.commonassets.exception.ProblemDetails;
import com.warehouse.commonassets.exception.ProblemDetailsException;

import jakarta.servlet.http.HttpServletRequest;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;

public final class ProblemResponses {

    private ProblemResponses() {
    }

    public static ResponseEntity<Object> of(final ProblemDetailsException exception,
                                            final HttpServletRequest request) {
        return ResponseEntity
                .status(exception.getStatus())
                .contentType(MediaType.APPLICATION_PROBLEM_JSON)
                .body(body(exception, request));
    }

    public static Object body(final ProblemDetailsException exception, final HttpServletRequest request) {
        final ProblemDetails details = ProblemDetails.fromException(exception, request.getRequestURI(),
                reasonPhrase(exception.getStatus()));
        return PublicApi.isPublicApi(request) ? PublicApiProblem.from(exception, details) : details;
    }

    private static String reasonPhrase(final int status) {
        final HttpStatus httpStatus = HttpStatus.resolve(status);
        return httpStatus != null ? httpStatus.getReasonPhrase() : "Error";
    }
}
