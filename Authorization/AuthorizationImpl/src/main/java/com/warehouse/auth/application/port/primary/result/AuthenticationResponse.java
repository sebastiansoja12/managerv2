package com.warehouse.auth.application.port.primary.result;

public record AuthenticationResponse(String accessToken, String refreshToken) {
}
