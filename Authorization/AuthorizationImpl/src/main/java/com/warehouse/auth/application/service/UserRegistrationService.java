package com.warehouse.auth.application.service;

import com.warehouse.auth.application.port.primary.result.RegisterResponse;
import com.warehouse.auth.application.port.secondary.DepartmentServicePort;
import com.warehouse.auth.application.port.secondary.UserEventPublisher;
import com.warehouse.auth.application.port.secondary.UserRepository;
import com.warehouse.auth.domain.event.UserCreatedEvent;
import com.warehouse.auth.domain.model.OrganizationUser;
import com.warehouse.auth.domain.vo.UserResponse;
import com.warehouse.commonassets.identificator.DepartmentCode;
import com.warehouse.commonassets.identificator.UserId;

public class UserRegistrationService {

    private final UserRepository userRepository;

    private final DepartmentServicePort departmentServicePort;

    private final UserEventPublisher userEventPublisher;

    public UserRegistrationService(final UserRepository userRepository,
                                   final DepartmentServicePort departmentServicePort,
                                   final UserEventPublisher userEventPublisher) {
        this.userRepository = userRepository;
        this.departmentServicePort = departmentServicePort;
        this.userEventPublisher = userEventPublisher;
    }

    public UserId nextUserId() {
        return new UserId((System.currentTimeMillis() % 900000) + 100000);
    }

    public RegisterResponse register(final OrganizationUser user) {
        this.userRepository.createOrUpdate(user);
        final DepartmentCode departmentCode = this.departmentServicePort.getDepartmentCode(user.getDepartmentId());
        this.userEventPublisher.publish(new UserCreatedEvent(user.snapshot()));
        return new RegisterResponse(UserResponse.from(user, departmentCode));
    }
}
