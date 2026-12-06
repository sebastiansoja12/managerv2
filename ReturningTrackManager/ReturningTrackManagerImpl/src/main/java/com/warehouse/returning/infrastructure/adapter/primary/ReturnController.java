package com.warehouse.returning.infrastructure.adapter.primary;

import java.util.Map;
import java.util.Set;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import com.warehouse.returning.domain.vo.DepartmentId;
import com.warehouse.returning.domain.exception.ReturnTokenIssuanceException;
import com.warehouse.returning.domain.exception.StatusChangeException;
import com.warehouse.returning.domain.helper.Result;
import com.warehouse.returning.domain.model.ChangeReturnStatusRequest;
import com.warehouse.returning.domain.model.ReturnPackage;
import com.warehouse.returning.domain.model.ReturnRequest;
import com.warehouse.returning.domain.model.ReturnStatus;
import com.warehouse.returning.application.port.primary.ReturnPort;
import com.warehouse.returning.infrastructure.adapter.primary.security.ApiKeyService;
import com.warehouse.returning.domain.vo.*;
import com.warehouse.returning.infrastructure.adapter.primary.api.*;
import com.warehouse.returning.infrastructure.adapter.primary.api.ResponseStatus;
import com.warehouse.returning.infrastructure.adapter.primary.api.dto.ReturnPageApi;
import com.warehouse.returning.infrastructure.adapter.primary.api.dto.ReturnPackageApi;
import com.warehouse.returning.infrastructure.adapter.primary.api.dto.ReturnRequestApi;
import com.warehouse.returning.infrastructure.adapter.primary.api.dto.ReturnResponseApi;
import com.warehouse.returning.infrastructure.adapter.primary.mapper.RequestMapper;
import com.warehouse.returning.infrastructure.adapter.primary.mapper.ResponseMapper;
import com.warehouse.returning.infrastructure.adapter.primary.validator.RequestValidator;
import com.warehouse.returning.infrastructure.adapter.secondary.exception.BusinessException;
import com.warehouse.returning.infrastructure.adapter.secondary.exception.RestException;

import io.jsonwebtoken.security.SignatureException;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

@RestController
@RequestMapping("/returns")
public class ReturnController {

    private static final Logger log = LoggerFactory.getLogger(ReturnController.class);

    private final ReturnPort returnPort;

    private final Set<RequestValidator> requestValidators;

    private final ApiKeyService apiKeyService;

    private final AuthenticatedOperator authenticatedOperator;

    public ReturnController(final ReturnPort returnPort,
                            final Set<RequestValidator> requestValidators,
                            final ApiKeyService apiKeyService) {
        this.returnPort = returnPort;
        this.requestValidators = requestValidators;
        this.apiKeyService = apiKeyService;
        this.authenticatedOperator = new AuthenticatedOperator(apiKeyService);
    }

    @PostMapping
    public ResponseEntity<?> process(
            @RequestHeader(value = "Authorization") final String authorizationHeader,
            @RequestBody @Valid final ReturnRequestApi returnApiRequest) {

        log.info("Received return request: {}", returnApiRequest.toString());

        final Result validationResult = this.getValidator(returnApiRequest.getClassName()).validateBody(returnApiRequest);

        if (validationResult.isFailure()) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(validationResult.getFailure());
        }

        final String token = authorizationHeader.substring(7);
        final DecodedApiOperator decodedApiOperator = this.apiKeyService.decodeJwt(token);
        
        ResponseEntity<?> responseEntity;

		try {

			log.info("Processing return request from user: {}", decodedApiOperator.userId().value());

			final ReturnRequest request = RequestMapper.map(returnApiRequest, decodedApiOperator);

			final ReturnResponse response = this.returnPort.process(request);
			final ReturnResponseApi responseApi = ResponseMapper.toResponseApi(response);

			log.info("Return request processed successfully for user: {}", decodedApiOperator.userId().value());
			responseEntity = ResponseEntity.ok(responseApi);

        } catch (final SignatureException e) {
            log.error("Invalid JWT token: {}", e.getMessage());
            responseEntity = ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                    .body(Map.of("error", "Invalid or expired token"));
        } catch (final ReturnTokenIssuanceException e) {
            log.error("Return request rolled back, return tokens could not be issued: {}", e.getMessage());
            responseEntity = ResponseEntity.status(HttpStatus.SERVICE_UNAVAILABLE)
                    .body(Map.of("error", "Return tokens could not be issued"));
        } catch (final BusinessException e) {
            log.error("Business error while processing return request: {}", e.getMessage());
            responseEntity = ResponseEntity.status(HttpStatus.UNPROCESSABLE_ENTITY)
                    .body(Map.of("error", e.getMessage()));
        } catch (final Exception e) {
            log.error("Unexpected error during return processing", e);
            responseEntity = ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(Map.of("error", "Internal server error"));
        }

