package com.warehouse.auth.application.port.primary;

import com.warehouse.auth.application.port.primary.command.AdminCreateRequest;
import com.warehouse.auth.application.port.primary.command.CreateBusinessCustomerUserCommand;
import com.warehouse.auth.application.port.primary.command.CreateOperatorUserCommand;
import com.warehouse.auth.application.port.primary.command.CreateSupplierUserCommand;
import com.warehouse.auth.application.port.primary.command.CreateUserCommand;
import com.warehouse.auth.application.port.primary.command.RegisterRequest;
import com.warehouse.auth.application.port.primary.result.AuthenticationResponse;
import com.warehouse.auth.application.port.primary.command.LoginRequest;
import com.warehouse.auth.application.port.primary.result.RegisterResponse;
import com.warehouse.commonassets.identificator.UserId;

public interface AuthenticationPort {
    AuthenticationResponse login(final LoginRequest loginRequest);
    AuthenticationResponse refresh(final String refreshToken);
    RegisterResponse signup(final RegisterRequest registerRequest);
    UserId createUser(final CreateUserCommand command);
    UserId createOperatorUser(final CreateOperatorUserCommand command);
    UserId createSupplierUser(final CreateSupplierUserCommand command);
    UserId createBusinessCustomerUser(final CreateBusinessCustomerUserCommand command);
    UserId createAdminUser(final AdminCreateRequest request);
    void logout(final String refreshToken);
    void initiatePasswordReset(final String email);
}
