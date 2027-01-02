package com.warehouse.terminal.configuration;

import java.time.Clock;
import java.time.Duration;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import com.warehouse.auth.UserApiService;
import com.warehouse.commonassets.context.TenantContext;
import com.warehouse.commonassets.repository.TenantFilteredRepository;
import com.warehouse.eventoutbox.application.port.secondary.DomainEventPublisher;
import com.warehouse.organisationstructure.department.api.DepartmentApiService;
import com.warehouse.terminal.DeviceApiService;
import com.warehouse.terminal.application.port.primary.DeviceAccessPort;
import com.warehouse.terminal.application.port.primary.DeviceAccessPortImpl;
import com.warehouse.terminal.application.port.primary.DevicePairPort;
import com.warehouse.terminal.application.port.primary.DevicePairPortImpl;
import com.warehouse.terminal.application.port.primary.DevicePort;
import com.warehouse.terminal.application.port.primary.DevicePortImpl;
import com.warehouse.terminal.application.port.primary.DeviceValidationPort;
import com.warehouse.terminal.application.port.primary.DeviceValidationPortImpl;
import com.warehouse.terminal.application.port.secondary.*;
import com.warehouse.terminal.application.service.*;
import com.warehouse.terminal.domain.model.DeviceActivationCodeFactory;
import com.warehouse.terminal.domain.model.DevicePairFactory;
import com.warehouse.terminal.domain.model.device.DeviceFactory;
import com.warehouse.terminal.domain.service.DevicePairKeyService;
import com.warehouse.terminal.infrastructure.adapter.primary.DeviceServiceAdapter;
import com.warehouse.terminal.infrastructure.adapter.secondary.*;
import com.warehouse.terminal.infrastructure.adapter.secondary.entity.MobileEntity;
import com.warehouse.terminal.infrastructure.adapter.secondary.entity.ScannerEntity;
import com.warehouse.terminal.infrastructure.adapter.secondary.entity.TerminalEntity;
import com.warehouse.terminal.infrastructure.adapter.secondary.mapper.EntityToModelMapper;


@Configuration
public class TerminalConfiguration {

    @Bean
    public DeviceFactory deviceFactory() {
        return new DeviceFactory();
    }

    @Bean
    public DevicePairFactory devicePairFactory() {
        return new DevicePairFactory();
    }

    @Bean
    public DeviceActivationCodeFactory deviceActivationCodeFactory() {
        return new DeviceActivationCodeFactory();
    }

    @Bean
    public DevicePairPort terminalPairPort(final DeviceGenericService deviceGenericService,
                                           final UserService userService,
                                           final DevicePairService devicePairService,
                                           final DeviceVersionService deviceVersionService,
                                           final DevicePairValidationService devicePairValidationService,
                                           final DeviceActivationService deviceActivationService,
                                           final TenantContext tenantContext,
                                           final DeviceFactory deviceFactory) {
        return new DevicePairPortImpl(deviceGenericService, userService, devicePairService, deviceVersionService,
                devicePairValidationService, deviceActivationService, tenantContext, deviceFactory);
    }

    @Bean
    public DeviceActivationService deviceActivationService(
            final DeviceActivationCodeRepository deviceActivationCodeRepository,
            final DeviceActivationCodeFactory deviceActivationCodeFactory,
            @Value("${device.activation.code-validity:PT15M}") final Duration activationCodeValidity) {
        return new DeviceActivationServiceImpl(deviceActivationCodeRepository, deviceActivationCodeFactory,
                activationCodeValidity);
    }

    @Bean
    public DeviceActivationCodeRepository deviceActivationCodeRepository(
            final DeviceActivationCodeReadRepository deviceActivationCodeReadRepository) {
        return new DeviceActivationCodeRepositoryImpl(deviceActivationCodeReadRepository);
    }

    @Bean
    public DevicePairKeyService devicePairKeyService(@Value("${device.pair.key}") final String pairKeySecret) {
        return new DevicePairKeyService(pairKeySecret);
    }

    @Bean
    public DeviceValidationPort deviceValidationPort(final DeviceVersionRepository deviceVersionRepository,
                                                     final DeviceGenericRepository deviceRepository,
                                                     final DepartmentServicePort departmentServicePort,
                                                     final UserServicePort userServicePort) {
        return new DeviceValidationPortImpl(deviceVersionRepository, deviceRepository, departmentServicePort,
                userServicePort);
    }

