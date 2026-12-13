package com.warehouse.handovertoken.domain.service;

import java.security.SecureRandom;

import com.warehouse.handovertoken.domain.vo.HandoverTokenCode;

public class HandoverTokenCodeGenerator {

    private static final int CODE_BOUND = 1_000_000;

    private final SecureRandom secureRandom = new SecureRandom();

    public HandoverTokenCode generate() {
        return new HandoverTokenCode(String.format("%06d", secureRandom.nextInt(CODE_BOUND)));
    }
}
