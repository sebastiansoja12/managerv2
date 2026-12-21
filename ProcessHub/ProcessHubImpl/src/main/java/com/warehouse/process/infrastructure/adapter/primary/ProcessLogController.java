package com.warehouse.process.infrastructure.adapter.primary;

import com.warehouse.auth.AccessUserControl;
import com.warehouse.commonassets.enumeration.AccountLevel;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;
import java.util.function.Function;

import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import com.warehouse.auth.CurrentOperatorService;
import com.warehouse.commonassets.enumeration.ProcessStatus;
import com.warehouse.commonassets.identificator.OperatorId;
import com.warehouse.commonassets.identificator.ProcessId;
import com.warehouse.commonassets.identificator.UserId;
import com.warehouse.process.application.port.primary.ProcessPort;
import com.warehouse.process.application.port.primary.ProcessQueryPort;
import com.warehouse.process.application.port.primary.command.FinishProcessCommand;
import com.warehouse.process.application.port.primary.command.RegisterShipmentUpdateCommand;
import com.warehouse.process.domain.vo.ShipmentUpdated;
import com.warehouse.process.infrastructure.adapter.primary.mapper.ProcessLogPageMapper;
import com.warehouse.process.infrastructure.adapter.primary.mapper.ProcessLogResponseMapper;
import com.warehouse.process.infrastructure.adapter.primary.mapper.RequestMapper;
import com.warehouse.process.infrastructure.dto.InitializeProcessRequestDto;
import com.warehouse.process.infrastructure.dto.ShipmentUpdateDto;

import io.swagger.v3.oas.annotations.Operation;

@AccessUserControl
@RestController
@RequestMapping("/process-logs")
public class ProcessLogController {

    private final ProcessPort processPort;

    private final ProcessQueryPort processQueryPort;

    private final CurrentOperatorService currentOperatorService;

    private final TraceIdProvider traceIdProvider;

    public ProcessLogController(final ProcessPort processPort,
                                final ProcessQueryPort processQueryPort,
                                final CurrentOperatorService currentOperatorService,
                                final TraceIdProvider traceIdProvider) {
        this.processPort = processPort;
        this.processQueryPort = processQueryPort;
        this.currentOperatorService = currentOperatorService;
        this.traceIdProvider = traceIdProvider;
    }

    private Function<UserId, String> usernames() {
        final Map<UserId, String> cache = new HashMap<>();
        return userId -> cache.computeIfAbsent(userId, processQueryPort::findUsername);
    }

    @GetMapping
    @Operation(summary = "Find process logs for current department")
    public ResponseEntity<?> findAllForCurrentDepartment(
            @PageableDefault(size = 20, sort = "createdAt", direction = Sort.Direction.DESC) final Pageable pageable) {
        return ResponseEntity.ok(ProcessLogPageMapper.map(
                processQueryPort.findAll(ProcessLogPageMapper.map(pageable)), usernames()));
    }

    @GetMapping("/{processId}")
    @Operation(summary = "Find process log by process id for current department")
    public ResponseEntity<?> findByIdForCurrentDepartment(@PathVariable final String processId) {
        final ProcessId id = new ProcessId(UUID.fromString(processId));
        return ResponseEntity.ok(ProcessLogResponseMapper.map(processQueryPort.findById(id), usernames()));
    }

    @PostMapping
    @AccessUserControl(minimumLevel = AccountLevel.SUPERADMIN)
    @Operation(summary = "[TEST] Create process log", description = "⚠️ Test Endpoint")
    public ResponseEntity<?> create(@RequestBody final InitializeProcessRequestDto request) {
        final OperatorId operatorId = currentOperatorService.getCurrentOperatorId();
        return ResponseEntity.ok().body(processPort.initialize(RequestMapper.map(request, operatorId)));
    }

    @DeleteMapping("/{processStatus}/{processId}")
    @AccessUserControl(minimumLevel = AccountLevel.SUPERADMIN)
    @Operation(summary = "[TEST] Finish process", description = "⚠️ Test Endpoint")
    public ResponseEntity<?> del(@PathVariable final ProcessStatus processStatus, @PathVariable final String processId) {
        final ProcessId id = new ProcessId(UUID.fromString(processId));
        this.processPort.finish(new FinishProcessCommand(id, processStatus, null));
        return ResponseEntity.ok().build();
    }

    @PutMapping("/{processId}")
    @AccessUserControl(minimumLevel = AccountLevel.SUPERADMIN)
    @Operation(summary = "[TEST] Update shipment", description = "⚠️ Test Endpoint")
    public ResponseEntity<?> updateShipment(@PathVariable String processId, @RequestBody ShipmentUpdateDto shipmentUpdate) {
        final ProcessId prId = new ProcessId(UUID.fromString(processId));
        final ShipmentUpdated shipmentUpdated = RequestMapper.map(shipmentUpdate, traceIdProvider.currentTraceId());
        this.processPort.registerShipmentUpdate(new RegisterShipmentUpdateCommand(prId, shipmentUpdated));
        return ResponseEntity.ok().build();
    }
}
