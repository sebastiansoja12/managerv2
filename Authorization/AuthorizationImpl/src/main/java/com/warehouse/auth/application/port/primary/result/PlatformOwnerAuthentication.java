package com.warehouse.auth.application.port.primary.result;

public record PlatformOwnerAuthentication(String accessToken, String refreshToken) {
}
