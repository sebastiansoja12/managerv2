package com.warehouse.returntoken.infrastructure.adapter.secondary.security;

import java.nio.charset.StandardCharsets;
import java.security.GeneralSecurityException;
import java.util.HexFormat;

import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;

import com.warehouse.returntoken.domain.service.ReturnTokenCodeHasher;
import com.warehouse.returntoken.domain.vo.ReturnTokenCode;

public class HmacReturnTokenCodeHasher implements ReturnTokenCodeHasher {

    private static final String ALGORITHM = "HmacSHA256";

    private final SecretKeySpec secretKey;

    public HmacReturnTokenCodeHasher(final String secret) {
        if (secret == null || secret.isBlank() || secret.contains("${")) {
            throw new IllegalStateException("Return token configuration is incomplete: set RETURN_TOKEN_CODE_SECRET");
        }
        this.secretKey = new SecretKeySpec(secret.getBytes(StandardCharsets.UTF_8), ALGORITHM);
    }

    @Override
    public String hash(final ReturnTokenCode code) {
        try {
            final Mac mac = Mac.getInstance(ALGORITHM);
            mac.init(secretKey);
            return HexFormat.of().formatHex(mac.doFinal(code.value().getBytes(StandardCharsets.UTF_8)));
        } catch (final GeneralSecurityException exception) {
            throw new IllegalStateException("Return token code could not be hashed", exception);
        }
    }
}
