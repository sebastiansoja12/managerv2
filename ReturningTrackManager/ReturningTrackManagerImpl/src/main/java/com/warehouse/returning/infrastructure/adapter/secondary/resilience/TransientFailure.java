package com.warehouse.returning.infrastructure.adapter.secondary.resilience;

import java.util.function.Predicate;

import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.RestClientException;

public class TransientFailure implements Predicate<Throwable> {

    @Override
    public boolean test(final Throwable throwable) {
        return throwable instanceof RestClientException && !(throwable instanceof HttpClientErrorException);
    }
}
