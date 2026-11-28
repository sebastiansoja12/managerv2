package com.warehouse.auth;

import java.security.KeyPair;
import java.security.KeyPairGenerator;
import java.security.NoSuchAlgorithmException;
import java.util.Base64;

public final class TestJwtKeys {

    public static final KeyPair KEY_PAIR = generate();
    public static final KeyPair OTHER_KEY_PAIR = generate();

    private TestJwtKeys() {
    }

    public static String privateKey() {
        return Base64.getEncoder().encodeToString(KEY_PAIR.getPrivate().getEncoded());
    }

    public static String publicKey() {
        return Base64.getEncoder().encodeToString(KEY_PAIR.getPublic().getEncoded());
    }

    public static String otherPublicKey() {
        return Base64.getEncoder().encodeToString(OTHER_KEY_PAIR.getPublic().getEncoded());
    }

    private static KeyPair generate() {
        try {
            final KeyPairGenerator generator = KeyPairGenerator.getInstance("RSA");
            generator.initialize(2048);
            return generator.generateKeyPair();
        } catch (final NoSuchAlgorithmException exception) {
            throw new IllegalStateException(exception);
        }
    }
}
