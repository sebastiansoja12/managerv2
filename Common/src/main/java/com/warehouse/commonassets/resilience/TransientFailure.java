package com.warehouse.commonassets.resilience;

import java.util.function.Predicate;

import org.springframework.web.client.HttpServerErrorException;
import org.springframework.web.client.ResourceAccessException;

import com.warehouse.commonassets.exception.ProblemDetailsException;

public class TransientFailure implements Predicate<Throwable> {

    private static final int SERVER_ERROR = 500;

    @Override
    public boolean test(final Throwable throwable) {
        return throwable instanceof ResourceAccessException
                || throwable instanceof HttpServerErrorException
                || throwable instanceof ProblemDetailsException problem && problem.getStatus() >= SERVER_ERROR;
    }
}
