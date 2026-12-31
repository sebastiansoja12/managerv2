package com.warehouse.exceptionhandler;

import com.warehouse.commonassets.exception.ProblemCode;
import com.warehouse.commonassets.exception.ProblemDetailsException;
import com.warehouse.commonassets.publicapi.ProblemResponses;
import com.warehouse.commonassets.publicapi.PublicApi;

import jakarta.servlet.http.HttpServletRequest;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.TypeMismatchException;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.web.ErrorResponse;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ControllerAdvice;

@ControllerAdvice
public class ExceptionHandler {

    private static final Logger log = LoggerFactory.getLogger(ExceptionHandler.class);

    @org.springframework.web.bind.annotation.ExceptionHandler(ProblemDetailsException.class)
    public ResponseEntity<Object> handleProblemDetails(final ProblemDetailsException ex,
                                                       final HttpServletRequest request) {
        log.warn("Handled application exception on {}: {}", request.getRequestURI(), ex.getMessage(), ex);
        return ProblemResponses.of(ex, request);
    }

    @org.springframework.web.bind.annotation.ExceptionHandler(AccessDeniedException.class)
    public ResponseEntity<Object> handleAccessDenied(final AccessDeniedException ex,
                                                     final HttpServletRequest request) {
        return ProblemResponses.of(new ProblemDetailsException(ProblemCode.ACCESS_DENIED, 403, "Access denied"),
                request);
    }

    @org.springframework.web.bind.annotation.ExceptionHandler(HttpMessageNotReadableException.class)
    public ResponseEntity<Object> handleUnreadableBody(final HttpMessageNotReadableException ex,
                                                       final HttpServletRequest request) {
        log.warn("Unreadable request body on {}: {}", request.getRequestURI(), ex.getMessage());
        return ProblemResponses.of(new ProblemDetailsException(ProblemCode.MALFORMED_REQUEST, 400,
                "Malformed request body"), request);
    }

    @org.springframework.web.bind.annotation.ExceptionHandler(TypeMismatchException.class)
    public ResponseEntity<Object> handleTypeMismatch(final TypeMismatchException ex,
                                                     final HttpServletRequest request) {
        log.warn("Invalid request value on {}: {}", request.getRequestURI(), ex.getMessage());
        return ProblemResponses.of(new ProblemDetailsException(ProblemCode.INVALID_PARAMETER, 400,
                "Invalid value of parameter '" + ex.getPropertyName() + "'"), request);
    }

    @org.springframework.web.bind.annotation.ExceptionHandler(IllegalArgumentException.class)
    public ResponseEntity<Object> handleIllegalArgument(final IllegalArgumentException ex,
                                                        final HttpServletRequest request) {
        log.warn("Rejected request argument on {}: {}", request.getRequestURI(), ex.getMessage());
        return ProblemResponses.of(new ProblemDetailsException(ProblemCode.INVALID_ARGUMENT, 400,
                ex.getMessage() != null ? ex.getMessage() : "Invalid request"), request);
    }

    @org.springframework.web.bind.annotation.ExceptionHandler(Exception.class)
    public ResponseEntity<Object> handleUnexpected(final Exception ex,
                                                   final HttpServletRequest request) {
        if (ex instanceof ErrorResponse errorResponse) {
            log.warn("Rejected request on {}: {}", request.getRequestURI(), ex.getMessage());
            final ProblemCode code = ex instanceof MethodArgumentNotValidException
                    ? ProblemCode.VALIDATION_FAILED
                    : ProblemCode.REQUEST_REJECTED;
            return ProblemResponses.of(new ProblemDetailsException(code, errorResponse.getStatusCode().value(),
                    errorResponse.getBody().getDetail()), request);
        }
        log.error("Unhandled application exception on {}: {}", request.getRequestURI(), ex.getMessage(), ex);
        return ProblemResponses.of(new ProblemDetailsException(ProblemCode.INTERNAL_ERROR, 500,
                ex.getMessage() != null && !PublicApi.isPublicApi(request)
                        ? ex.getMessage() : "Unexpected error"), request);
    }
}