        return responseEntity;
    }

    @PutMapping("/reason-code")
    public ResponseEntity<?> updateReasonCode(@RequestBody final ChangeReasonCodeRequestApi changeReasonCodeRequest) {
        log.info("Received reason code change request: {}", changeReasonCodeRequest.toString());
        final Result validationResult = this.getValidator(changeReasonCodeRequest.getClassName()).validateBody(changeReasonCodeRequest);
        if (validationResult.isFailure()) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(validationResult.getFailure());
        }

        final ChangeReasonCodeRequest request = RequestMapper.map(changeReasonCodeRequest);
        this.returnPort.changeReasonCode(request, this.authenticatedOperator.requireOperatorId());
        return ResponseEntity.ok().build();
    }

    @PutMapping("/{returnPackageId}/complete")
    public ResponseEntity<Void> completeReturn(@PathVariable final Long returnPackageId) {
        returnPort.complete(new ReturnPackageId(returnPackageId), this.authenticatedOperator.requireOperatorId());
        return ResponseEntity.noContent().build();
    }

    @PutMapping("/{returnPackageId}/process")
    public ResponseEntity<Void> startProcessingReturn(@PathVariable final Long returnPackageId) {
        returnPort.startProcessing(new ReturnPackageId(returnPackageId),
                this.authenticatedOperator.requireOperatorId());
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/shipment/{shipmentId}")
    public ResponseEntity<ReturnPackageApi> getByShipmentId(@PathVariable final Long shipmentId) {
        final OperatorId operatorId = this.authenticatedOperator.requireOperatorId();
        return this.returnPort.findLatestReturn(new ShipmentId(shipmentId), operatorId)
                .map(ResponseMapper::toResponseApi)
                .map(ResponseEntity::ok)
                .orElseGet(() -> ResponseEntity.noContent().build());
    }

    @GetMapping("/{returnPackageId}")
    public ResponseEntity<?> get(@PathVariable final Long returnPackageId) {
        final ReturnPackageId returnId = new ReturnPackageId(returnPackageId);
        final ReturnPackage returnModel = returnPort.getReturn(returnId, this.authenticatedOperator.requireOperatorId());
        return new ResponseEntity<>(ResponseMapper.toResponseApi(returnModel), HttpStatus.OK);
    }

    @GetMapping
    public ResponseEntity<ReturnPageApi> getAll(
            @RequestParam @NotNull(message = "Department ID is required") final DepartmentId departmentId,
            @RequestParam(defaultValue = "0")
            @Min(value = 0, message = "Page must be non-negative") final int page,
            @RequestParam(defaultValue = "50")
            @Min(value = 1, message = "Size must be between 1 and 100")
            @Max(value = 100, message = "Size must be between 1 and 100") final int size) {
        final OperatorId operatorId = this.authenticatedOperator.requireOperatorId();
        final ReturnPage returnPage = this.returnPort.getReturns(
                departmentId,
                operatorId, page, size);
        return ResponseEntity.ok(ResponseMapper.toResponseApi(returnPage));
    }

    @PostMapping("/token/validate")
    public ResponseEntity<ReturnTokenValidationResponseApi> validateReturnToken(
            @RequestBody final ReturnTokenValidationRequestApi request) {
        final com.warehouse.returning.domain.vo.ShipmentId shipmentId =
                new com.warehouse.returning.domain.vo.ShipmentId(request.shipmentId());
        final ReturnTokenValidation validation = returnPort.validateReturnToken(shipmentId, new ReturnToken(request.returnToken()));
        return ResponseEntity.ok(new ReturnTokenValidationResponseApi(validation.shipmentId().value(), validation.valid(), validation.message()));
    }

    @DeleteMapping("/{id}")
    public DeleteReturnResponse delete(@PathVariable Long id) {
        final ReturnPackageId returnPackageId = new ReturnPackageId(id);
        returnPort.delete(returnPackageId, this.authenticatedOperator.requireOperatorId());
        return new DeleteReturnResponse(ResponseStatus.OK);
    }

    @ExceptionHandler(RestException.class)
    public ResponseEntity<String> handleRestException(final RestException ex) {
        log.error("Business exception occurred: {}", ex.getMessage());
        return ResponseEntity
                .status(ex.getCode())
                .body(ex.getMessage());
    }

    @ExceptionHandler(StatusChangeException.class)
    public ResponseEntity<String> handleStatusChangeException(final StatusChangeException exception) {
        return ResponseEntity.badRequest().body(exception.getMessage());
    }

    @ExceptionHandler(IllegalArgumentException.class)
    public ResponseEntity<String> handleIllegalArgumentException(final IllegalArgumentException exception) {
        return ResponseEntity.badRequest().body(exception.getMessage());
    }

    private RequestValidator getValidator(final String validatorName) {
        return this.requestValidators.stream()
                .filter(validator -> validator.getResourceName().equals(validatorName))
                .findFirst()
                .orElseThrow(() -> new IllegalArgumentException("Validator not found: " + validatorName));
    }
}
