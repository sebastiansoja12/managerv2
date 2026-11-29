package com.warehouse.platformadministration.application.service;

import com.warehouse.platformadministration.application.port.secondary.PlatformActorServicePort;
import com.warehouse.platformadministration.domain.exception.PlatformActorRequiredException;
import com.warehouse.platformadministration.domain.vo.PlatformActor;

public class PlatformOwnerGuard {

    private final PlatformActorServicePort platformActorServicePort;

    public PlatformOwnerGuard(final PlatformActorServicePort platformActorServicePort) {
        this.platformActorServicePort = platformActorServicePort;
    }

    public PlatformActor requirePlatformOwner() {
        return platformActorServicePort.currentActor()
                .filter(currentActor -> !currentActor.impersonation())
                .orElseThrow(PlatformActorRequiredException::new);
    }
}
