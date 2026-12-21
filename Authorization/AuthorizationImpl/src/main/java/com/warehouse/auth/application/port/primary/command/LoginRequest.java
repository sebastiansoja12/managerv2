package com.warehouse.auth.application.port.primary.command;


import com.warehouse.auth.infrastructure.dto.LoginRequestDto;


public record LoginRequest(String username, String password) {

	public static LoginRequest from(final LoginRequestDto loginRequest) {
		return new LoginRequest(loginRequest.username(), loginRequest.password());
	}
}
