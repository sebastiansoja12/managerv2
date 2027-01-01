package com.warehouse.billing.payment.infrastructure.adapter.primary;

import com.warehouse.billing.payment.domain.exception.PaymentNotReadyException;
import com.warehouse.billing.payment.infrastructure.adapter.primary.api.PaymentRetryApiResponse;
import com.warehouse.commonassets.exception.ProblemCode;
import com.warehouse.commonassets.exception.ProblemDetailsException;
import com.warehouse.commonassets.publicapi.ProblemResponses;
import com.warehouse.commonassets.publicapi.PublicApi;
import jakarta.persistence.OptimisticLockException;
import jakarta.servlet.http.HttpServletRequest;
import org.hibernate.StaleStateException;
import org.springframework.core.annotation.Order;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.dao.OptimisticLockingFailureException;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

@Order(0)
@RestControllerAdvice(assignableTypes = {PaymentController.class, ExternalPaymentController.class,
        FakeGatewayController.class})
public class PaymentExceptionHandler {

    private static final int RETRY_AFTER_SECONDS = 2;

    @ExceptionHandler(PaymentNotReadyException.class)
    public ResponseEntity<Object> handlePaymentNotReady(final PaymentNotReadyException exception,
                                                        final HttpServletRequest request) {
        if (PublicApi.isPublicApi(request)) {
            final ProblemDetailsException problem = new ProblemDetailsException(ProblemCode.PAYMENT_NOT_READY,
                    HttpStatus.NOT_FOUND.value(), exception.getMessage());
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .header(HttpHeaders.RETRY_AFTER, String.valueOf(RETRY_AFTER_SECONDS))
                    .contentType(MediaType.APPLICATION_PROBLEM_JSON)
                    .body(ProblemResponses.body(problem, request));
        }
        return ResponseEntity.status(HttpStatus.NOT_FOUND).contentType(MediaType.APPLICATION_JSON)
                .body(new PaymentRetryApiResponse(RETRY_AFTER_SECONDS));
    }

    @ExceptionHandler(DataIntegrityViolationException.class)
    public ResponseEntity<Object> handleConcurrentPayment(final DataIntegrityViolationException exception,
                                                          final HttpServletRequest request) {
        return concurrentModification("Payment was opened concurrently, retry the request", request);
    }

    @ExceptionHandler({OptimisticLockingFailureException.class, OptimisticLockException.class,
            StaleStateException.class})
    public ResponseEntity<Object> handleStalePayment(final RuntimeException exception,
                                                     final HttpServletRequest request) {
        return concurrentModification("Payment was changed by another request, reload it and retry", request);
    }

    private ResponseEntity<Object> concurrentModification(final String detail,
                                                          final HttpServletRequest request) {
        return ProblemResponses.of(new ProblemDetailsException(ProblemCode.PAYMENT_CONCURRENT_MODIFICATION,
                HttpStatus.CONFLICT.value(), detail), request);
    }
}
