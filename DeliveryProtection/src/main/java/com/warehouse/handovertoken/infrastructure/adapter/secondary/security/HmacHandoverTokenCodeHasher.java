package com.warehouse.handovertoken.infrastructure.adapter.secondary.security;

import java.nio.charset.StandardCharsets;
import java.security.GeneralSecurityException;
import java.util.HexFormat;

import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;

import com.warehouse.deliveryprotection.identificator.ShipmentId;
import com.warehouse.handovertoken.domain.service.HandoverTokenCodeHasher;
import com.warehouse.handovertoken.domain.vo.HandoverTokenCode;

public class HmacHandoverTokenCodeHasher implements HandoverTokenCodeHasher {

    private static final String ALGORITHM = "HmacSHA256";

    private final SecretKeySpec secretKey;

    public HmacHandoverTokenCodeHasher(final String secret) {
        if (secret == null || secret.isBlank() || secret.contains("${")) {
            throw new IllegalStateException(
                    "Handover token configuration is incomplete: set HANDOVER_TOKEN_CODE_SECRET");
        }
        this.secretKey = new SecretKeySpec(secret.getBytes(StandardCharsets.UTF_8), ALGORITHM);
    }

    @Override
    public String hash(final ShipmentId shipmentId, final HandoverTokenCode code) {
        try {
            final Mac mac = Mac.getInstance(ALGORITHM);
            mac.init(secretKey);
            final String input = shipmentId.value() + ":" + code.value();
            return HexFormat.of().formatHex(mac.doFinal(input.getBytes(StandardCharsets.UTF_8)));
        } catch (final GeneralSecurityException exception) {
            throw new IllegalStateException("Handover token code could not be hashed", exception);
        }
    }
}
