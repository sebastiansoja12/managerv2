package com.warehouse.returntoken.domain.service;

import java.security.SecureRandom;

public class ReturnTokenCodeGenerator {

    private static final int CODE_BOUND = 1_000_000;

    private final SecureRandom secureRandom = new SecureRandom();

    public String generate() {
        return String.format("%06d", secureRandom.nextInt(CODE_BOUND));
    }
}
