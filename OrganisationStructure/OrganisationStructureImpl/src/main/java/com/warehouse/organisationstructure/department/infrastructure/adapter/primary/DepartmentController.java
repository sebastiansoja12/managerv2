package com.warehouse.organisationstructure.department.infrastructure.adapter.primary;

import static org.springframework.http.HttpStatus.NON_AUTHORITATIVE_INFORMATION;

import java.util.List;
import java.util.Set;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authorization.AuthorizationDeniedException;
import org.springframework.web.bind.annotation.*;

import com.warehouse.auth.AccessUserControl;
import com.warehouse.commonassets.enumeration.UserPermission;
import com.warehouse.commonassets.identificator.DepartmentCode;
import com.warehouse.commonassets.identificator.DepartmentId;
import com.warehouse.organisationstructure.department.domain.enumeration.DepartmentType;
import com.warehouse.organisationstructure.department.domain.exception.RestException;
import com.warehouse.organisationstructure.department.domain.helper.Result;
import com.warehouse.organisationstructure.department.domain.model.Department;
import com.warehouse.organisationstructure.department.domain.model.DepartmentCreateCommand;
import com.warehouse.organisationstructure.department.application.port.primary.DepartmentPort;
import com.warehouse.organisationstructure.department.domain.vo.*;
import com.warehouse.organisationstructure.department.infrastructure.adapter.primary.api.dto.*;
import com.warehouse.organisationstructure.department.infrastructure.adapter.primary.mapper.RequestMapper;
import com.warehouse.organisationstructure.department.infrastructure.adapter.primary.mapper.ResponseMapper;
import com.warehouse.organisationstructure.department.infrastructure.adapter.primary.validator.DepartmentRequestValidator;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

@RestController
@RequestMapping("/departments")
@AccessUserControl
public class DepartmentController {

    private static final Logger log = LoggerFactory.getLogger(DepartmentController.class);

    private final DepartmentPort departmentPort;

    private final Set<DepartmentRequestValidator> departmentRequestValidators;

    public DepartmentController(final DepartmentPort departmentPort,
                                final Set<DepartmentRequestValidator> departmentRequestValidators) {
        this.departmentPort = departmentPort;
        this.departmentRequestValidators = departmentRequestValidators;
    }

