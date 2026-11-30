package com.warehouse.logisticsdelivery.infrastructure.adapter.primary;

import com.warehouse.logisticsdelivery.application.port.primary.result.DeliveryRelation;
import com.warehouse.logisticsdelivery.domain.vo.DeliverySnapshot;
import java.util.Objects;
import java.util.Map;
import com.warehouse.auth.AccessUserControl;
import com.warehouse.commonassets.identificator.DeliveryId;
import com.warehouse.commonassets.identificator.DepartmentId;
import com.warehouse.commonassets.identificator.ShipmentId;
import com.warehouse.commonassets.identificator.TrackingNumber;
import com.warehouse.commonassets.identificator.SupplierId;
import com.warehouse.logisticsdelivery.application.port.primary.DeliveryHistoryPort;
import com.warehouse.logisticsdelivery.application.port.primary.DeliveryPort;
import com.warehouse.logisticsdelivery.domain.exception.DeliveryModificationException;
import com.warehouse.logisticsdelivery.domain.exception.DestinationDepartmentNotResolvedException;
import com.warehouse.logisticsdelivery.domain.exception.DeliveryNotFoundException;
import com.warehouse.logisticsdelivery.domain.exception.DeliveryStepNotFoundException;
import com.warehouse.logisticsdelivery.infrastructure.adapter.primary.api.DeliveryAttemptRegisterRequestDto;
import com.warehouse.logisticsdelivery.infrastructure.adapter.primary.api.DeliveryConditionsRequestDto;
import com.warehouse.logisticsdelivery.infrastructure.adapter.primary.api.DeliveryHistoryEntryResponseDto;
import com.warehouse.logisticsdelivery.infrastructure.adapter.primary.api.DeliveryRelationResponseDto;
import com.warehouse.logisticsdelivery.infrastructure.adapter.primary.api.DeliveryResponseDto;
import com.warehouse.logisticsdelivery.infrastructure.adapter.primary.api.DeliveryRouteRequestDto;
import com.warehouse.logisticsdelivery.infrastructure.adapter.primary.api.DeliveryStepCarrierRequestDto;
import com.warehouse.logisticsdelivery.infrastructure.adapter.primary.api.DeliveryStepCommentRequestDto;
import com.warehouse.logisticsdelivery.infrastructure.adapter.primary.api.DeliveryStepSignatureRequestDto;
import com.warehouse.logisticsdelivery.infrastructure.adapter.primary.api.DeliveryStepStatusRequestDto;
import com.warehouse.logisticsdelivery.infrastructure.adapter.primary.api.DeliverySupplierRequestDto;
import com.warehouse.logisticsdelivery.infrastructure.adapter.primary.api.SignatureResponseDto;
import com.warehouse.logisticsdelivery.infrastructure.adapter.primary.mapper.DeliveryRequestMapper;
import com.warehouse.logisticsdelivery.infrastructure.adapter.primary.mapper.DeliveryResponseMapper;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

@AccessUserControl
@RestController
@RequestMapping("/deliveries")
public class DeliveryController {

    private final DeliveryPort deliveryPort;
    private final DeliveryHistoryPort deliveryHistoryPort;
    private final DeliveryResponseMapper responseMapper;
    private final DeliveryRequestMapper requestMapper;

    public DeliveryController(final DeliveryPort deliveryPort,
                              final DeliveryHistoryPort deliveryHistoryPort,
                              final DeliveryResponseMapper responseMapper,
                              final DeliveryRequestMapper requestMapper) {
        this.deliveryPort = deliveryPort;
        this.deliveryHistoryPort = deliveryHistoryPort;
        this.responseMapper = responseMapper;
        this.requestMapper = requestMapper;
    }

