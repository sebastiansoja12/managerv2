package com.warehouse.auth.application.service;

import java.security.GeneralSecurityException;
import java.security.KeyFactory;
import java.security.PrivateKey;
import java.security.PublicKey;
import java.security.interfaces.RSAPrivateCrtKey;
import java.security.interfaces.RSAPublicKey;
import java.security.spec.PKCS8EncodedKeySpec;
import java.security.spec.X509EncodedKeySpec;
import java.util.Base64;

public final class JwtKeys {

    private static final int MINIMUM_RSA_KEY_BITS = 2048;

    private JwtKeys() {
    }

    public static PrivateKey privateKey(final String encodedKey) {
        try {
            return KeyFactory.getInstance("RSA").generatePrivate(new PKCS8EncodedKeySpec(decode(encodedKey)));
        } catch (final GeneralSecurityException | IllegalArgumentException exception) {
            throw new IllegalStateException("jwt.private-key must be a Base64 encoded PKCS#8 RSA private key",
                    exception);
        }
    }

    public static PublicKey publicKey(final String encodedKey) {
        final RSAPublicKey publicKey;
        try {
            publicKey = (RSAPublicKey) KeyFactory.getInstance("RSA")
                    .generatePublic(new X509EncodedKeySpec(decode(encodedKey)));
        } catch (final GeneralSecurityException | IllegalArgumentException | ClassCastException exception) {
            throw new IllegalStateException("jwt.public-key must be a Base64 encoded X.509 RSA public key",
                    exception);
        }
        if (publicKey.getModulus().bitLength() < MINIMUM_RSA_KEY_BITS) {
            throw new IllegalStateException("jwt.public-key must have at least " + MINIMUM_RSA_KEY_BITS + " bits");
        }
        return publicKey;
    }

    public static void requireMatchingPair(final PrivateKey privateKey, final PublicKey publicKey) {
        if (!(privateKey instanceof final RSAPrivateCrtKey rsaPrivateKey)
                || !(publicKey instanceof final RSAPublicKey rsaPublicKey)
                || !rsaPrivateKey.getModulus().equals(rsaPublicKey.getModulus())) {
            throw new IllegalStateException("jwt.private-key and jwt.public-key are not a matching RSA key pair");
        }
    }

    static byte[] decode(final String encodedKey) {
        if (encodedKey == null || encodedKey.isBlank()) {
            throw new IllegalArgumentException("JWT key is not configured");
        }
        return Base64.getMimeDecoder().decode(encodedKey.replaceAll("-----(BEGIN|END) [A-Z ]+-----", "")
                .replaceAll("\\s", ""));
    }
}
