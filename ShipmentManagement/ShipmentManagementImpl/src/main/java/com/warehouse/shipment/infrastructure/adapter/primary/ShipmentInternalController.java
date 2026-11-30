package com.warehouse.shipment.infrastructure.adapter.primary;

import jakarta.persistence.OptimisticLockException;
import org.hibernate.StaleStateException;
import org.springframework.dao.OptimisticLockingFailureException;
import com.warehouse.auth.AccessUserControl;
import com.warehouse.commonassets.enumeration.UserPermission;
import com.warehouse.shipment.application.port.secondary.DepartmentServicePort;
import com.warehouse.shipment.application.port.primary.command.*;
import com.warehouse.shipment.application.port.primary.result.ShipmentCreateResponse;
import com.warehouse.shipment.application.port.primary.result.ShipmentRouteLog;
import com.warehouse.shipment.application.port.primary.result.ShipmentResult;

import com.warehouse.commonassets.enumeration.ShipmentType;
import com.warehouse.commonassets.identificator.ShipmentId;
import com.warehouse.commonassets.identificator.TrackingNumber;
import com.warehouse.shipment.domain.exception.ShipmentModificationException;
import com.warehouse.shipment.domain.exception.ShipmentRequestRejectedException;
import com.warehouse.shipment.domain.exception.enumeration.ErrorCode;
import com.warehouse.shipment.domain.helper.Result;
import com.warehouse.shipment.domain.vo.Party;
import com.warehouse.shipment.application.port.primary.ShipmentPort;
import com.warehouse.shipment.application.port.secondary.ShipmentConfigurationPort;
import com.warehouse.shipment.domain.vo.conf.ShipmentValidationRules;
import com.warehouse.shipment.infrastructure.adapter.primary.api.*;
import com.warehouse.shipment.infrastructure.adapter.primary.exception.EmptyRequestException;
import com.warehouse.shipment.infrastructure.adapter.primary.exception.ShipmentValidationException;
import com.warehouse.shipment.infrastructure.adapter.primary.mapper.ShipmentRequestMapper;
import com.warehouse.shipment.infrastructure.adapter.primary.mapper.ShipmentResponseMapper;
import com.warehouse.shipment.infrastructure.adapter.primary.validator.ShipmentRequestValidator;
import com.warehouse.shipment.infrastructure.adapter.secondary.exception.TechnicalException;
import io.micrometer.core.annotation.Counted;
import io.micrometer.core.annotation.Timed;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;


@AccessUserControl
@RestController
@RequestMapping("/shipments")
public class ShipmentInternalController {

    private final ShipmentPort shipmentPort;
    
    private final ShipmentRequestValidator shipmentRequestValidator;

    private final ShipmentRequestMapper requestMapper;

    private final ShipmentResponseMapper responseMapper;

    private final ShipmentConfigurationPort shipmentConfigurationServicePort;

    private final DepartmentServicePort departmentServicePort;


	public ShipmentInternalController(final ShipmentPort shipmentPort,
                                      final ShipmentRequestValidator shipmentRequestValidator,
                                      final ShipmentRequestMapper requestMapper,
                                      final ShipmentResponseMapper responseMapper,
                                      final ShipmentConfigurationPort shipmentConfigurationServicePort,
                                      final DepartmentServicePort departmentServicePort) {
        this.shipmentPort = shipmentPort;
        this.shipmentRequestValidator = shipmentRequestValidator;
        this.requestMapper = requestMapper;
        this.responseMapper = responseMapper;
        this.shipmentConfigurationServicePort = shipmentConfigurationServicePort;
        this.departmentServicePort = departmentServicePort;
    }

    @PostMapping
    @Counted(value = "controller.shipment.create")
    @Timed(value = "controller.shipment.create")
    public ResponseEntity<?> create(@RequestBody final ShipmentCreateRequestApi shipmentRequest) {
        final ShipmentValidationRules validationRules =
                this.shipmentConfigurationServicePort.getCurrentOperatorShipmentConfiguration().validationRules();
        shipmentRequestValidator.validateRequest(shipmentRequest, validationRules);
        final ShipmentCreateCommand request = requestMapper.mapCreateRequest(shipmentRequest);
        final Result<ShipmentCreateResponse, ErrorCode> result = shipmentPort.ship(request);

        final ResponseEntity<?> response;
        if (result.isSuccess()) {
            response = ResponseEntity
                    .ok()
                    .body(responseMapper.map(result.getSuccess()));
        } else {
            response = ResponseEntity
                    .badRequest()
                    .body(result.getFailure().getMessage());
        }
        return response;
    }

    @PutMapping("/cancel/{id}")
    @AccessUserControl(permissions = {UserPermission.ROLE_ADMIN_UPDATE, UserPermission.ROLE_MANAGER_UPDATE})
    @Counted(value = "controller.shipment.cancel")
    @Timed(value = "controller.shipment.cancel")
    public ResponseEntity<?> cancel(@PathVariable final Long id) {
        final ShipmentId shipmentId = new ShipmentId(id);
        this.shipmentPort.cancel(shipmentId);

        return ResponseEntity.ok().build();
    }