    @GetMapping
    public List<DeliveryResponseDto> findRecent(@RequestParam(defaultValue = "0") final int offset,
                                                @RequestParam(defaultValue = "25") final int limit,
                                                @RequestParam(required = false) final Long departmentId,
                                                @RequestParam(required = false) final Long supplierId) {
        if (offset < 0 || limit < 1 || limit > 100) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Invalid delivery page");
        }
        if (supplierId != null) {
            return response(deliveryPort.findDeliveriesBySupplier(new SupplierId(supplierId), offset, limit));
        }
        if (departmentId != null) {
            return response(deliveryPort.findDeliveriesByDepartment(new DepartmentId(departmentId),
                    offset, limit));
        }
        return response(deliveryPort.findRecentDeliveries(offset, limit));
    }

    @GetMapping("/{deliveryId}")
    public DeliveryResponseDto findById(@PathVariable final String deliveryId) {
        return response(deliveryPort.findDelivery(new DeliveryId(deliveryId)));
    }

    @GetMapping("/{deliveryId}/related")
    public List<DeliveryRelationResponseDto> findRelated(@PathVariable final String deliveryId) {
        return relations(deliveryPort.findRelatedDeliveries(new DeliveryId(deliveryId)));
    }

    @GetMapping("/{deliveryId}/history")
    public List<DeliveryHistoryEntryResponseDto> findHistory(@PathVariable final String deliveryId) {
        return responseMapper.mapHistory(deliveryHistoryPort.findHistory(new DeliveryId(deliveryId)));
    }

    @GetMapping("/by-shipment/{shipmentId}")
    public DeliveryResponseDto findByShipmentId(@PathVariable final Long shipmentId) {
        return response(deliveryPort.findDeliveryByShipmentId(new ShipmentId(shipmentId)));
    }

    @GetMapping("/by-tracking-number/{trackingNumber}")
    public DeliveryResponseDto findByTrackingNumber(@PathVariable final String trackingNumber) {
        return response(deliveryPort.findDeliveryByTrackingNumber(new TrackingNumber(trackingNumber)));
    }

    @GetMapping("/by-pallet/{palletId}")
    public DeliveryResponseDto findByPalletId(@PathVariable final String palletId) {
        return response(deliveryPort.findDeliveryByPalletId(palletId));
    }

    @PutMapping("/{deliveryId}/supplier")
    public DeliveryResponseDto assignSupplier(@PathVariable final String deliveryId,
                                              @RequestBody final DeliverySupplierRequestDto request) {
        if (request == null || request.supplierId() == null) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Supplier is required");
        }
        return response(deliveryPort.assignSupplier(requestMapper.map(new DeliveryId(deliveryId), request)));
    }

    @DeleteMapping("/{deliveryId}/supplier")
    public DeliveryResponseDto unassignSupplier(@PathVariable final String deliveryId) {
        return response(deliveryPort.unassignSupplier(new DeliveryId(deliveryId)));
    }

    @PutMapping("/{deliveryId}/route")
    public DeliveryResponseDto changeRoute(@PathVariable final String deliveryId,
                                           @RequestBody final DeliveryRouteRequestDto request) {
        if (request == null) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Route is required");
        }
        return response(deliveryPort.changeRoute(requestMapper.map(new DeliveryId(deliveryId), request)));
    }

    @PostMapping("/{deliveryId}/destination/resolve")
    public DeliveryResponseDto resolveDestinationDepartment(@PathVariable final String deliveryId) {
        return response(deliveryPort.resolveDestinationDepartment(new DeliveryId(deliveryId)));
    }

    @PutMapping("/{deliveryId}/conditions")
    public DeliveryResponseDto changeConditions(@PathVariable final String deliveryId,
                                                @RequestBody final DeliveryConditionsRequestDto request) {
        if (request == null || request.method() == null) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Delivery method is required");
        }
        return response(deliveryPort.changeConditions(requestMapper.map(new DeliveryId(deliveryId), request)));
    }

    @PostMapping("/{deliveryId}/attempts")
    public DeliveryResponseDto registerAttempt(@PathVariable final String deliveryId,
                                               @RequestBody final DeliveryAttemptRegisterRequestDto request) {
        if (request == null || request.deliveryStatus() == null) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Delivery status is required");
        }
        return response(deliveryPort.registerAttempt(requestMapper.map(new DeliveryId(deliveryId), request)));
    }

    @PostMapping("/{deliveryId}/complete")
    public DeliveryResponseDto complete(@PathVariable final String deliveryId) {
        return response(deliveryPort.finishDelivery(new DeliveryId(deliveryId)));
    }

    @PutMapping("/{deliveryId}/steps/{stepNumber}/comment")
    public DeliveryResponseDto commentStep(@PathVariable final String deliveryId,
                                           @PathVariable final int stepNumber,
                                           @RequestBody final DeliveryStepCommentRequestDto request) {
        if (request == null) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Comment is required");
        }
        return response(deliveryPort.commentStep(
                requestMapper.map(new DeliveryId(deliveryId), stepNumber, request)));
    }

    @PutMapping("/{deliveryId}/steps/{stepNumber}/status")
    public DeliveryResponseDto correctStepStatus(@PathVariable final String deliveryId,
                                                 @PathVariable final int stepNumber,
                                                 @RequestBody final DeliveryStepStatusRequestDto request) {
        if (request == null || request.deliveryStatus() == null) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Delivery status is required");
        }
        return response(deliveryPort.correctStepStatus(
                requestMapper.map(new DeliveryId(deliveryId), stepNumber, request)));
    }

    @PutMapping("/{deliveryId}/steps/{stepNumber}/signature")
    public DeliveryResponseDto attachStepSignature(@PathVariable final String deliveryId,
                                                   @PathVariable final int stepNumber,
                                                   @RequestBody final DeliveryStepSignatureRequestDto request) {
        if (request == null || request.signatureId() == null) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Signature is required");
        }
        return response(deliveryPort.attachStepSignature(
                requestMapper.map(new DeliveryId(deliveryId), stepNumber, request)));
    }

    @GetMapping("/{deliveryId}/signature")
    public ResponseEntity<SignatureResponseDto> findSignature(@PathVariable final String deliveryId) {
        return ResponseEntity.of(deliveryPort.findSignature(new DeliveryId(deliveryId)).map(responseMapper::map));
    }

    @PutMapping("/{deliveryId}/steps/{stepNumber}/carrier")
    public DeliveryResponseDto reassignStepCarrier(@PathVariable final String deliveryId,
                                                   @PathVariable final int stepNumber,
                                                   @RequestBody final DeliveryStepCarrierRequestDto request) {
        if (request == null) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Carrier is required");
        }
        return response(deliveryPort.reassignStepCarrier(
                requestMapper.map(new DeliveryId(deliveryId), stepNumber, request)));
    }

    @PostMapping("/{deliveryId}/cancel")
    public ResponseEntity<Void> cancel(@PathVariable final String deliveryId) {
        final DeliveryId id = new DeliveryId(deliveryId);
        this.deliveryPort.cancelDelivery(id);
        return ResponseEntity.ok().build();
    }

    @ExceptionHandler({DeliveryNotFoundException.class, DeliveryStepNotFoundException.class})
    @ResponseStatus(HttpStatus.NOT_FOUND)
    public void notFound() {
    }

    @ExceptionHandler(DeliveryModificationException.class)
    @ResponseStatus(HttpStatus.CONFLICT)
    public void conflict() {
    }

    @ExceptionHandler(DestinationDepartmentNotResolvedException.class)
    @ResponseStatus(HttpStatus.UNPROCESSABLE_ENTITY)
    public void destinationNotResolved() {
    }

    private DeliveryResponseDto response(final DeliverySnapshot delivery) {
        return responseMapper.map(delivery, trackingNumbers(List.of(delivery)));
    }

    private List<DeliveryResponseDto> response(final List<DeliverySnapshot> deliveries) {
        return responseMapper.map(deliveries, trackingNumbers(deliveries));
    }

    private List<DeliveryRelationResponseDto> relations(final List<DeliveryRelation> relations) {
        return responseMapper.mapRelations(relations,
                trackingNumbers(relations.stream().map(DeliveryRelation::delivery).toList()));
    }

    private Map<ShipmentId, TrackingNumber> trackingNumbers(final List<DeliverySnapshot> deliveries) {
        return deliveryPort.findTrackingNumbers(deliveries.stream()
                .map(DeliverySnapshot::shipmentId)
                .filter(Objects::nonNull)
                .distinct()
                .toList());
    }
}
