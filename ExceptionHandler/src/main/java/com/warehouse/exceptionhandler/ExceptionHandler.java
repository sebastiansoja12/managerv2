package com.warehouse.exceptionhandler;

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
import org.springframework.web.bind.annotation.ControllerAdvice;

@ControllerAdvice
public class ExceptionHandler {

    private static final Logger log = LoggerFactory.getLogger(ExceptionHandler.class);

    @org.springframework.web.bind.annotation.ExceptionHandler(ProblemDetailsException.class)
    public ResponseEntity<ProblemDetails> handleProblemDetails(final ProblemDetailsException ex,
                                                               final HttpServletRequest request) {
        log.warn("Handled application exception on {}: {}", resolveRequestUri(request), ex.getMessage(), ex);
        final ProblemDetails body = ProblemDetails.fromException(ex, request != null ? request.getRequestURI() : null);
        return ResponseEntity
                .status(ex.getStatus())
                .contentType(MediaType.APPLICATION_PROBLEM_JSON)
                .body(body);
    }

    @org.springframework.web.bind.annotation.ExceptionHandler(AccessDeniedException.class)
    public ResponseEntity<ProblemDetails> handleAccessDenied(final AccessDeniedException ex,
                                                            final HttpServletRequest request) {
        final ProblemDetailsException forbidden = new ProblemDetailsException(
                "about:blank", "Forbidden", 403, "Access denied");
        final ProblemDetails body = ProblemDetails.fromException(forbidden, request != null ? request.getRequestURI() : null);
        return ResponseEntity
                .status(403)
                .contentType(MediaType.APPLICATION_PROBLEM_JSON)
                .body(body);
    }

    @org.springframework.web.bind.annotation.ExceptionHandler(HttpMessageNotReadableException.class)
    public ResponseEntity<ProblemDetails> handleUnreadableBody(final HttpMessageNotReadableException ex,
                                                               final HttpServletRequest request) {
        log.warn("Unreadable request body on {}: {}", resolveRequestUri(request), ex.getMessage());
        return clientError(HttpStatus.BAD_REQUEST, "Malformed request body", request);
    }

    @org.springframework.web.bind.annotation.ExceptionHandler(TypeMismatchException.class)
    public ResponseEntity<ProblemDetails> handleTypeMismatch(final TypeMismatchException ex,
                                                             final HttpServletRequest request) {
        log.warn("Invalid request value on {}: {}", resolveRequestUri(request), ex.getMessage());
        return clientError(HttpStatus.BAD_REQUEST, "Invalid value of parameter '" + ex.getPropertyName() + "'",
                request);
    }

    @org.springframework.web.bind.annotation.ExceptionHandler(IllegalArgumentException.class)
    public ResponseEntity<ProblemDetails> handleIllegalArgument(final IllegalArgumentException ex,
                                                                final HttpServletRequest request) {
        log.warn("Rejected request argument on {}: {}", resolveRequestUri(request), ex.getMessage());
        return clientError(HttpStatus.BAD_REQUEST, ex.getMessage() != null ? ex.getMessage() : "Invalid request",
                request);
    }

    @org.springframework.web.bind.annotation.ExceptionHandler(Exception.class)
    public ResponseEntity<ProblemDetails> handleUnexpected(final Exception ex,
                                                           final HttpServletRequest request) {
        if (ex instanceof ErrorResponse errorResponse) {
            final HttpStatus status = HttpStatus.valueOf(errorResponse.getStatusCode().value());
            log.warn("Rejected request on {}: {}", resolveRequestUri(request), ex.getMessage());
            return clientError(status, errorResponse.getBody().getDetail(), request);
        }
        log.error("Unhandled application exception on {}: {}", resolveRequestUri(request), ex.getMessage(), ex);
        final ProblemDetailsException fallback = new ProblemDetailsException(
                "about:blank",
                "Internal Server Error",
                500,
                ex.getMessage() != null ? ex.getMessage() : "Unexpected error");

        final ProblemDetails body = ProblemDetails.fromException(fallback, request != null ? request.getRequestURI() : null);
        return ResponseEntity
                .status(500)
                .contentType(MediaType.APPLICATION_PROBLEM_JSON)
                .body(body);
    }

    private ResponseEntity<ProblemDetails> clientError(final HttpStatus status, final String detail,
                                                       final HttpServletRequest request) {
        final ProblemDetailsException problem = new ProblemDetailsException("about:blank", status.getReasonPhrase(),
                status.value(), detail);
        return ResponseEntity
                .status(status)
                .contentType(MediaType.APPLICATION_PROBLEM_JSON)
                .body(ProblemDetails.fromException(problem, request != null ? request.getRequestURI() : null));
    }

    private String resolveRequestUri(final HttpServletRequest request) {
        return request != null ? request.getRequestURI() : "unknown";
    }
}
