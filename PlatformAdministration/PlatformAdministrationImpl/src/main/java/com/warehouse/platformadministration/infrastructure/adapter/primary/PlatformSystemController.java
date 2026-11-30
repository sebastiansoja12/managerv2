package com.warehouse.platformadministration.infrastructure.adapter.primary;

import com.warehouse.auth.AccessAudience;
import com.warehouse.auth.AccessUserControl;
import com.warehouse.platformadministration.application.port.primary.MaintenanceModePort;
import com.warehouse.platformadministration.application.port.primary.SystemStatusPort;
import com.warehouse.eventoutbox.system.SystemVariableKey;
import com.warehouse.platformadministration.application.port.primary.SystemVariablePort;
import com.warehouse.platformadministration.application.port.primary.command.ChangeMaintenanceModeCommand;
import com.warehouse.platformadministration.application.port.primary.command.ChangeSystemVariableCommand;
import com.warehouse.platformadministration.domain.exception.SystemVariableNotFoundException;
import com.warehouse.platformadministration.infrastructure.adapter.primary.api.ChangeSystemVariableRequest;
import com.warehouse.platformadministration.infrastructure.adapter.primary.api.SystemVariableResponse;
import com.warehouse.platformadministration.domain.exception.PlatformActorRequiredException;
import com.warehouse.platformadministration.infrastructure.adapter.primary.api.ChangeMaintenanceModeRequest;
import com.warehouse.platformadministration.infrastructure.adapter.primary.api.MaintenanceModeResponse;
import com.warehouse.platformadministration.infrastructure.adapter.primary.api.SystemStatusResponse;
import com.warehouse.platformadministration.infrastructure.adapter.primary.mapper.PlatformSystemResponseMapper;
import jakarta.validation.Valid;
import org.springframework.http.CacheControl;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/platform/system")
@AccessUserControl(audience = AccessAudience.PLATFORM_OWNER)
public class PlatformSystemController {

    private final SystemStatusPort systemStatusPort;

    private final MaintenanceModePort maintenanceModePort;

    private final SystemVariablePort systemVariablePort;

    public PlatformSystemController(final SystemStatusPort systemStatusPort,
                                    final MaintenanceModePort maintenanceModePort,
                                    final SystemVariablePort systemVariablePort) {
        this.systemStatusPort = systemStatusPort;
        this.maintenanceModePort = maintenanceModePort;
        this.systemVariablePort = systemVariablePort;
    }

    @GetMapping("/status")
    public ResponseEntity<SystemStatusResponse> status() {
        return ResponseEntity.ok()
                .cacheControl(CacheControl.noStore())
                .body(PlatformSystemResponseMapper.toResponse(systemStatusPort.current()));
    }

    @GetMapping("/maintenance")
    public ResponseEntity<MaintenanceModeResponse> maintenance() {
        return ResponseEntity.ok()
                .cacheControl(CacheControl.noStore())
                .body(PlatformSystemResponseMapper.toResponse(maintenanceModePort.current()));
    }

    @PutMapping("/maintenance")
    public ResponseEntity<MaintenanceModeResponse> changeMaintenance(
            @Valid @RequestBody final ChangeMaintenanceModeRequest request) {
        return ResponseEntity.ok(PlatformSystemResponseMapper.toResponse(maintenanceModePort.change(
                new ChangeMaintenanceModeCommand(request.enabled(), request.message()))));
    }

    @GetMapping("/variables")
    public ResponseEntity<List<SystemVariableResponse>> variables() {
        return ResponseEntity.ok()
                .cacheControl(CacheControl.noStore())
                .body(systemVariablePort.list().stream().map(PlatformSystemResponseMapper::toResponse).toList());
    }

    @PutMapping("/variables/{key}")
    public ResponseEntity<SystemVariableResponse> changeVariable(
            @PathVariable("key") final String key,
            @Valid @RequestBody final ChangeSystemVariableRequest request) {
        return ResponseEntity.ok(PlatformSystemResponseMapper.toResponse(systemVariablePort.change(
                new ChangeSystemVariableCommand(new SystemVariableKey(key), request.value()))));
    }

    @ExceptionHandler(SystemVariableNotFoundException.class)
    public ResponseEntity<String> handleSystemVariableNotFound(final SystemVariableNotFoundException exception) {
        return ResponseEntity.status(HttpStatus.NOT_FOUND).body(exception.getMessage());
    }

    @ExceptionHandler(PlatformActorRequiredException.class)
    public ResponseEntity<String> handlePlatformActorRequired(final PlatformActorRequiredException exception) {
        return ResponseEntity.status(HttpStatus.FORBIDDEN).body(exception.getMessage());
    }

    @ExceptionHandler(IllegalArgumentException.class)
    public ResponseEntity<String> handleIllegalArgument(final IllegalArgumentException exception) {
        return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(exception.getMessage());
    }
}
