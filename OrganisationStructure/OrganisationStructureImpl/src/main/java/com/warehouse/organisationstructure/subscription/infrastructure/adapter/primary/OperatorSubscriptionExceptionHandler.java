package com.warehouse.organisationstructure.subscription.infrastructure.adapter.primary;

import com.warehouse.commonassets.exception.ProblemCode;
import com.warehouse.commonassets.exception.ProblemDetails;
import com.warehouse.commonassets.exception.ProblemDetailsException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.ConstraintViolationException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.core.annotation.Order;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;

@Order(0)
@RestControllerAdvice(assignableTypes = {OperatorSubscriptionController.class, CurrentSubscriptionController.class})
public class OperatorSubscriptionExceptionHandler {

    private static final Logger log = LoggerFactory.getLogger(OperatorSubscriptionExceptionHandler.class);

    @ExceptionHandler(MethodArgumentTypeMismatchException.class)
    public ResponseEntity<ProblemDetails> handleInvalidOperatorId(final MethodArgumentTypeMismatchException exception,
                                                                  final HttpServletRequest request) {
        return badRequest(ProblemCode.INVALID_PARAMETER, "Operator id must be a positive number", request);
    }

    @ExceptionHandler({MethodArgumentNotValidException.class, ConstraintViolationException.class,
            HttpMessageNotReadableException.class})
    public ResponseEntity<ProblemDetails> handleInvalidRequest(final Exception exception,
                                                               final HttpServletRequest request) {
        return badRequest(ProblemCode.VALIDATION_FAILED,
                "Subscription plan, start date and end date are required in ISO format (yyyy-MM-dd)", request);
    }

    private ResponseEntity<ProblemDetails> badRequest(final ProblemCode code,
                                                      final String detail,
                                                      final HttpServletRequest request) {
        log.warn("Operator subscription request rejected on {}: {}", request.getRequestURI(), detail);
        final ProblemDetailsException problem = new ProblemDetailsException(code, HttpStatus.BAD_REQUEST.value(),
                detail);
        return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                .contentType(MediaType.APPLICATION_PROBLEM_JSON)
                .body(ProblemDetails.fromException(problem, request.getRequestURI(),
                        HttpStatus.BAD_REQUEST.getReasonPhrase()));
    }
}
