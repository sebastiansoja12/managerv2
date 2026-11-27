package com.warehouse.terminal.infrastructure.adapter.primary;

import static org.mapstruct.factory.Mappers.getMapper;

import java.util.List;
import java.util.Locale;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import com.warehouse.auth.AccessUserControl;
import com.warehouse.auth.CurrentUserApiService;
import com.warehouse.auth.infrastructure.dto.UserDto;
import com.warehouse.commonassets.enumeration.DeviceType;
import com.warehouse.commonassets.enumeration.UserPermission;
import com.warehouse.commonassets.identificator.DepartmentCode;
import com.warehouse.commonassets.identificator.DeviceId;
import com.warehouse.commonassets.identificator.OperatorId;
import com.warehouse.commonassets.identificator.UserId;
import com.warehouse.terminal.domain.enumeration.DeviceStatus;
import com.warehouse.terminal.domain.model.Device;
import com.warehouse.terminal.domain.model.command.*;
import com.warehouse.terminal.domain.port.primary.DevicePairPort;
import com.warehouse.terminal.domain.port.primary.DevicePort;
import com.warehouse.terminal.domain.vo.DevicePairKey;
import com.warehouse.terminal.domain.vo.DeviceUserRequest;
import com.warehouse.terminal.domain.vo.DeviceVersionRequest;
import com.warehouse.terminal.dto.DeviceDto;
import com.warehouse.terminal.infrastructure.adapter.primary.mapper.TerminalRequestMapper;
import com.warehouse.terminal.infrastructure.adapter.primary.mapper.TerminalResponseMapper;
import com.warehouse.terminal.infrastructure.adapter.primary.validation.DeviceRequestValidationService;
import com.warehouse.terminal.request.*;

@RestController
@RequestMapping("/devices")
public class DeviceController {

    private static final String HEADER_DEVICE_PAIR_KEY = "X-DEVICE-PAIR-KEY";

    private final DevicePort devicePort;

    private final DevicePairPort devicePairPort;

    private final CurrentUserApiService currentUserApiService;

    private final DeviceRequestValidationService requestValidationService;

    private final TerminalRequestMapper requestMapper = getMapper(TerminalRequestMapper.class);

    private final TerminalResponseMapper responseMapper = getMapper(TerminalResponseMapper.class);

    public DeviceController(final DevicePort devicePort,
                            final DevicePairPort devicePairPort,
                            final CurrentUserApiService currentUserApiService,
                            final DeviceRequestValidationService requestValidationService) {
        this.devicePort = devicePort;
        this.devicePairPort = devicePairPort;
        this.currentUserApiService = currentUserApiService;
        this.requestValidationService = requestValidationService;
    }

    @AccessUserControl(permissions = {UserPermission.ROLE_ADMIN_CREATE, UserPermission.ROLE_MANAGER_CREATE})
    @PostMapping
    public ResponseEntity<?> addDevice(@RequestBody final DeviceCreateRequestDto deviceCreateRequest) {
        this.requestValidationService.validateCreateRequest(deviceCreateRequest);
        final DeviceCreateCommand command = requestMapper.map(deviceCreateRequest);
        this.devicePort.create(command);
        return ResponseEntity.ok().build();
    }

    @AccessUserControl(permissions = {UserPermission.ROLE_ADMIN_UPDATE, UserPermission.ROLE_MANAGER_UPDATE})
    @PutMapping("/users")
    public ResponseEntity<?> assignUser(@RequestBody final DeviceUserRequestDto deviceUserRequest) {
        this.requestValidationService.validateUserRequest(deviceUserRequest);
        final DeviceUserRequest request = requestMapper.map(deviceUserRequest);
        this.devicePort.changeUserTo(request);
        return ResponseEntity.ok().build();
    }

    @AccessUserControl(permissions = {UserPermission.ROLE_ADMIN_UPDATE, UserPermission.ROLE_MANAGER_UPDATE})
    @PutMapping("/versions")
    public ResponseEntity<?> changeVersion(@RequestBody final DeviceVersionRequestDto deviceVersionRequest) {
        this.requestValidationService.validateVersionRequest(deviceVersionRequest);
        final DeviceVersionRequest request = requestMapper.map(deviceVersionRequest);
        this.devicePort.changeVersionTo(request);
        return ResponseEntity.ok().build();
    }

    @AccessUserControl(permissions = {UserPermission.ROLE_ADMIN_UPDATE, UserPermission.ROLE_MANAGER_UPDATE})
    @PutMapping("/profiles")
    public ResponseEntity<?> updateDevice(@RequestBody final DeviceUpdateRequestDto request) {
        this.requestValidationService.validateUpdateRequest(request);
        this.devicePort.updateDevice(requestMapper.map(request));
        return ResponseEntity.ok().build();
    }

