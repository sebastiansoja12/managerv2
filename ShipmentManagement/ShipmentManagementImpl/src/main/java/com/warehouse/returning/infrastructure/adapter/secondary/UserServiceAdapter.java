package com.warehouse.returning.infrastructure.adapter.secondary;

import java.util.Optional;

import org.springframework.stereotype.Component;

import com.warehouse.auth.UserApiService;
import com.warehouse.commonassets.identificator.UserId;
import com.warehouse.returning.application.port.secondary.UserServicePort;
import com.warehouse.returning.domain.vo.ReturnAssignee;

@Component("returningUserServiceAdapter")
public class UserServiceAdapter implements UserServicePort {

    private final UserApiService userApiService;

    public UserServiceAdapter(final UserApiService userApiService) {
        this.userApiService = userApiService;
    }

    @Override
    public Optional<ReturnAssignee> findById(final UserId userId) {
        return Optional.ofNullable(userApiService.findById(userId))
                .map(user -> new ReturnAssignee(userId, user.username(), user.departmentCode(),
                        Boolean.TRUE.equals(user.deleted())));
    }
}
