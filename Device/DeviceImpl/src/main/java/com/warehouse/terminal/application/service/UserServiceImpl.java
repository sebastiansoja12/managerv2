package com.warehouse.terminal.application.service;

import com.warehouse.commonassets.identificator.UserId;
import com.warehouse.commonassets.identificator.Username;
import com.warehouse.commonassets.identificator.DepartmentCode;
import com.warehouse.terminal.application.port.secondary.UserRepository;
import com.warehouse.terminal.domain.vo.User;
import com.warehouse.terminal.domain.vo.UserToken;

public class UserServiceImpl implements UserService {

    private final UserRepository userRepository;

    public UserServiceImpl(final UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    @Override
    public User findByUsername(final Username username) {
        return this.userRepository.findByUsername(username);
    }

    @Override
    public User findByUserId(final UserId userId) {
        return this.userRepository.findById(userId);
    }

    @Override
    public UserToken validateUser(final UserId userId) {
        return userRepository.obtainUserToken(userId);
    }

    @Override
    public Boolean existsByUserId(final UserId userId) {
        return userRepository.existsById(userId);
    }

    @Override
    public Boolean existsByUserIdAndDepartmentCode(final UserId userId, final DepartmentCode departmentCode) {
        return userRepository.existsByIdAndDepartmentCode(userId, departmentCode);
    }

    @Override
    public Boolean existsByUsername(final Username username) {
        return userRepository.existsByUsername(username);
    }
}