    @PostMapping
    @AccessUserControl(permissions = {UserPermission.ROLE_ADMIN_UPDATE, UserPermission.ROLE_MANAGER_UPDATE})
    public ResponseEntity<?> create(@RequestBody final DepartmentCreateApiRequest departmentCreateApiRequest) {
		final Result<Void, List<String>> result = this.getValidator(departmentCreateApiRequest.getResourceName()).validateBody(departmentCreateApiRequest);

        if (result.isFailure()) {
            return ResponseEntity.badRequest().body(result.getFailure());
        }

        final DepartmentCreateCommand command = RequestMapper.map(departmentCreateApiRequest);

        try {
            final DepartmentCreateResponse response = this.departmentPort.createDepartments(command);
            return ResponseEntity.ok().body(ResponseMapper.mapToCreateApiResponse(response));
        } catch (final RestException e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }

    @PutMapping
    @AccessUserControl(permissions = {UserPermission.ROLE_ADMIN_UPDATE, UserPermission.ROLE_MANAGER_UPDATE})
    public ResponseEntity<?> updateAddress(@RequestBody final UpdateAddressApiRequest updateAddressApiRequest) {
        final Result<Void, List<String>> result = this.getValidator(updateAddressApiRequest.getResourceName()).validateBody(updateAddressApiRequest);
        if (result.isFailure()) {
            return ResponseEntity.badRequest().body(result.getFailure());
        }

        final UpdateAddressCommand request = RequestMapper.map(updateAddressApiRequest);
        this.departmentPort.changeAddress(request);
        return ResponseEntity.status(HttpStatus.OK).build();
    }

    @PutMapping("/active-departments")
    @AccessUserControl(permissions = {UserPermission.ROLE_ADMIN_UPDATE, UserPermission.ROLE_MANAGER_UPDATE})
    public ResponseEntity<?> updateDepartmentActiveStatus(@RequestParam final Boolean active,
                                                          @RequestParam final String departmentCode,
                                                          @RequestParam(required = false) final String reason) {
        final DepartmentCode departmentCodeValue = new DepartmentCode(departmentCode);
        this.departmentPort.changeDepartmentActive(departmentCodeValue, active, reason);
        return ResponseEntity.status(HttpStatus.OK).build();
    }


    @PutMapping("/department-type")
    @AccessUserControl(permissions = {UserPermission.ROLE_ADMIN_UPDATE, UserPermission.ROLE_MANAGER_UPDATE})
    public ResponseEntity<?> changeDepartmentType(@RequestParam final String departmentType,
                                                  @RequestParam final String departmentCode) {
        final DepartmentCode departmentCodeValue = new DepartmentCode(departmentCode);
        final DepartmentType type = DepartmentType.valueOf(departmentType);
        this.departmentPort.changeDepartmentType(departmentCodeValue, type);
        return ResponseEntity.status(HttpStatus.OK).build();
    }

    @PutMapping("/identification-numbers")
    @AccessUserControl(permissions = {UserPermission.ROLE_ADMIN_UPDATE, UserPermission.ROLE_MANAGER_UPDATE})
    public ResponseEntity<?> updateIdentificationNumber(
			@RequestBody final IdentificationNumberChangeApiRequest identificationNumberChangeRequest) {
        final Result<Void, List<String>> result = this.getValidator(identificationNumberChangeRequest.getResourceName())
                .validateBody(identificationNumberChangeRequest);

        if (result.isFailure()) {
            return ResponseEntity.badRequest().body(result.getFailure());
        }

        final IdentificationNumberChangeCommand request = RequestMapper.map(identificationNumberChangeRequest);
        final IdentificationNumberChangeResponse response = this.departmentPort.changeIdentificationNumber(request);
        return ResponseEntity.ok(ResponseMapper.map(response));
    }

    @PutMapping("/statuses")
    @AccessUserControl(permissions = {UserPermission.ROLE_ADMIN_UPDATE})
    public ResponseEntity<?> changeDepartmentStatus(
            @RequestBody final ChangeDepartmentStatusApi departmentStatusRequest) {
        final Result<Void, List<String>> result = this.getValidator(departmentStatusRequest.getResourceName())
                .validateBody(departmentStatusRequest);

        if (result.isFailure()) {
            return ResponseEntity.badRequest().body(result.getFailure());
        }
		final ChangeDepartmentStatusCommand command = new ChangeDepartmentStatusCommand(
				new DepartmentCode(departmentStatusRequest.departmentCode().value()), departmentStatusRequest.status(),
				departmentStatusRequest.reason());
        this.departmentPort.changeStatus(command);
        return ResponseEntity.ok().build();
    }

    @PutMapping("/statuses/archive")
    @AccessUserControl(permissions = {UserPermission.ROLE_ADMIN_UPDATE, UserPermission.ROLE_MANAGER_UPDATE})
    public ResponseEntity<?> archiveDepartment(
            @RequestBody final ChangeDepartmentStatusApi departmentStatusRequest) {
        final Result<Void, List<String>> result = this.getValidator(departmentStatusRequest.getResourceName())
                .validateBody(departmentStatusRequest);

        if (result.isFailure() || !Department.Status.ARCHIVED.name().equals(departmentStatusRequest.status())) {
            return ResponseEntity.badRequest().build();
        }

        final ChangeDepartmentStatusCommand command = new ChangeDepartmentStatusCommand(
                new DepartmentCode(departmentStatusRequest.departmentCode().value()), departmentStatusRequest.status(),
                departmentStatusRequest.reason());
        this.departmentPort.changeStatus(command);
        return ResponseEntity.ok().build();
    }

    @PutMapping("/emails")
    @AccessUserControl(permissions = {UserPermission.ROLE_ADMIN_UPDATE, UserPermission.ROLE_MANAGER_UPDATE})
    public ResponseEntity<?> changeDepartmentEmail(
            @RequestBody final ChangeDepartmentEmailApiRequest changeDepartmentEmailRequest) {
        final Result<Void, List<String>> result = this.getValidator(changeDepartmentEmailRequest.getResourceName())
                .validateBody(changeDepartmentEmailRequest);

        if (result.isFailure()) {
            return ResponseEntity.badRequest().body(result.getFailure());
        }
        final DepartmentCode departmentCode = new DepartmentCode(changeDepartmentEmailRequest.departmentCode().value());
        this.departmentPort.changeEmail(departmentCode, changeDepartmentEmailRequest.email());
        return ResponseEntity.ok().build();
    }

    @GetMapping("/{value}")
    public ResponseEntity<?> viewByDepartmentCode(@PathVariable final String value) {
        final DepartmentCode departmentCode = new DepartmentCode(value);
        final Department department = departmentPort.findByDepartmentCode(departmentCode);
        if (department == null) {
            return ResponseEntity.notFound().build();
        }
        return ResponseEntity
                .status(HttpStatus.OK)
                .body(ResponseMapper.map(department));
    }

    @GetMapping("/id/{value}")
    public ResponseEntity<?> viewByDepartmentId(@PathVariable final Long value) {
        final Department department = departmentPort.findByDepartmentId(new DepartmentId(value));
        if (department == null) {
            return ResponseEntity.notFound().build();
        }
        return ResponseEntity
                .status(HttpStatus.OK)
                .body(ResponseMapper.map(department));
    }

    @GetMapping
    public ResponseEntity<?> allDepartments() {
        return ResponseEntity
                .status(HttpStatus.OK)
                .body(this.departmentPort.findAll().stream().map(ResponseMapper::map).toList());
    }

    @GetMapping("/archived")
    @AccessUserControl(permissions = {UserPermission.ROLE_ADMIN_READ})
    public ResponseEntity<?> allArchivedDepartments() {
        return ResponseEntity
                .status(HttpStatus.OK)
                .body(this.departmentPort.findAllArchived().stream().map(ResponseMapper::map).toList());
    }

    public DepartmentRequestValidator getValidator(final String resourceName) {
        return this.departmentRequestValidators.stream()
                .filter(validator -> validator.getResourceName().equals(resourceName))
                .findFirst()
                .orElseThrow(() -> new IllegalArgumentException("No validator found for resource: " + resourceName));
    }

    @ExceptionHandler(RestException.class)
    public ResponseEntity<?> handleRestException(final RestException e) {
        return ResponseEntity.badRequest().body(e.getMessage());
    }

    @ExceptionHandler(AuthorizationDeniedException.class)
    public ResponseEntity<?> handleRestException(final AuthorizationDeniedException e) {
        return ResponseEntity.status(NON_AUTHORITATIVE_INFORMATION).body(e.getMessage());
    }
}
