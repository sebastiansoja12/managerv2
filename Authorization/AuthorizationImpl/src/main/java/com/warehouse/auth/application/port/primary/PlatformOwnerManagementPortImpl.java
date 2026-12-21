package com.warehouse.auth.application.port.primary;

import com.warehouse.auth.application.port.primary.command.CreatePlatformOwnerCommand;
import com.warehouse.auth.domain.model.PlatformOwner;
import com.warehouse.auth.application.port.secondary.PlatformOwnerRefreshTokenRepository;
import com.warehouse.auth.application.port.secondary.PlatformOwnerRepository;
import com.warehouse.commonassets.identificator.PlatformOwnerId;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.apache.commons.lang3.StringUtils;
import com.warehouse.auth.application.port.secondary.PasswordHasher;

import java.util.Comparator;
import java.util.List;
import com.warehouse.auth.domain.model.PlatformOwnerFactory;

public class PlatformOwnerManagementPortImpl implements PlatformOwnerManagementPort {

    private static final Logger log = LoggerFactory.getLogger(PlatformOwnerManagementPortImpl.class);

    private final PlatformOwnerRepository platformOwnerRepository;

    private final PlatformOwnerRefreshTokenRepository platformOwnerRefreshTokenRepository;

    private final PasswordHasher passwordHasher;

    private final PlatformOwnerFactory platformOwnerFactory;

    public PlatformOwnerManagementPortImpl(final PlatformOwnerRepository platformOwnerRepository,
                                           final PlatformOwnerRefreshTokenRepository platformOwnerRefreshTokenRepository,
                                           final PasswordHasher passwordHasher,
                                           final PlatformOwnerFactory platformOwnerFactory) {
        this.platformOwnerRepository = platformOwnerRepository;
        this.platformOwnerRefreshTokenRepository = platformOwnerRefreshTokenRepository;
        this.passwordHasher = passwordHasher;
        this.platformOwnerFactory = platformOwnerFactory;
    }

    @Override
    public List<PlatformOwner> findAll() {
        return platformOwnerRepository.findAll()
                .stream()
                .sorted(Comparator.comparing(PlatformOwner::getUsername))
                .toList();
    }

    @Override
    public PlatformOwnerId create(final CreatePlatformOwnerCommand command) {
        if (StringUtils.isAnyBlank(command.username(), command.password(), command.firstName(), command.lastName(),
                command.email())) {
            throw new IllegalArgumentException("All platform owner fields are required");
        }
        if (platformOwnerRepository.existsByUsernameOrEmail(command.username(), command.email())) {
            throw new IllegalArgumentException("Platform owner with given username or email already exists");
        }
        final PlatformOwnerId platformOwnerId = platformOwnerRepository.nextPlatformOwnerId();
        platformOwnerRepository.save(platformOwnerFactory.create(platformOwnerId, command.username(),
                passwordHasher.hash(command.password()), command.firstName(), command.lastName(), command.email()));
        log.info("Platform owner {} created", platformOwnerId.value());
        return platformOwnerId;
    }

    @Override
    public void block(final PlatformOwnerId platformOwnerId, final PlatformOwnerId actingPlatformOwnerId) {
        if (platformOwnerId.equals(actingPlatformOwnerId)) {
            throw new IllegalStateException("Platform owner cannot block own account");
        }
        final PlatformOwner platformOwner = find(platformOwnerId);
        if (platformOwner.isActive() && platformOwnerRepository.countActive() <= 1) {
            throw new IllegalStateException("At least one active platform owner is required");
        }
        platformOwnerRepository.save(platformOwner.block());
        platformOwnerRefreshTokenRepository.deleteAll(platformOwnerId);
        log.info("Platform owner {} blocked by {}", platformOwnerId.value(), actingPlatformOwnerId.value());
    }

    @Override
    public void unblock(final PlatformOwnerId platformOwnerId) {
        platformOwnerRepository.save(find(platformOwnerId).unblock());
        log.info("Platform owner {} unblocked", platformOwnerId.value());
    }

    @Override
    public void changePassword(final PlatformOwnerId platformOwnerId, final String password) {
        if (StringUtils.isBlank(password)) {
            throw new IllegalArgumentException("Password is required");
        }
        platformOwnerRepository.save(find(platformOwnerId).changePassword(passwordHasher.hash(password)));
        platformOwnerRefreshTokenRepository.deleteAll(platformOwnerId);
        log.info("Password changed for platform owner {}", platformOwnerId.value());
    }

    private PlatformOwner find(final PlatformOwnerId platformOwnerId) {
        return platformOwnerRepository.findById(platformOwnerId)
                .orElseThrow(() -> new IllegalArgumentException("Platform owner " + platformOwnerId.value() + " does not exist"));
    }
}
