package com.warehouse.auth.application.port.primary.result;

import com.warehouse.auth.domain.vo.Token;

public record LoginResponse(Token refreshToken, String username) {
}
