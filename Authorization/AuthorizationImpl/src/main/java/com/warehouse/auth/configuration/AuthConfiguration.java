package com.warehouse.auth.configuration;

import org.springframework.context.ApplicationEventPublisher;
import com.warehouse.auth.application.port.secondary.UserEventPublisher;
import com.warehouse.auth.infrastructure.adapter.secondary.SpringUserEventPublisher;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.AuthenticationProvider;
import org.springframework.security.authentication.dao.DaoAuthenticationProvider;
import org.springframework.security.config.annotation.authentication.configuration.AuthenticationConfiguration;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;

import com.warehouse.auth.application.port.secondary.PasswordHasher;
import com.warehouse.auth.application.port.secondary.SecurityContextServicePort;
import com.warehouse.auth.infrastructure.adapter.secondary.PasswordHasherAdapter;
import com.warehouse.auth.infrastructure.adapter.secondary.SecurityContextServiceAdapter;

import com.warehouse.auth.CurrentOperatorService;
import com.warehouse.commonassets.context.OperatorContext;
import com.warehouse.auth.OperatorUserEventPublisher;
import com.warehouse.auth.SupplierUserEventPublisher;
import com.warehouse.auth.application.port.primary.AuthenticationPort;
import com.warehouse.auth.application.port.primary.AuthenticationPortImpl;
import com.warehouse.auth.application.port.primary.CurrentOperatorPort;
import com.warehouse.auth.application.port.primary.CurrentOperatorPortImpl;
import com.warehouse.auth.application.port.primary.PlatformOwnerAuthenticationPort;
import com.warehouse.auth.application.port.primary.PlatformOwnerAuthenticationPortImpl;
import com.warehouse.auth.application.port.primary.PlatformOwnerManagementPort;
import com.warehouse.auth.application.port.primary.PlatformOwnerManagementPortImpl;
import com.warehouse.auth.PlatformActorService;
import com.warehouse.auth.PlatformOwnerApiService;
import com.warehouse.auth.ServiceTokenApiService;
import com.warehouse.auth.infrastructure.adapter.primary.PlatformActorServiceAdapter;
import com.warehouse.auth.infrastructure.adapter.primary.PlatformOwnerApiServiceAdapter;
import com.warehouse.auth.infrastructure.adapter.primary.ServiceTokenApiServiceAdapter;
import com.warehouse.auth.application.port.secondary.DepartmentServicePort;
import com.warehouse.auth.application.port.secondary.MailServicePort;
import com.warehouse.auth.application.port.secondary.PlatformOwnerRefreshTokenRepository;
import com.warehouse.auth.application.port.secondary.PlatformOwnerRepository;
import com.warehouse.auth.application.port.secondary.RefreshTokenRepository;
import com.warehouse.auth.application.port.secondary.UserRepository;
import com.warehouse.auth.application.service.ApiKeyEncoder;
import com.warehouse.auth.application.service.AuthenticationService;
import com.warehouse.auth.application.service.AuthenticationServiceImpl;
import com.warehouse.auth.application.service.DepartmentService;
import com.warehouse.auth.application.service.JwtService;
import com.warehouse.auth.application.service.JwtServiceImpl;
import com.warehouse.auth.application.service.OperatorAccessPolicy;
import com.warehouse.auth.domain.service.RefreshTokenGenerator;
import com.warehouse.auth.application.service.RolePermissionService;
import com.warehouse.auth.infrastructure.adapter.primary.CurrentOperatorServiceAdapter;
import com.warehouse.auth.infrastructure.adapter.primary.mapper.AuthenticationResponseMapper;
import com.warehouse.auth.infrastructure.adapter.primary.mapper.AuthenticationResponseMapperImpl;
import com.warehouse.auth.infrastructure.adapter.secondary.DepartmentServiceAdapter;
import com.warehouse.auth.infrastructure.adapter.secondary.MailServiceAdapter;
import com.warehouse.auth.infrastructure.adapter.secondary.OperatorUserEventPublisherAdapter;
import com.warehouse.auth.infrastructure.adapter.secondary.PlatformOwnerReadRepository;
import com.warehouse.auth.infrastructure.adapter.secondary.PlatformOwnerRefreshTokenReadRepository;
import com.warehouse.auth.infrastructure.adapter.secondary.PlatformOwnerRefreshTokenRepositoryImpl;
import com.warehouse.auth.infrastructure.adapter.secondary.PlatformOwnerRepositoryImpl;
import com.warehouse.auth.infrastructure.adapter.secondary.SpringUserEventPublisher;
import com.warehouse.auth.infrastructure.adapter.secondary.SupplierUserEventPublisherAdapter;
import com.warehouse.auth.infrastructure.adapter.secondary.UserReadRepository;
import com.warehouse.organisationstructure.department.api.DepartmentApiService;
import com.warehouse.auth.domain.model.PlatformOwnerFactory;
import java.time.Clock;
import com.warehouse.auth.application.service.UserRegistrationService;

