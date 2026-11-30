package com.warehouse.platformadministration.infrastructure.adapter.primary;

import com.warehouse.auth.AccessAudience;
import com.warehouse.auth.AccessUserControl;
import com.warehouse.platformadministration.application.port.primary.IntegrationDeadLetterPort;
import com.warehouse.platformadministration.domain.enumeration.IntegrationDeadLetterStatus;
import com.warehouse.platformadministration.domain.exception.IntegrationDeadLetterAlreadyResolvedException;
import com.warehouse.platformadministration.domain.exception.IntegrationDeadLetterNotFoundException;
import com.warehouse.platformadministration.domain.exception.PlatformActorRequiredException;
import com.warehouse.platformadministration.domain.vo.IntegrationDeadLetterId;
import com.warehouse.platformadministration.infrastructure.adapter.primary.api.IntegrationDeadLetterResponse;
import com.warehouse.platformadministration.infrastructure.adapter.primary.mapper.IntegrationDeadLetterResponseMapper;
import org.springframework.dao.OptimisticLockingFailureException;
import org.springframework.http.CacheControl;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/platform/system/dead-letters")
@AccessUserControl(audience = AccessAudience.PLATFORM_OWNER)
public class IntegrationDeadLetterController {

    private final IntegrationDeadLetterPort integrationDeadLetterPort;

    public IntegrationDeadLetterController(final IntegrationDeadLetterPort integrationDeadLetterPort) {
        this.integrationDeadLetterPort = integrationDeadLetterPort;
    }

    @GetMapping
    public ResponseEntity<List<IntegrationDeadLetterResponse>> list(
            @RequestParam(name = "status", defaultValue = "NEW") final IntegrationDeadLetterStatus status) {
        return ResponseEntity.ok()
                .cacheControl(CacheControl.noStore())
                .body(integrationDeadLetterPort.list(status).stream()
                        .map(IntegrationDeadLetterResponseMapper::toResponse)
                        .toList());
    }

    @PostMapping("/{id}/retry")
    public ResponseEntity<IntegrationDeadLetterResponse> retry(@PathVariable("id") final UUID id) {
        return ResponseEntity.ok(IntegrationDeadLetterResponseMapper.toResponse(
                integrationDeadLetterPort.retry(new IntegrationDeadLetterId(id))));
    }

    @PostMapping("/{id}/discard")
    public ResponseEntity<IntegrationDeadLetterResponse> discard(@PathVariable("id") final UUID id) {
        return ResponseEntity.ok(IntegrationDeadLetterResponseMapper.toResponse(
                integrationDeadLetterPort.discard(new IntegrationDeadLetterId(id))));
    }

    @ExceptionHandler(IntegrationDeadLetterNotFoundException.class)
    public ResponseEntity<String> handleNotFound(final IntegrationDeadLetterNotFoundException exception) {
        return ResponseEntity.status(HttpStatus.NOT_FOUND).body(exception.getMessage());
    }

    @ExceptionHandler(IntegrationDeadLetterAlreadyResolvedException.class)
    public ResponseEntity<String> handleAlreadyResolved(final IntegrationDeadLetterAlreadyResolvedException exception) {
        return ResponseEntity.status(HttpStatus.CONFLICT).body(exception.getMessage());
    }

    @ExceptionHandler(OptimisticLockingFailureException.class)
    public ResponseEntity<String> handleConcurrentResolution(final OptimisticLockingFailureException exception) {
        return ResponseEntity.status(HttpStatus.CONFLICT).body("Dead letter was resolved by another request");
    }

    @ExceptionHandler(PlatformActorRequiredException.class)
    public ResponseEntity<String> handlePlatformActorRequired(final PlatformActorRequiredException exception) {
        return ResponseEntity.status(HttpStatus.FORBIDDEN).body(exception.getMessage());
    }

    @ExceptionHandler(IllegalStateException.class)
    public ResponseEntity<String> handleReplayFailure(final IllegalStateException exception) {
        return ResponseEntity.status(HttpStatus.SERVICE_UNAVAILABLE).body(exception.getMessage());
    }
}
