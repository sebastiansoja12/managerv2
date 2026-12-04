package com.warehouse.security.infrastructure.adapter.primary;

import java.security.GeneralSecurityException;
import java.security.KeyFactory;
import java.security.PublicKey;
import java.security.interfaces.RSAPublicKey;
import java.security.spec.X509EncodedKeySpec;
import java.util.Base64;

public final class JwtPublicKeys {

    private static final int MINIMUM_RSA_KEY_BITS = 2048;

    private JwtPublicKeys() {
    }

    public static PublicKey parse(final String encodedKey) {
        if (encodedKey == null || encodedKey.isBlank() || encodedKey.contains("${")) {
            throw new IllegalStateException("JWT configuration is incomplete: set JWT_PUBLIC_KEY");
        }
        final RSAPublicKey publicKey;
        try {
            final byte[] keyBytes = Base64.getMimeDecoder().decode(encodedKey
                    .replaceAll("-----(BEGIN|END) [A-Z ]+-----", "")
                    .replaceAll("\\s", ""));
            publicKey = (RSAPublicKey) KeyFactory.getInstance("RSA").generatePublic(new X509EncodedKeySpec(keyBytes));
        } catch (final GeneralSecurityException | IllegalArgumentException | ClassCastException exception) {
            throw new IllegalStateException("jwt.public-key must be a Base64 encoded X.509 RSA public key "
                    + "matching the manager application", exception);
        }
        if (publicKey.getModulus().bitLength() < MINIMUM_RSA_KEY_BITS) {
            throw new IllegalStateException("jwt.public-key must have at least " + MINIMUM_RSA_KEY_BITS + " bits");
        }
        return publicKey;
    }
}
