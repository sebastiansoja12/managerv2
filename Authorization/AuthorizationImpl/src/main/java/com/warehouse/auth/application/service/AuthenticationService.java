package com.warehouse.auth.application.service;

import com.warehouse.auth.application.port.primary.result.LoginResponse;
import com.warehouse.auth.domain.vo.UsernamePasswordAuthentication;
import com.warehouse.commonassets.identificator.OperatorId;
import com.warehouse.commonassets.identificator.UserId;

public interface AuthenticationService {
    LoginResponse login(final UsernamePasswordAuthentication usernamePasswordAuthentication);
    LoginResponse refresh(final String refreshToken);
    void logout(final String refreshToken);
    UserId currentUserId();
    OperatorId currentOperatorId();

    void revokeSessions(final String username);
}