    @AccessUserControl(permissions = {UserPermission.ROLE_ADMIN_UPDATE, UserPermission.ROLE_MANAGER_UPDATE})
    @PutMapping("/{id}/device-types")
    public ResponseEntity<?> updateDeviceType(@PathVariable final String id,
                                              @RequestParam("value") final String value) {
        this.devicePort.updateDeviceType(
                new DeviceTypeUpdateCommand(DeviceId.parse(id), DeviceType.valueOf(value.toUpperCase(Locale.ROOT))));
        return ResponseEntity.ok().build();
    }

    @AccessUserControl(permissions = {UserPermission.ROLE_ADMIN_UPDATE, UserPermission.ROLE_MANAGER_UPDATE})
    @PutMapping("/{id}/statuses")
    public ResponseEntity<?> updateStatus(@PathVariable final String id,
                                          @RequestParam("value") final String value) {
        this.devicePort.updateStatusField(
                new DeviceStatusUpdateCommand(DeviceId.parse(id), DeviceStatus.valueOf(value.toUpperCase(Locale.ROOT))));
        return ResponseEntity.ok().build();
    }

    @AccessUserControl(permissions = {UserPermission.ROLE_ADMIN_UPDATE, UserPermission.ROLE_MANAGER_UPDATE})
    @PutMapping("/{id}/identities")
    public ResponseEntity<?> updateIdentity(@PathVariable final String id,
                                            @RequestBody final DeviceIdentityRequestDto request) {
        this.devicePort.updateIdentityField(new DeviceIdentityUpdateCommand(DeviceId.parse(id), requestMapper.map(request)));
        return ResponseEntity.ok().build();
    }

    @AccessUserControl(permissions = {UserPermission.ROLE_ADMIN_UPDATE, UserPermission.ROLE_MANAGER_UPDATE})
    @PutMapping("/{id}/hardwares")
    public ResponseEntity<?> updateHardware(@PathVariable final String id,
                                            @RequestBody final DeviceHardwareRequestDto request) {
        this.devicePort.updateHardwareField(new DeviceHardwareUpdateCommand(DeviceId.parse(id), requestMapper.map(request)));
        return ResponseEntity.ok().build();
    }

    @AccessUserControl(permissions = {UserPermission.ROLE_ADMIN_UPDATE, UserPermission.ROLE_MANAGER_UPDATE})
    @PutMapping("/{id}/softwares")
    public ResponseEntity<?> updateSoftware(@PathVariable final String id,
                                            @RequestBody final DeviceSoftwareRequestDto request) {
        this.devicePort.updateSoftwareField(new DeviceSoftwareUpdateCommand(DeviceId.parse(id), requestMapper.map(request)));
        return ResponseEntity.ok().build();
    }

    @AccessUserControl(permissions = {UserPermission.ROLE_ADMIN_UPDATE, UserPermission.ROLE_MANAGER_UPDATE})
    @PutMapping("/{id}/networks")
    public ResponseEntity<?> updateNetwork(@PathVariable final String id,
                                           @RequestBody final DeviceNetworkRequestDto request) {
        this.devicePort.updateNetworkField(new DeviceNetworkUpdateCommand(DeviceId.parse(id), requestMapper.map(request)));
        return ResponseEntity.ok().build();
    }

    @AccessUserControl(permissions = {UserPermission.ROLE_ADMIN_UPDATE, UserPermission.ROLE_MANAGER_UPDATE})
    @PutMapping("/{id}/securities")
    public ResponseEntity<?> updateSecurity(@PathVariable final String id,
                                            @RequestBody final DeviceSecurityRequestDto request) {
        this.devicePort.updateSecurityField(new DeviceSecurityUpdateCommand(DeviceId.parse(id), requestMapper.map(request)));
        return ResponseEntity.ok().build();
    }

    @AccessUserControl(permissions = {UserPermission.ROLE_ADMIN_UPDATE, UserPermission.ROLE_MANAGER_UPDATE})
    @PutMapping("/{id}/locations")
    public ResponseEntity<?> updateLocation(@PathVariable final String id,
                                            @RequestBody final DeviceLocationRequestDto request) {
        this.devicePort.updateLocationField(new DeviceLocationUpdateCommand(DeviceId.parse(id), requestMapper.map(request)));
        return ResponseEntity.ok().build();
    }

