package com.warehouse.shipment.infrastructure.adapter.primary;

import java.time.Clock;
import java.time.Duration;
import org.springframework.beans.factory.annotation.Value;
import com.warehouse.commonassets.exception.ProblemCode;
import com.warehouse.commonassets.identificator.BillingCustomerId;
import com.warehouse.commonassets.security.AttemptLimiter;
import com.warehouse.commonassets.security.InMemoryAttemptLimiter;
import com.warehouse.exceptionhandler.exception.RestException;
import com.warehouse.commonassets.publicapi.PublicApi;
import com.warehouse.shipment.application.port.primary.ShipmentCustomerPort;
import com.warehouse.shipment.application.port.primary.ShipmentPort;
import com.warehouse.shipment.application.port.primary.command.ShipmentCreateCommand;
import com.warehouse.shipment.application.port.primary.result.ShipmentCreateResponse;
import com.warehouse.shipment.domain.exception.enumeration.ErrorCode;
import com.warehouse.shipment.domain.helper.Result;
import com.warehouse.shipment.infrastructure.adapter.primary.api.ExternalShipmentCreateRequestApi;
import com.warehouse.shipment.infrastructure.adapter.primary.api.ExternalShipmentCreateResponseApi;
import com.warehouse.shipment.infrastructure.adapter.primary.mapper.ShipmentRequestMapper;
import com.warehouse.shipment.infrastructure.adapter.primary.validator.ShipmentRequestValidator;
import io.micrometer.core.annotation.Counted;
import io.micrometer.core.annotation.Timed;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping(PublicApi.V1_PATH + "/shipments")
public class ShipmentExternalController {

    private static final String PAYMENT_PATH = PublicApi.V1_PATH + "/payments/";

    private final ShipmentPort shipmentPort;

    private final ShipmentCustomerPort shipmentCustomerPort;

    private final ShipmentRequestValidator shipmentRequestValidator;

    private final ShipmentRequestMapper requestMapper;

    private final AttemptLimiter customerRequestLimiter;

    public ShipmentExternalController(final ShipmentPort shipmentPort,
                                      final ShipmentCustomerPort shipmentCustomerPort,
                                      final ShipmentRequestValidator shipmentRequestValidator,
                                      final ShipmentRequestMapper requestMapper,
                                      @Value("${shipment.external.max-requests-per-client:30}")
                                      final int maxRequestsPerCustomer,
                                      @Value("${shipment.external.rate-window:PT10M}") final Duration rateWindow) {
        this.shipmentPort = shipmentPort;
        this.shipmentCustomerPort = shipmentCustomerPort;
        this.shipmentRequestValidator = shipmentRequestValidator;
        this.requestMapper = requestMapper;
        this.customerRequestLimiter = new InMemoryAttemptLimiter(maxRequestsPerCustomer, rateWindow,
                Clock.systemUTC());
    }

    @PostMapping
    @Counted(value = "controller.shipment.external.create")
    @Timed(value = "controller.shipment.external.create")
    public ExternalShipmentCreateResponseApi create(
            @RequestBody final ExternalShipmentCreateRequestApi externalShipmentRequest) {
        final BillingCustomerId billingCustomerId = this.shipmentCustomerPort.currentActiveCustomer();
        final String limiterKey = String.valueOf(billingCustomerId.value());
        if (this.customerRequestLimiter.isBlocked(limiterKey)) {
            throw new RestException(ProblemCode.RATE_LIMIT, HttpStatus.TOO_MANY_REQUESTS.value(),
                    "Too many requests. Try again later");
        }
        this.customerRequestLimiter.recordAttempt(limiterKey);
        this.shipmentRequestValidator.validateRequest(externalShipmentRequest.shipment());
        final ShipmentCreateCommand command = this.requestMapper.mapExternalCreateRequest(
                externalShipmentRequest.shipment());
        command.setBillingCustomerId(billingCustomerId);
        final Result<ShipmentCreateResponse, ErrorCode> result = this.shipmentPort.ship(command);

        if (result.isFailure()) {
            throw rejected(result.getFailure());
        }
        final ShipmentCreateResponse response = result.getSuccess();
        return new ExternalShipmentCreateResponseApi(response.shipmentId().value().toString(),
                response.trackingNumber(),
                response.paymentRequired() ? PAYMENT_PATH + response.trackingNumber() : null);
    }

    private RestException rejected(final ErrorCode errorCode) {
        final HttpStatus status = errorCode.getCode() >= HttpStatus.INTERNAL_SERVER_ERROR.value()
                ? HttpStatus.SERVICE_UNAVAILABLE
                : HttpStatus.BAD_REQUEST;
        return new RestException(ProblemCode.fromName(errorCode.name(), ProblemCode.REQUEST_REJECTED),
                status.value(), errorCode.getMessage());
    }
}
