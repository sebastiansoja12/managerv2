package com.warehouse.returning.domain.service;

import java.security.SecureRandom;

import com.warehouse.returning.domain.vo.ReturnRequestCodeValue;

public class ReturnRequestCodeValueGenerator {

    private static final int CODE_BOUND = 1_000_000;

    private final SecureRandom secureRandom = new SecureRandom();

    public ReturnRequestCodeValue generate() {
        return new ReturnRequestCodeValue("%06d".formatted(secureRandom.nextInt(CODE_BOUND)));
    }
}
