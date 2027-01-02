package com.warehouse.terminal.application.port.secondary;

import com.warehouse.commonassets.identificator.UserId;
import com.warehouse.terminal.domain.vo.User;

public interface UserServicePort {
    User findUserById(final UserId userId);
    User findUserByUsername(final String username);
}
