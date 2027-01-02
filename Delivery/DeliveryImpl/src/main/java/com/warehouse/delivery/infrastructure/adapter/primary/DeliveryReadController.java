package com.warehouse.delivery.infrastructure.adapter.primary;

import java.util.List;
import com.warehouse.auth.AccessUserControl;
import com.warehouse.commonassets.enumeration.delivery.DeliveryTargetType;
import com.warehouse.commonassets.identificator.DeliveryId;
import com.warehouse.commonassets.identificator.SupplierId;
import com.warehouse.delivery.application.port.primary.DeliveryHistoryPort;
import com.warehouse.delivery.application.port.primary.DeliveryPort;
import com.warehouse.delivery.application.port.primary.DeliveryReadModelPort;
import com.warehouse.delivery.application.port.primary.DeliverySignaturePort;
import com.warehouse.delivery.domain.vo.DeliveryTarget;
import com.warehouse.delivery.infrastructure.adapter.primary.api.CourierDeliveriesApiRequest;
import com.warehouse.delivery.infrastructure.adapter.primary.api.DeliveryDetailsApiResponse;
import com.warehouse.delivery.infrastructure.adapter.primary.api.DeliveryHistoryEntryApiDto;
import com.warehouse.delivery.infrastructure.adapter.primary.api.DeliveryPageApiResponse;
import com.warehouse.delivery.infrastructure.adapter.primary.api.DeliveryRelationApiDto;
import com.warehouse.delivery.infrastructure.adapter.primary.api.SearchDeliveriesApiRequest;
import com.warehouse.delivery.infrastructure.adapter.primary.api.SignatureApiResponse;
import com.warehouse.delivery.infrastructure.adapter.primary.mapper.DeliveryApiRequestMapper;
import com.warehouse.delivery.infrastructure.adapter.primary.mapper.DeliveryApiResponseMapper;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@AccessUserControl
@RestController
@RequestMapping("/deliveries")
public class DeliveryReadController {

    private final DeliveryPort deliveryPort;
    private final DeliveryReadModelPort deliveryReadModelPort;
    private final DeliveryHistoryPort deliveryHistoryPort;
    private final DeliverySignaturePort deliverySignaturePort;
    private final DeliveryApiRequestMapper requestMapper;
    private final DeliveryApiResponseMapper responseMapper;

    public DeliveryReadController(final DeliveryPort deliveryPort,
                                  final DeliveryReadModelPort deliveryReadModelPort,
                                  final DeliveryHistoryPort deliveryHistoryPort,
                                  final DeliverySignaturePort deliverySignaturePort,
                                  final DeliveryApiRequestMapper requestMapper,
                                  final DeliveryApiResponseMapper responseMapper) {
        this.deliveryPort = deliveryPort;
        this.deliveryReadModelPort = deliveryReadModelPort;
        this.deliveryHistoryPort = deliveryHistoryPort;
        this.deliverySignaturePort = deliverySignaturePort;
        this.requestMapper = requestMapper;
        this.responseMapper = responseMapper;
    }

    @GetMapping("/query")
    public ResponseEntity<DeliveryPageApiResponse> searchDeliveries(
            @Valid @ModelAttribute final SearchDeliveriesApiRequest request) {
        return ResponseEntity.ok(this.responseMapper.map(
                this.deliveryReadModelPort.search(this.requestMapper.map(request))));
    }

    @GetMapping("/{deliveryId}")
    public ResponseEntity<DeliveryDetailsApiResponse> getDelivery(@PathVariable final String deliveryId) {
        return ResponseEntity.ok(this.responseMapper.map(
                this.deliveryPort.findDelivery(new DeliveryId(deliveryId))));
    }

    @GetMapping("/targets/{targetType}/{targetId}")
    public ResponseEntity<DeliveryDetailsApiResponse> getLatestDelivery(
            @PathVariable final DeliveryTargetType targetType, @PathVariable final String targetId) {
        return ResponseEntity.ok(this.responseMapper.map(
                this.deliveryPort.findLatestDelivery(new DeliveryTarget(targetType, targetId))));
    }

    @GetMapping("/{deliveryId}/histories")
    public ResponseEntity<List<DeliveryHistoryEntryApiDto>> getHistory(@PathVariable final String deliveryId) {
        return ResponseEntity.ok(this.deliveryHistoryPort.findHistory(new DeliveryId(deliveryId)).stream()
                .map(this.responseMapper::map)
                .toList());
    }

    @GetMapping("/suppliers/{supplierId}")
    public ResponseEntity<List<DeliveryDetailsApiResponse>> getCourierDeliveries(
            @PathVariable final Long supplierId, @Valid @ModelAttribute final CourierDeliveriesApiRequest request) {
        return ResponseEntity.ok(this.deliveryPort.findDeliveries(null, new SupplierId(supplierId),
                        request.offset(), request.limit()).stream()
                .map(this.responseMapper::map)
                .toList());
    }

    @GetMapping("/suppliers/{supplierId}/collections")
    public ResponseEntity<List<DeliveryDetailsApiResponse>> getCollectedDeliveries(
            @PathVariable final Long supplierId, @Valid @ModelAttribute final CourierDeliveriesApiRequest request) {
        return ResponseEntity.ok(this.deliveryPort.findCollectedDeliveries(new SupplierId(supplierId),
                        request.offset(), request.limit()).stream()
                .map(this.responseMapper::map)
                .toList());
    }

    @GetMapping("/{deliveryId}/relations")
    public ResponseEntity<List<DeliveryRelationApiDto>> getRelations(@PathVariable final String deliveryId) {
        return ResponseEntity.ok(this.deliveryPort.findRelations(new DeliveryId(deliveryId)).stream()
                .map(this.responseMapper::map)
                .toList());
    }

    @GetMapping("/{deliveryId}/signatures")
    public ResponseEntity<SignatureApiResponse> getSignature(@PathVariable final String deliveryId) {
        return ResponseEntity.of(this.deliverySignaturePort.findSignature(new DeliveryId(deliveryId))
                .map(this.responseMapper::map));
    }
}
