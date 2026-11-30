package com.warehouse.geocoding.configuration;

import java.util.function.Predicate;

import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.HttpServerErrorException;
import org.springframework.web.client.ResourceAccessException;

public class GeocodingCircuitBreakerFailurePredicate implements Predicate<Throwable> {

    @Override
    public boolean test(final Throwable throwable) {
        return throwable instanceof ResourceAccessException
                || throwable instanceof HttpServerErrorException
                || throwable instanceof HttpClientErrorException.TooManyRequests;
    }
}