    @Bean
    public DepartmentRepository departmentRepository(final DepartmentServicePort departmentServicePort) {
        return new DepartmentRepositoryImpl(departmentServicePort);
    }

    @Bean
    public DeviceVersionRepository deviceVersionRepository(final TenantFilteredRepository<TerminalEntity> terminalRepository,
                                                           final TenantFilteredRepository<MobileEntity> mobileRepository,
                                                           final TenantFilteredRepository<ScannerEntity> scannerRepository,
                                                           final DeviceVersionReadRepository deviceVersionReadRepository,
                                                           final EntityToModelMapper entityToModelMapper) {
        return new DeviceVersionRepositoryImpl(terminalRepository, mobileRepository, scannerRepository,
                deviceVersionReadRepository, entityToModelMapper);
    }

    @Bean
    public DeviceVersionService deviceVersionService(final DeviceVersionRepository deviceVersionRepository) {
        return new DeviceVersionServiceImpl(deviceVersionRepository);
    }

    @Bean
    public DeviceGenericService terminalService(final DeviceGenericRepository deviceGenericRepository,
                                                final DeviceSettingsRepository deviceSettingsRepository,
                                                final DomainEventPublisher domainEventPublisher) {
        return new DeviceGenericServiceImpl(deviceGenericRepository, deviceSettingsRepository, domainEventPublisher);
    }

    @Bean("device.userService")
    public UserService userService(final UserRepository userRepository) {
        return new UserServiceImpl(userRepository);
    }

    @Bean("device.userRepository")
    public UserRepository userRepository(final UserServicePort userServicePort) {
        return new UserRepositoryImpl(userServicePort);
    }

    @Bean
    public DevicePairService devicePairService(
            final DevicePairRepository devicePairRepository,
            final DevicePairKeyService devicePairKeyService,
            final DevicePairFactory devicePairFactory,
            @Value("${device.activation.pair-key-validity:P180D}") final Duration activatedPairKeyValidity,
            @Value("${device.operator-session.validity:PT12H}") final Duration operatorSessionValidity) {
        return new DevicePairServiceImpl(devicePairRepository, devicePairKeyService, devicePairFactory,
                activatedPairKeyValidity, operatorSessionValidity);
    }

    @Bean
    public DevicePairValidationService devicePairValidationService(final UserService userService) {
        return new DevicePairValidationServiceImpl(userService);
    }

    @Bean
    public DevicePairRepository devicePairRepository(final DevicePairReadRepository devicePairReadRepository,
                                                     final EntityToModelMapper entityToModelMapper) {
        return new DevicePairRepositoryImpl(devicePairReadRepository, entityToModelMapper);
    }

    @Bean
    public DevicePort terminalPort(final DeviceGenericService deviceGenericService,
                                   final UserService userService,
                                   final DepartmentServicePort departmentServicePort,
                                   final UserServicePort userServicePort,
                                   final DeviceFactory deviceFactory) {
        return new DevicePortImpl(deviceGenericService, userService, departmentServicePort, userServicePort,
                deviceFactory);
    }

    @Bean
    public UserServicePort userServicePort(final UserApiService userApiService) {
        return new UserServiceAdapter(userApiService);
    }

    @Bean
    public DeviceAccessPort deviceAccessPort(final DevicePairService devicePairService,
                                             final DeviceGenericService deviceGenericService,
                                             final UserService userService,
                                             final DepartmentRepository departmentRepository,
                                             final TenantContext tenantContext) {
        return new DeviceAccessPortImpl(devicePairService, deviceGenericService,
                new DeviceOwnerLookup(userService, departmentRepository, tenantContext), Clock.systemUTC());
    }

    @Bean
    public DeviceApiService deviceApiService(final DeviceAccessPort deviceAccessPort) {
        return new DeviceServiceAdapter(deviceAccessPort, Clock.systemUTC());
    }

    @Bean
    public DepartmentServicePort departmentServicePort(final DepartmentApiService departmentApiService) {
        return new DepartmentServiceAdapter(departmentApiService);
    }

    @Bean
    public DeviceSettingsRepository deviceSettingsRepository(final DeviceSettingsReadRepository deviceSettingsReadRepository,
                                                             final EntityToModelMapper entityToModelMapper) {
        return new DeviceSettingsRepositoryImpl(deviceSettingsReadRepository, entityToModelMapper);
    }
}