@Configuration
public class AuthConfiguration  {

    private final UserReadRepository repository;

    public AuthConfiguration(final UserReadRepository repository) {
        this.repository = repository;
    }
    

    @Bean
    public UserRegistrationService userRegistrationService(final UserRepository userRepository,
                                                           final DepartmentServicePort departmentServicePort,
                                                           final UserEventPublisher userEventPublisher) {
        return new UserRegistrationService(userRepository, departmentServicePort, userEventPublisher);
    }

    @Bean
    public AuthenticationPort authenticationPort(final AuthenticationService authenticationService,
                                                 final UserRepository userRepository,
                                                 final UserRegistrationService userRegistrationService,
                                                 final JwtService jwtService,
                                                 final PasswordHasher passwordHasher,
                                                 final DepartmentService departmentService,
                                                 final MailServicePort mailServicePort,
                                                 final ApiKeyEncoder apiKeyEncoder,
                                                 final OperatorAccessPolicy operatorAccessPolicy,
                                                 final RolePermissionService rolePermissionService,
                                                 final UserEventPublisher userEventPublisher,
                                                 final SecurityContextServicePort securityContextServicePort) {
		return new AuthenticationPortImpl(authenticationService, userRepository, userRegistrationService, jwtService,
				passwordHasher, departmentService, mailServicePort, apiKeyEncoder, operatorAccessPolicy,
                rolePermissionService, userEventPublisher, securityContextServicePort);
    }

    @Bean
    public UserEventPublisher userEventPublisher(final ApplicationEventPublisher applicationEventPublisher) {
        return new SpringUserEventPublisher(applicationEventPublisher);
    }

    @Bean
    public PlatformOwnerRepository platformOwnerRepository(final PlatformOwnerReadRepository platformOwnerReadRepository) {
        return new PlatformOwnerRepositoryImpl(platformOwnerReadRepository);
    }

    @Bean
    public PlatformOwnerRefreshTokenRepository platformOwnerRefreshTokenRepository(
            final PlatformOwnerRefreshTokenReadRepository platformOwnerRefreshTokenReadRepository,
            final JwtProvider jwtProvider) {
        return new PlatformOwnerRefreshTokenRepositoryImpl(platformOwnerRefreshTokenReadRepository, jwtProvider);
    }

    @Bean
    public PlatformOwnerAuthenticationPort platformOwnerAuthenticationPort(
            final PlatformOwnerRepository platformOwnerRepository,
            final PlatformOwnerRefreshTokenRepository platformOwnerRefreshTokenRepository,
            final UserRepository userRepository,
            final JwtService jwtService,
            final PasswordHasher passwordHasher,
            final com.warehouse.auth.application.port.primary.ImpersonationConsentPort impersonationConsentPort) {
        return new PlatformOwnerAuthenticationPortImpl(platformOwnerRepository, platformOwnerRefreshTokenRepository,
                userRepository, jwtService, passwordHasher, impersonationConsentPort);
    }

