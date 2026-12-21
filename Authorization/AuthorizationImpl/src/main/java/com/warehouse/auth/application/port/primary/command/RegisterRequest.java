package com.warehouse.auth.application.port.primary.command;

import java.util.Objects;

import org.apache.commons.lang3.StringUtils;

import com.warehouse.auth.domain.exception.AuthenticationErrorException;
import com.warehouse.auth.infrastructure.dto.RegisterRequestDto;
import com.warehouse.commonassets.identificator.DepartmentCode;

public class RegisterRequest {

    private String email;

    private String username;

    private String password;

    private String firstName;

    private String lastName;

    private String role;

    private DepartmentCode departmentCode;

    private String language;

	public RegisterRequest(final DepartmentCode departmentCode, final String email, final String firstName,
			final String lastName, final String password, final String role, final String username, final String language) {
		this.departmentCode = departmentCode;
		this.email = email;
		this.firstName = firstName;
		this.lastName = lastName;
		this.password = password;
		this.role = role;
		this.username = username;
        this.language = language;
	}

    public DepartmentCode getDepartmentCode() {
        return departmentCode;
    }

    public void setDepartmentCode(final DepartmentCode departmentCode) {
        this.departmentCode = departmentCode;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(final String email) {
        Objects.requireNonNull(email, "email is marked non-null but is null");
        this.email = email;
    }

    public String getFirstName() {
        return firstName;
    }

    public void setFirstName(final String firstName) {
        this.firstName = firstName;
    }

    public String getLastName() {
        return lastName;
    }

    public void setLastName(final String lastName) {
        this.lastName = lastName;
    }

    public String getPassword() {
        return password;
    }

    public void setPassword(final String password) {
        Objects.requireNonNull(password, "password is marked non-null but is null");
        this.password = password;
    }

    public String getRole() {
        return role;
    }

    public void setRole(final String role) {
        this.role = role;
    }

    public void setUsername(final String username) {
        this.username = username;
    }

    public String getLanguage() {
        return language;
    }

    public void setLanguage(final String language) {
        this.language = language;
    }

    public static RegisterRequest from(final RegisterRequestDto req) {
        if (StringUtils.isEmpty(req.username())) {
            throw new IllegalArgumentException("Username cannot be empty");
        }
		return new RegisterRequest(new DepartmentCode(req.departmentCode()), req.email(), req.firstName(),
				req.lastName(), req.password(), req.role(), req.username(), req.language());
    }

    public String getUsername() {
        if (StringUtils.isEmpty(username)) {
            throw new AuthenticationErrorException("Username cannot be empty");
        }
        return username;
    }
}
