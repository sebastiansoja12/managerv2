package com.warehouse.auth.application.service;

import com.warehouse.auth.domain.event.UserLoggedOutEvent;
import com.warehouse.auth.domain.model.RefreshToken;
import com.warehouse.auth.domain.model.OrganizationUser;
import com.warehouse.auth.application.port.secondary.RefreshTokenRepository;
import com.warehouse.auth.application.port.secondary.UserRepository;
import com.warehouse.auth.application.port.secondary.UserEventPublisher;
import com.warehouse.auth.application.port.secondary.SecurityContextServicePort;
import com.warehouse.auth.application.port.primary.result.LoginResponse;
import com.warehouse.auth.domain.vo.Token;
import com.warehouse.auth.domain.vo.UsernamePasswordAuthentication;
import com.warehouse.commonassets.identificator.OperatorId;
import com.warehouse.commonassets.identificator.UserId;
import org.springframework.transaction.annotation.Transactional;

import java.time.Duration;
import java.time.LocalDateTime;

import com.warehouse.auth.domain.exception.AuthenticationErrorException;
import com.warehouse.auth.domain.service.RefreshTokenGenerator;

public class AuthenticationServiceImpl implements AuthenticationService {

    private final RefreshTokenRepository refreshTokenRepository;

    private final RefreshTokenGenerator refreshTokenGenerator;

    private final UserRepository userRepository;

    private final Duration rotationGracePeriod;

    private final UserEventPublisher userEventPublisher;

    private final SecurityContextServicePort securityContextServicePort;

    public AuthenticationServiceImpl(final RefreshTokenRepository refreshTokenRepository,
                                     final RefreshTokenGenerator refreshTokenGenerator,
                                     final UserRepository userRepository,
                                     final Duration rotationGracePeriod,
                                     final UserEventPublisher userEventPublisher,
                                     final SecurityContextServicePort securityContextServicePort) {
        this.userEventPublisher = userEventPublisher;
        this.securityContextServicePort = securityContextServicePort;
        this.refreshTokenRepository = refreshTokenRepository;
        this.refreshTokenGenerator = refreshTokenGenerator;
        this.userRepository = userRepository;
        this.rotationGracePeriod = rotationGracePeriod;
    }

    @Override
    public LoginResponse login(final UsernamePasswordAuthentication usernamePasswordAuthentication) {
        final RefreshToken refreshToken = RefreshToken.builder()
                .username(usernamePasswordAuthentication.username())
                .expired(false)
                .revoked(false)
                .token(refreshTokenGenerator.generateToken(userRepository.findByUsername(usernamePasswordAuthentication.username())))
                .build();
        final Token token = refreshTokenRepository.save(refreshToken);
        return new LoginResponse(token, usernamePasswordAuthentication.username());
    }

    @Override
    @Transactional
    public LoginResponse refresh(final String refreshTokenValue) {
        final LocalDateTime now = LocalDateTime.now();
        final RefreshToken currentRefreshToken = refreshTokenRepository.find(refreshTokenValue)
                .orElseThrow(() -> new AuthenticationErrorException("Unknown refresh token"));
        if (!currentRefreshToken.isActual() || !currentRefreshToken.getExpiryDate().isAfter(now)) {
            throw new AuthenticationErrorException("Expired refresh token");
        }
        final OrganizationUser user = userRepository.findByUsername(currentRefreshToken.getUsername());
        if (user == null || Boolean.TRUE.equals(user.isDeleted())) {
            throw new AuthenticationErrorException("Refresh token owner is missing or deleted");
        }

        refreshTokenRepository.expireAt(refreshTokenValue, now.plus(rotationGracePeriod));
        final RefreshToken rotatedRefreshToken = RefreshToken.builder()
                .username(user.getUsername())
                .expired(false)
                .revoked(false)
                .token(refreshTokenGenerator.generateToken(user))
                .build();
        final Token rotatedToken = refreshTokenRepository.save(rotatedRefreshToken);
        return new LoginResponse(rotatedToken, user.getUsername());
    }

    @Override
    @Transactional
    public void logout(final String refreshTokenValue) {
        final RefreshToken refreshToken = refreshTokenRepository.find(refreshTokenValue).orElse(null);
        if (refreshToken == null) {
            return;
        }

        refreshTokenRepository.delete(refreshTokenValue);
        final OrganizationUser user = this.userRepository.findByUsername(refreshToken.getUsername());
        if (user != null) {
            user.markAsLoggedOut();
            this.userRepository.createOrUpdate(user);
            this.userEventPublisher.publish(new UserLoggedOutEvent(user.snapshot()));
        }
    }

    @Override
    @Transactional
    public void revokeSessions(final String username) {
        this.refreshTokenRepository.deleteAllByUsername(username);
    }

    @Override
    public UserId currentUserId() {
        return this.securityContextServicePort.currentUserId();
    }

    @Override
    public OperatorId currentOperatorId() {
        return this.securityContextServicePort.currentOperatorId();
    }
}