    @Bean
    public PlatformOwnerManagementPort platformOwnerManagementPort(
            final PlatformOwnerRepository platformOwnerRepository,
            final PlatformOwnerRefreshTokenRepository platformOwnerRefreshTokenRepository,
            final PasswordHasher passwordHasher) {
        return new PlatformOwnerManagementPortImpl(platformOwnerRepository, platformOwnerRefreshTokenRepository,
                passwordHasher, new PlatformOwnerFactory(Clock.systemUTC()));
    }

    @Bean
    public PlatformOwnerApiService platformOwnerApiService(final PlatformOwnerManagementPort platformOwnerManagementPort) {
        return new PlatformOwnerApiServiceAdapter(platformOwnerManagementPort);
    }

    @Bean
    public ServiceTokenApiService serviceTokenApiService(final JwtService jwtService) {
        return new ServiceTokenApiServiceAdapter(jwtService);
    }

    @Bean
    public PlatformActorService platformActorService() {
        return new PlatformActorServiceAdapter();
    }

    @Bean
    public AuthenticationService authenticationService(final RefreshTokenRepository refreshTokenRepository,
                                                       final RefreshTokenGenerator refreshTokenGenerator,
                                                       final UserRepository userRepository,
                                                       final RefreshTokenProvider refreshTokenProvider,
                                                       final UserEventPublisher userEventPublisher,
                                                       final SecurityContextServicePort securityContextServicePort) {
        return new AuthenticationServiceImpl(refreshTokenRepository, refreshTokenGenerator, userRepository,
                refreshTokenProvider.getRotationGracePeriod(), userEventPublisher, securityContextServicePort);
    }

    @Bean
    public SecurityContextServicePort securityContextServicePort() {
        return new SecurityContextServiceAdapter();
    }

    @Bean
    public PasswordHasher passwordHasher(final PasswordEncoder passwordEncoder) {
        return new PasswordHasherAdapter(passwordEncoder);
    }

    @Bean
    public JwtService jwtService(final JwtProvider jwtProvider) {
        return new JwtServiceImpl(jwtProvider);
    }
    
    @Bean
    public AuthenticationProvider authenticationProvider() {
        final DaoAuthenticationProvider authProvider = new DaoAuthenticationProvider(userDetailsService());
        authProvider.setPasswordEncoder(passwordEncoder());
        return authProvider;
    }

    @Bean
    public UserDetailsService userDetailsService() {
        return username -> repository.findByUsername(username)
                .orElseThrow(() -> new UsernameNotFoundException("User not found"));
    }

    @Bean
    public AuthenticationManager authenticationManager(AuthenticationConfiguration config) throws Exception {
        return config.getAuthenticationManager();
    }

    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    @Bean("auth.mailServicePort")
    public MailServicePort mailServicePort(final ApplicationEventPublisher eventPublisher) {
        return new MailServiceAdapter(eventPublisher);
    }

    @Bean
    public OperatorUserEventPublisher operatorUserEventPublisher(final ApplicationEventPublisher eventPublisher) {
        return new OperatorUserEventPublisherAdapter(eventPublisher);
    }

    @Bean
    public SupplierUserEventPublisher supplierUserEventPublisher(final ApplicationEventPublisher eventPublisher) {
        return new SupplierUserEventPublisherAdapter(eventPublisher);
    }

    @Bean
    public CurrentOperatorService currentOperatorService(final CurrentOperatorPort currentOperatorPort) {
        return new CurrentOperatorServiceAdapter(currentOperatorPort);
    }

    @Bean
    public CurrentOperatorPort currentOperatorPort(final AuthenticationService authenticationService) {
        return new CurrentOperatorPortImpl(authenticationService);
    }

    @Bean(name = "authentication.responseMapper")
    public AuthenticationResponseMapper responseMapper() {
        return new AuthenticationResponseMapperImpl();
    }

    @Bean(name = "authentication.departmentServicePort")
    public DepartmentServicePort departmentServicePort(final DepartmentApiService departmentApiService,
                                                       final OperatorContext operatorContext) {
        return new DepartmentServiceAdapter(departmentApiService, operatorContext);
    }

}
