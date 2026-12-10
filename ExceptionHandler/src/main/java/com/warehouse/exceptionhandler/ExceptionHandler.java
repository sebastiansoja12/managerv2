package com.warehouse.exceptionhandler;

import com.warehouse.commonassets.exception.ProblemCode;
import com.warehouse.commonassets.exception.ProblemDetails;
import com.warehouse.commonassets.exception.ProblemDetailsException;

import jakarta.servlet.http.HttpServletRequest;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.TypeMismatchException;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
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
    public ResponseEntity<ProblemDetails> handleProblemDetails(final ProblemDetailsException ex,
                                                               final HttpServletRequest request) {
        log.warn("Handled application exception on {}: {}", resolveRequestUri(request), ex.getMessage(), ex);
        return problem(ex, request);
    }

    @org.springframework.web.bind.annotation.ExceptionHandler(AccessDeniedException.class)
    public ResponseEntity<ProblemDetails> handleAccessDenied(final AccessDeniedException ex,
                                                            final HttpServletRequest request) {
        return problem(new ProblemDetailsException(ProblemCode.ACCESS_DENIED, 403, "Access denied"), request);
    }

    @org.springframework.web.bind.annotation.ExceptionHandler(HttpMessageNotReadableException.class)
    public ResponseEntity<ProblemDetails> handleUnreadableBody(final HttpMessageNotReadableException ex,
                                                               final HttpServletRequest request) {
        log.warn("Unreadable request body on {}: {}", resolveRequestUri(request), ex.getMessage());
        return problem(new ProblemDetailsException(ProblemCode.MALFORMED_REQUEST, 400, "Malformed request body"),
                request);
    }

    @org.springframework.web.bind.annotation.ExceptionHandler(TypeMismatchException.class)
    public ResponseEntity<ProblemDetails> handleTypeMismatch(final TypeMismatchException ex,
                                                             final HttpServletRequest request) {
        log.warn("Invalid request value on {}: {}", resolveRequestUri(request), ex.getMessage());
        return problem(new ProblemDetailsException(ProblemCode.INVALID_PARAMETER, 400,
                "Invalid value of parameter '" + ex.getPropertyName() + "'"), request);
    }

    @org.springframework.web.bind.annotation.ExceptionHandler(IllegalArgumentException.class)
    public ResponseEntity<ProblemDetails> handleIllegalArgument(final IllegalArgumentException ex,
                                                                final HttpServletRequest request) {
        log.warn("Rejected request argument on {}: {}", resolveRequestUri(request), ex.getMessage());
        return problem(new ProblemDetailsException(ProblemCode.INVALID_ARGUMENT, 400,
                ex.getMessage() != null ? ex.getMessage() : "Invalid request"), request);
    }

    @org.springframework.web.bind.annotation.ExceptionHandler(Exception.class)
    public ResponseEntity<ProblemDetails> handleUnexpected(final Exception ex,
                                                           final HttpServletRequest request) {
        if (ex instanceof ErrorResponse errorResponse) {
            log.warn("Rejected request on {}: {}", resolveRequestUri(request), ex.getMessage());
            final ProblemCode code = ex instanceof MethodArgumentNotValidException
                    ? ProblemCode.VALIDATION_FAILED
                    : ProblemCode.REQUEST_REJECTED;
            return problem(new ProblemDetailsException(code, errorResponse.getStatusCode().value(),
                    errorResponse.getBody().getDetail()), request);
        }
        log.error("Unhandled application exception on {}: {}", resolveRequestUri(request), ex.getMessage(), ex);
        return problem(new ProblemDetailsException(ProblemCode.INTERNAL_ERROR, 500,
                ex.getMessage() != null ? ex.getMessage() : "Unexpected error"), request);
    }

    private ResponseEntity<ProblemDetails> problem(final ProblemDetailsException ex, final HttpServletRequest request) {
        final ProblemDetails body = ProblemDetails.fromException(ex, request != null ? request.getRequestURI() : null,
                reasonPhrase(ex.getStatus()));
        return ResponseEntity
                .status(ex.getStatus())
                .contentType(MediaType.APPLICATION_PROBLEM_JSON)
                .body(body);
    }

    private String reasonPhrase(final int status) {
        final HttpStatus httpStatus = HttpStatus.resolve(status);
        return httpStatus != null ? httpStatus.getReasonPhrase() : "Error";
    }

    private String resolveRequestUri(final HttpServletRequest request) {
        return request != null ? request.getRequestURI() : "unknown";
    }
}
