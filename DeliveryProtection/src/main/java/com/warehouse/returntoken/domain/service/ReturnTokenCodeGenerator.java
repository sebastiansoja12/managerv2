package com.warehouse.returntoken.domain.service;

import java.security.SecureRandom;

import com.warehouse.returntoken.domain.vo.ReturnTokenCode;

public class ReturnTokenCodeGenerator {

    private static final int CODE_BOUND = 1_000_000;

    private final SecureRandom secureRandom = new SecureRandom();

    public ReturnTokenCode generate() {
        return new ReturnTokenCode(String.format("%06d", secureRandom.nextInt(CODE_BOUND)));
    }
}