    @GetMapping("/{shipmentId}")
    @Counted(value = "controller.shipment.get")
    @Timed(value = "controller.shipment.get")
    public ResponseEntity<?> get(@PathVariable final Long shipmentId) {
        final ShipmentResult shipment = shipmentPort.loadShipment(new ShipmentId(shipmentId));
        final ShipmentDto shipmentResponse = responseMapper.map(shipment);
        return ResponseEntity.status(HttpStatus.OK).body(shipmentResponse);
    }

    @GetMapping("/{shipmentId}/control-center")
    @Counted(value = "controller.shipment.controlcenter.get")
    @Timed(value = "controller.shipment.controlcenter.get")
    public ResponseEntity<?> getControlCenter(@PathVariable final Long shipmentId) {
        final ShipmentRouteLog controlCenter = shipmentPort.loadShipmentWithRouteLog(
                new ShipmentId(shipmentId));
        return ResponseEntity.status(HttpStatus.OK).body(responseMapper.mapShipmentRouteLog(controlCenter, departmentServicePort));
    }

    @GetMapping("/tracking-numbers/{trackingNumber}")
    @Counted(value = "controller.shipment.trackingnumber.get")
    @Timed(value = "controller.shipment.trackingnumber.get")
    public ResponseEntity<?> getByTrackingNumber(@PathVariable final String trackingNumber) {
        final ShipmentResult shipment = shipmentPort.loadShipment(new TrackingNumber(trackingNumber));
        final ShipmentDto shipmentResponse = responseMapper.map(shipment);
        return ResponseEntity.status(HttpStatus.OK).body(shipmentResponse);
    }

    @GetMapping("/tracking-numbers/{trackingNumber}/control-center")
    @Counted(value = "controller.shipment.trackingnumber.controlcenter.get")
    @Timed(value = "controller.shipment.trackingnumber.controlcenter.get")
    public ResponseEntity<?> getControlCenterByTrackingNumber(@PathVariable final String trackingNumber) {
        final ShipmentRouteLog shipment = shipmentPort.loadShipmentWithRouteLog(
                new TrackingNumber(trackingNumber));
        return ResponseEntity.status(HttpStatus.OK).body(responseMapper.mapShipmentRouteLog(shipment, departmentServicePort));
    }

    @PutMapping("/deliveries")
    @Counted(value = "controller.shipment.delivery")
    @Timed(value = "controller.shipment.delivery")
    public ResponseEntity<?> deliverShipment(@RequestBody final ShipmentDeliveryRequestApiDto deliveryRequest) {
        final ShipmentDeliveryCommand command = requestMapper.map(deliveryRequest);
        this.shipmentPort.processShipmentDelivery(command);
        return ResponseEntity.status(HttpStatus.OK).body(new ShipmentResponseInformation(Status.OK));
    }
    
    @PutMapping("/status")
    @Counted(value = "controller.shipment.status.update")
    @Timed(value = "controller.shipment.status.update")
    public ResponseEntity<?> updateStatus(@RequestBody final ShipmentStatusRequestApi shipmentStatusRequest) {
        shipmentRequestValidator.validateBody(shipmentStatusRequest);
        final ShipmentStatusRequest request = requestMapper.map(shipmentStatusRequest);
        shipmentPort.changeShipmentStatusTo(request);
        return ResponseEntity.status(HttpStatus.OK).body(new ShipmentResponseInformation(Status.OK));
    }

    @PutMapping("/tracking-numbers/{trackingNumber}/status")
    @Counted(value = "controller.shipment.trackingnumber.status.update")
    @Timed(value = "controller.shipment.trackingnumber.status.update")
    public ResponseEntity<?> updateStatusByTrackingNumber(@PathVariable final String trackingNumber,
                                                          @RequestBody final ShipmentStatusChangeRequestApi statusRequest) {
        final ShipmentStatusRequestApi shipmentStatusRequest = new ShipmentStatusRequestApi(
                ShipmentIdDto.from(shipmentPort.findShipmentId(new TrackingNumber(trackingNumber))),
                statusRequest == null ? null : statusRequest.shipmentStatus());
        shipmentRequestValidator.validateBody(shipmentStatusRequest);
        shipmentPort.changeShipmentStatusTo(requestMapper.map(shipmentStatusRequest));
        return ResponseEntity.status(HttpStatus.OK).body(new ShipmentResponseInformation(Status.OK));
    }

    @GetMapping("/exists/{shipmentId}")
    @Counted(value = "controller.shipment.exist")
    @Timed(value = "controller.shipment.exist")
    public ResponseEntity<?> existsShipment(@PathVariable final Long shipmentId) {
        return ResponseEntity.status(HttpStatus.OK).body(shipmentPort.existsShipment(new ShipmentId(shipmentId)));
    }

