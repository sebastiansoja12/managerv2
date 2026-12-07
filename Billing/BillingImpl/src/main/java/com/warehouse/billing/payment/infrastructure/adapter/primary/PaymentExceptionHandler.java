package com.warehouse.billing.payment.infrastructure.adapter.primary;

import com.warehouse.billing.payment.domain.exception.PaymentNotReadyException;
import com.warehouse.billing.payment.infrastructure.adapter.primary.api.PaymentRetryApiResponse;
import com.warehouse.commonassets.exception.ProblemCode;
import com.warehouse.commonassets.exception.ProblemDetails;
import com.warehouse.commonassets.exception.ProblemDetailsException;
import jakarta.persistence.OptimisticLockException;
import jakarta.servlet.http.HttpServletRequest;
import org.hibernate.StaleStateException;
import org.springframework.core.annotation.Order;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.dao.OptimisticLockingFailureException;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

@Order(0)
@RestControllerAdvice(assignableTypes = {PaymentController.class, ExternalPaymentController.class,
        FakeGatewayController.class})
public class PaymentExceptionHandler {

    @ExceptionHandler(PaymentNotReadyException.class)
    public ResponseEntity<PaymentRetryApiResponse> handlePaymentNotReady(final PaymentNotReadyException exception) {
        return ResponseEntity.status(404).contentType(MediaType.APPLICATION_JSON)
                .body(new PaymentRetryApiResponse(2));
    }

    @ExceptionHandler(DataIntegrityViolationException.class)
    public ResponseEntity<ProblemDetails> handleConcurrentPayment(final DataIntegrityViolationException exception,
                                                                  final HttpServletRequest request) {
        return concurrentModification("Payment was opened concurrently, retry the request", request);
    }

    @ExceptionHandler({OptimisticLockingFailureException.class, OptimisticLockException.class,
            StaleStateException.class})
    public ResponseEntity<ProblemDetails> handleStalePayment(final RuntimeException exception,
                                                             final HttpServletRequest request) {
        return concurrentModification("Payment was changed by another request, reload it and retry", request);
    }

    private ResponseEntity<ProblemDetails> concurrentModification(final String detail,
                                                                  final HttpServletRequest request) {
        final ProblemDetailsException problem = new ProblemDetailsException(
                ProblemCode.PAYMENT_CONCURRENT_MODIFICATION, HttpStatus.CONFLICT.value(), detail);
        return ResponseEntity.status(HttpStatus.CONFLICT).contentType(MediaType.APPLICATION_PROBLEM_JSON)
                .body(ProblemDetails.fromException(problem, request.getRequestURI(),
                        HttpStatus.CONFLICT.getReasonPhrase()));
    }
}