    @AccessUserControl(permissions = {UserPermission.ROLE_ADMIN_UPDATE, UserPermission.ROLE_MANAGER_UPDATE})
    @PutMapping("/{id}/ownerships")
    public ResponseEntity<?> updateOwnership(@PathVariable final String id,
                                             @RequestBody final DeviceOwnershipRequestDto request) {
        this.devicePort.updateOwnershipField(new DeviceOwnershipUpdateCommand(DeviceId.parse(id), requestMapper.map(request)));
        return ResponseEntity.ok().build();
    }

    @AccessUserControl(permissions = {UserPermission.ROLE_ADMIN_UPDATE, UserPermission.ROLE_MANAGER_UPDATE})
    @PutMapping("/{id}/versions")
    public ResponseEntity<?> updateVersion(@PathVariable final String id,
                                           @RequestParam("value") final String value) {
        this.devicePort.updateVersionField(new DeviceVersionUpdateCommand(DeviceId.parse(id), value));
        return ResponseEntity.ok().build();
    }

    @GetMapping("/current-user")
    public ResponseEntity<?> getCurrentUserDevices() {
        final UserId currentUserId = this.currentUserApiService.getCurrentUserId();
        final List<DeviceDto> deviceResponse = this.devicePort.findDevicesByUserId(currentUserId)
                .stream()
                .map(responseMapper::mapToDeviceResponse)
                .toList();
        return ResponseEntity.ok().body(deviceResponse);
    }

    @PostMapping("/current-user/sessions")
    public ResponseEntity<?> startOperatorSession(@RequestHeader(HEADER_DEVICE_PAIR_KEY) final String pairKey) {
        final DeviceOperatorSessionCommand command = new DeviceOperatorSessionCommand(new DevicePairKey(pairKey),
                this.currentUserApiService.getCurrentUserId());
        return ResponseEntity.ok().body(responseMapper.map(this.devicePairPort.startOperatorSession(command)));
    }

    @DeleteMapping("/current-user/sessions")
    public ResponseEntity<?> endOperatorSession(@RequestHeader(HEADER_DEVICE_PAIR_KEY) final String pairKey) {
        this.devicePairPort.endOperatorSession(new DeviceOperatorSessionCommand(new DevicePairKey(pairKey),
                this.currentUserApiService.getCurrentUserId()));
        return ResponseEntity.noContent().build();
    }

    @PostMapping("/current-user/pairing-codes")
    public ResponseEntity<?> issuePairingCode() {
        final UserDto user = this.currentUserApiService.getCurrentUser();
        final DevicePairingCodeCommand command = new DevicePairingCodeCommand(
                new UserId(user.userId().value()),
                OperatorId.of(user.operatorId().value()),
                new DepartmentCode(user.departmentCode()));
        return ResponseEntity.ok().body(responseMapper.map(this.devicePairPort.issuePairingCode(command)));
    }

    @AccessUserControl(permissions = {UserPermission.ROLE_ADMIN_UPDATE, UserPermission.ROLE_MANAGER_UPDATE})
    @PostMapping("/{id}/activation-codes")
    public ResponseEntity<?> issueActivationCode(@PathVariable final String id) {
        return ResponseEntity.ok().body(responseMapper.map(this.devicePairPort.issueActivationCode(DeviceId.parse(id))));
    }

    @AccessUserControl(permissions = {UserPermission.ROLE_ADMIN_UPDATE, UserPermission.ROLE_MANAGER_UPDATE})
    @DeleteMapping("/{id}/pairings")
    public ResponseEntity<?> revokePairing(@PathVariable final String id) {
        this.devicePairPort.revoke(DeviceId.parse(id));
        return ResponseEntity.noContent().build();
    }

    @AccessUserControl(permissions = {UserPermission.ROLE_ADMIN_READ, UserPermission.ROLE_MANAGER_READ})
    @GetMapping("/{id}")
    public ResponseEntity<?> getDevice(@PathVariable final String id) {
        final DeviceId deviceId = DeviceId.parse(id);
        final Device device = this.devicePort.getDevice(deviceId);
        return ResponseEntity.ok(responseMapper.mapToDeviceResponse(device));
    }

    @AccessUserControl(permissions = {UserPermission.ROLE_ADMIN_READ, UserPermission.ROLE_MANAGER_READ})
    @GetMapping
    public ResponseEntity<?> getAllDevices() {
        final List<Device> devices = this.devicePort.allDevices();
        final List<DeviceDto> deviceResponse = devices
                .stream()
                .map(responseMapper::mapToDeviceResponse)
                .toList();
        return ResponseEntity.ok().body(deviceResponse);
    }

}
