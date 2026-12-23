package com.warehouse.platformadministration.application.port.primary;

import com.warehouse.commonassets.identificator.TenantId;
import com.warehouse.platformadministration.application.port.primary.command.EraseTenantDataCommand;
import com.warehouse.platformadministration.application.port.secondary.TenantCourierServicePort;
import com.warehouse.platformadministration.application.port.secondary.TenantDataErasureRepository;
import com.warehouse.platformadministration.application.port.secondary.TenantDepartmentServicePort;
import com.warehouse.platformadministration.application.port.secondary.TenantDeviceServicePort;
import com.warehouse.platformadministration.application.port.secondary.TenantServicePort;
import com.warehouse.platformadministration.application.port.secondary.TenantSessionServicePort;
import com.warehouse.platformadministration.application.port.secondary.TenantShipmentSettingsServicePort;
import com.warehouse.platformadministration.application.port.secondary.TenantUserServicePort;
import com.warehouse.platformadministration.application.port.secondary.PlatformActorServicePort;
import com.warehouse.platformadministration.application.port.secondary.PlatformAuditRepository;
import com.warehouse.platformadministration.domain.exception.TenantNotFoundException;
import com.warehouse.platformadministration.domain.exception.PlatformActorRequiredException;
import com.warehouse.platformadministration.domain.model.TenantDataErasure;
import com.warehouse.platformadministration.domain.model.TenantDataExport;
import com.warehouse.platformadministration.domain.vo.TenantProfile;
import com.warehouse.platformadministration.domain.vo.TenantScope;
import com.warehouse.platformadministration.domain.vo.TenantShipmentSettings;
import com.warehouse.platformadministration.domain.vo.PlatformActor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.time.Clock;
import java.time.Instant;
import java.util.Map;
import java.util.Optional;

public class TenantDataPortImpl implements TenantDataPort {

    private static final Logger log = LoggerFactory.getLogger(TenantDataPortImpl.class);

    static final int AUDIT_EXPORT_LIMIT = 500;

    private final TenantServicePort tenantServicePort;

    private final TenantUserServicePort tenantUserServicePort;

    private final TenantDepartmentServicePort tenantDepartmentServicePort;

    private final TenantCourierServicePort tenantCourierServicePort;

    private final TenantDeviceServicePort tenantDeviceServicePort;

    private final TenantShipmentSettingsServicePort tenantShipmentSettingsServicePort;

    private final TenantSessionServicePort tenantSessionServicePort;

    private final PlatformAuditRepository platformAuditRepository;

    private final TenantDataErasureRepository tenantDataErasureRepository;

    private final PlatformActorServicePort platformActorServicePort;

    private final Clock clock;

    public TenantDataPortImpl(final TenantServicePort tenantServicePort,
                                final TenantUserServicePort tenantUserServicePort,
                                final TenantDepartmentServicePort tenantDepartmentServicePort,
                                final TenantCourierServicePort tenantCourierServicePort,
                                final TenantDeviceServicePort tenantDeviceServicePort,
                                final TenantShipmentSettingsServicePort tenantShipmentSettingsServicePort,
                                final TenantSessionServicePort tenantSessionServicePort,
                                final PlatformAuditRepository platformAuditRepository,
                                final TenantDataErasureRepository tenantDataErasureRepository,
                                final PlatformActorServicePort platformActorServicePort,
                                final Clock clock) {
        this.tenantServicePort = tenantServicePort;
        this.tenantUserServicePort = tenantUserServicePort;
        this.tenantDepartmentServicePort = tenantDepartmentServicePort;
        this.tenantCourierServicePort = tenantCourierServicePort;
        this.tenantDeviceServicePort = tenantDeviceServicePort;
        this.tenantShipmentSettingsServicePort = tenantShipmentSettingsServicePort;
        this.tenantSessionServicePort = tenantSessionServicePort;
        this.platformAuditRepository = platformAuditRepository;
        this.tenantDataErasureRepository = tenantDataErasureRepository;
        this.platformActorServicePort = platformActorServicePort;
        this.clock = clock;
    }

    @Override
    public TenantDataExport export(final TenantId tenantId) {
        final TenantScope scope = scope(tenantId);
        final TenantProfile profile = profile(tenantId);
        final PlatformActor actor = requirePanelActor();
        log.info("Platform owner {} exported data of tenant {}", actor.username(), tenantId.value());
        return new TenantDataExport(
                Instant.now(clock),
                actor.username(),
                profile,
                tenantUserServicePort.findAll(scope),
                tenantDepartmentServicePort.findAll(scope),
                tenantCourierServicePort.findAll(scope),
                tenantDeviceServicePort.findAll(scope),
                tenantUserServicePort.findApiKeys(scope),
                tenantShipmentSettingsServicePort.find(scope).orElseGet(() -> new TenantShipmentSettings(Map.of())),
                platformAuditRepository.findLatest(tenantId, AUDIT_EXPORT_LIMIT));
    }

    @Override
    public TenantDataErasure erase(final TenantId tenantId, final EraseTenantDataCommand command) {
        final TenantScope scope = scope(tenantId);
        final PlatformActor actor = requirePanelActor();
        TenantDataErasure.verify(profile(tenantId), command.confirmation());
        log.warn("Platform owner {} started data erasure of tenant {}", actor.username(), tenantId.value());
        tenantSessionServicePort.revokeSessions(tenantId);
        final int users = tenantUserServicePort.anonymizeAll(scope);
        final int couriers = tenantCourierServicePort.anonymizeAll(scope);
        final int devices = tenantDeviceServicePort.retireAll(scope);
        final TenantDataErasure erasure = tenantDataErasureRepository.save(TenantDataErasure.completed(
                tenantId, actor.username(), Instant.now(clock), users, couriers, devices));
        log.warn("Data of tenant {} erased: {} users, {} couriers, {} devices", tenantId.value(), users,
                couriers, devices);
        return erasure;
    }

    @Override
    public Optional<TenantDataErasure> findLastErasure(final TenantId tenantId) {
        scope(tenantId);
        return tenantDataErasureRepository.findLatest(tenantId);
    }

    private PlatformActor requirePanelActor() {
        return platformActorServicePort.currentActor()
                .filter(actor -> !actor.impersonation())
                .orElseThrow(PlatformActorRequiredException::new);
    }

    private TenantProfile profile(final TenantId tenantId) {
        return tenantServicePort.findProfile(tenantId)
                .orElseThrow(() -> new TenantNotFoundException(tenantId));
    }

    private TenantScope scope(final TenantId tenantId) {
        return tenantServicePort.findScope(tenantId)
                .orElseThrow(() -> new TenantNotFoundException(tenantId));
    }
}
