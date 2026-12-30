package com.warehouse.delivery.infrastructure.adapter.primary;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;

import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import com.warehouse.auth.AccessUserControl;
import com.warehouse.commonassets.exception.ProblemCode;
import com.warehouse.commonassets.exception.ProblemDetails;
import com.warehouse.commonassets.exception.ProblemDetailsException;
import com.warehouse.commonassets.repository.TenantContextProvider;
import com.warehouse.delivery.application.port.primary.DeliveryPort;
import com.warehouse.delivery.domain.vo.DeliverySnapshot;
import com.warehouse.delivery.infrastructure.adapter.primary.api.CreateDeliveryApiRequest;
import com.warehouse.delivery.infrastructure.adapter.primary.api.DeliveryIdDto;
import com.warehouse.delivery.infrastructure.adapter.primary.api.DeriveDeliveryApiRequest;
import com.warehouse.delivery.infrastructure.adapter.primary.mapper.DeliveryApiRequestMapper;

@AccessUserControl
@RestController
@RequestMapping("/v2/deliveries")
public class DeliveryCreationController {

    private final DeliveryPort deliveryPort;
    private final DeliveryApiRequestMapper mapper;
    private final TenantContextProvider tenantContextProvider;

    public DeliveryCreationController(final DeliveryPort deliveryPort,
                                      final DeliveryApiRequestMapper mapper,
                                      final TenantContextProvider tenantContextProvider) {
        this.deliveryPort = deliveryPort;
        this.mapper = mapper;
        this.tenantContextProvider = tenantContextProvider;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public DeliveryIdDto createDelivery(@Valid @RequestBody final CreateDeliveryApiRequest request) {
        return map(this.deliveryPort.createDelivery(
                this.mapper.map(request, this.tenantContextProvider.currentUserId())));
    }

    @PostMapping("/derived")
    @ResponseStatus(HttpStatus.CREATED)
    public DeliveryIdDto createDerivedDelivery(@Valid @RequestBody final DeriveDeliveryApiRequest request) {
        return map(this.deliveryPort.createDerivedDelivery(
                this.mapper.map(request, this.tenantContextProvider.currentUserId())));
    }

    @ExceptionHandler(DataIntegrityViolationException.class)
    public ResponseEntity<ProblemDetails> handleConcurrentCreation(final DataIntegrityViolationException exception,
                                                                   final HttpServletRequest request) {
        final ProblemDetailsException problem = new ProblemDetailsException(ProblemCode.DELIVERY_ALREADY_EXISTS,
                HttpStatus.CONFLICT.value(), "Delivery was created at the same time by another request");
        return ResponseEntity.status(HttpStatus.CONFLICT).contentType(MediaType.APPLICATION_PROBLEM_JSON)
                .body(ProblemDetails.fromException(problem, request.getRequestURI(),
                        HttpStatus.CONFLICT.getReasonPhrase()));
    }

    private DeliveryIdDto map(final DeliverySnapshot delivery) {
        return new DeliveryIdDto(delivery.deliveryId().getId());
    }
}
