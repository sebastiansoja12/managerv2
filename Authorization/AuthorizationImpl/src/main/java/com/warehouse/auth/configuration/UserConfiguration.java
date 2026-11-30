package com.warehouse.auth.configuration;

import com.warehouse.commonassets.scheduling.ScheduledJobLock;
import org.mapstruct.factory.Mappers;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import com.warehouse.auth.CurrentUserApiService;
import com.warehouse.auth.UserApiService;
import com.warehouse.auth.domain.port.primary.*;
import com.warehouse.auth.domain.port.secondary.RefreshTokenRepository;
import com.warehouse.auth.domain.port.secondary.RolePermissionRepository;
import com.warehouse.auth.domain.port.secondary.UserRepository;
import com.warehouse.auth.domain.provider.ApiKeyProvider;
import com.warehouse.auth.domain.provider.JwtProvider;
import com.warehouse.auth.domain.service.*;
import com.warehouse.auth.infrastructure.adapter.primary.CurrentUserApiServiceAdapter;
import com.warehouse.auth.infrastructure.adapter.primary.ActingDepartmentHeader;
import com.warehouse.auth.infrastructure.adapter.primary.UserApiServiceAdapter;
import com.warehouse.auth.infrastructure.adapter.primary.mapper.ResponseMapper;
import com.warehouse.auth.infrastructure.adapter.secondary.*;
import com.warehouse.auth.infrastructure.adapter.secondary.mapper.RefreshTokenMapper;
import com.warehouse.auth.infrastructure.adapter.secondary.entity.UserEntity;
import com.warehouse.commonassets.repository.NoOperatorContextRepository;
import com.warehouse.commonassets.security.CredentialCipher;
import com.warehouse.commonassets.repository.OperatorFilteredRepository;

@Configuration
public class UserConfiguration {

    @Bean
    public UserPort userPort(final UserService userService,
                             final AuthenticationService authenticationService,
                             final ApiKeyEncoder apiKeyEncoder) {
        return new UserPortImpl(userService, authenticationService, apiKeyEncoder);
    }

    @Bean
    public RolePermissionRepository rolePermissionRepository(final RolePermissionReadRepository repository) {
        return new RolePermissionRepositoryImpl(repository);
    }

    @Bean
    public RefreshTokenGenerator refreshTokenGenerator() {
        return new RefreshTokenGeneratorImpl();
    }

    @Bean
    public UserRepository userRepository(final OperatorFilteredRepository<UserEntity> repository,
                                         final NoOperatorContextRepository<UserEntity> noOperatorContextRepository,
                                         final CredentialCipher credentialCipher) {
        return new UserRepositoryImpl(repository, noOperatorContextRepository, credentialCipher);
    }

    @Bean
    public ApiKeyEncoder apiKeyEncoder(final ApiKeyProvider apiKeyProvider) {
        return new ApiEncoderImpl(apiKeyProvider);
    }

    @Bean
    public RefreshTokenRepository refreshTokenRepository(final RefreshTokenReadRepository repository,
                                                         final JwtProvider jwtProvider) {
        final RefreshTokenMapper refreshTokenMapper = Mappers.getMapper(RefreshTokenMapper.class);
        return new RefreshTokenRepositoryImpl(repository, refreshTokenMapper, jwtProvider);
    }

    @Bean
    public RefreshTokenService refreshTokenService(final RefreshTokenRepository refreshTokenRepository) {
        return new RefreshTokenServiceImpl(refreshTokenRepository);
    }

    @Bean
    public RefreshTokenPortObserverPort refreshTokenPortObserverPort(final RefreshTokenService refreshTokenService,
                                                                     final ScheduledJobLock scheduledJobLock) {
        return new RefreshTokenPortObserverPortImpl(refreshTokenService, scheduledJobLock);
    }

    @Bean
    public CurrentUserAuthenticationService currentUserAuthenticationService(final AuthenticationService authenticationService,
                                                                             final UserPort userPort,
                                                                             final JwtService jwtService) {
        return new CurrentUserAuthenticationService(authenticationService, userPort, jwtService);
    }

    @Bean
    public CurrentUserAuthenticationPort currentUserAuthenticationPort(
            final CurrentUserAuthenticationService currentUserAuthenticationService,
            final DepartmentService departmentService) {
        return new CurrentUserAuthenticationPortImpl(currentUserAuthenticationService, departmentService);
    }

    @Bean
    public CurrentUserApiService currentUserService(final CurrentUserAuthenticationPort currentUserAuthenticationPort,
                                                    final ResponseMapper responseMapper) {
        return new CurrentUserApiServiceAdapter(currentUserAuthenticationPort, responseMapper,
                new ActingDepartmentHeader());
    }

    @Bean
    public UserApiService userApiService(final UserService userService,
                                         final ResponseMapper responseMapper,
                                         final AuthenticationPort authenticationPort,
                                         final UserPort userPort) {
        return new UserApiServiceAdapter(userService, responseMapper, authenticationPort, userPort);
    }

    @Bean
    public ResponseMapper userResponseMapper() {
        return new ResponseMapper();
    }

}