    @PutMapping("/person")
    @AccessUserControl(permissions = {UserPermission.ROLE_ADMIN_UPDATE, UserPermission.ROLE_MANAGER_UPDATE})
    @Counted(value = "controller.person.update")
    @Timed(value = "controller.person.update")
    public ResponseEntity<?> updatePerson(@RequestBody final PersonApi personRequest,
                                          @RequestParam("shipmentId") final Long shipmentId,
                                          @RequestParam("personType") final PersonType personType) {
        final Party party = this.requestMapper.mapToParty(personRequest);
        this.shipmentPort.changePersonTo(party,
                com.warehouse.shipment.domain.enumeration.PersonType.valueOf(personType.name()),
                new ShipmentId(shipmentId));
        return ResponseEntity.status(HttpStatus.OK).body(new ShipmentResponseInformation(Status.OK));
    }
    
    @PutMapping("/tracking-numbers/{trackingNumber}/cancel")
    @AccessUserControl(permissions = {UserPermission.ROLE_ADMIN_UPDATE, UserPermission.ROLE_MANAGER_UPDATE})
    @Counted(value = "controller.shipment.trackingnumber.cancel")
    @Timed(value = "controller.shipment.trackingnumber.cancel")
    public ResponseEntity<?> cancelByTrackingNumber(@PathVariable final String trackingNumber) {
        this.shipmentPort.cancel(this.shipmentPort.findShipmentId(new TrackingNumber(trackingNumber)));
        return ResponseEntity.ok().build();
    }

    @PutMapping("/tracking-numbers/{trackingNumber}/person")
    @AccessUserControl(permissions = {UserPermission.ROLE_ADMIN_UPDATE, UserPermission.ROLE_MANAGER_UPDATE})
    @Counted(value = "controller.shipment.trackingnumber.person.update")
    @Timed(value = "controller.shipment.trackingnumber.person.update")
    public ResponseEntity<?> updatePersonByTrackingNumber(@RequestBody final PersonApi personRequest,
                                                          @PathVariable final String trackingNumber,
                                                          @RequestParam("personType") final PersonType personType) {
        final Party party = this.requestMapper.mapToParty(personRequest);
        this.shipmentPort.changePersonTo(party,
                com.warehouse.shipment.domain.enumeration.PersonType.valueOf(personType.name()),
                this.shipmentPort.findShipmentId(new TrackingNumber(trackingNumber)));
        return ResponseEntity.status(HttpStatus.OK).body(new ShipmentResponseInformation(Status.OK));
    }

    @PutMapping("/shipment-type")
    @AccessUserControl(permissions = {UserPermission.ROLE_ADMIN_UPDATE, UserPermission.ROLE_MANAGER_UPDATE})
    @Counted(value = "controller.shipment.type.update")
    @Timed(value = "controller.shipment.type.update")
	public ResponseEntity<?> changeShipmentType(@RequestParam("shipmentType") final ShipmentType shipmentType,
                                                @RequestParam("shipmentId") final Long shipmentId) {
        final ChangeShipmentTypeRequest request = new ChangeShipmentTypeRequest(new ShipmentId(shipmentId), shipmentType);
        this.shipmentPort.changeShipmentTypeTo(request);
        return ResponseEntity.status(HttpStatus.OK).body(new ShipmentResponseInformation(Status.OK));
    }

    @ExceptionHandler
    public ResponseEntity<?> handleException(final EmptyRequestException exception) {
        return ResponseEntity.badRequest().body(exception.getMessage());
    }

    @ExceptionHandler(ShipmentValidationException.class)
    public ResponseEntity<?> handleException(final ShipmentValidationException exception) {
        return ResponseEntity.status(exception.getCode()).body(exception.getValidationErrors());
    }

    @ExceptionHandler(TechnicalException.class)
    public ResponseEntity<?> handleException(final TechnicalException exception) {
        return ResponseEntity.status(exception.getCode()).body(exception.getMessage());
    }

    @ExceptionHandler(IllegalArgumentException.class)
    public ResponseEntity<?> handleException(final IllegalArgumentException exception) {
        return ResponseEntity.badRequest().body(exception.getMessage());
    }

    @ExceptionHandler(ShipmentModificationException.class)
    public ResponseEntity<?> handleException(final ShipmentModificationException exception) {
        return ResponseEntity.status(HttpStatus.CONFLICT).body(exception.getMessage());
    }

    @ExceptionHandler(ShipmentRequestRejectedException.class)
    public ResponseEntity<?> handleException(final ShipmentRequestRejectedException exception) {
        return ResponseEntity.status(exception.getErrorCode().getCode()).body(exception.getMessage());
    }

    @ExceptionHandler({OptimisticLockingFailureException.class, OptimisticLockException.class,
            StaleStateException.class})
    public ResponseEntity<?> handleConcurrentModification(final RuntimeException exception) {
        return ResponseEntity.status(HttpStatus.CONFLICT)
                .body("Shipment was changed by another request, reload it and retry");
    }


}
