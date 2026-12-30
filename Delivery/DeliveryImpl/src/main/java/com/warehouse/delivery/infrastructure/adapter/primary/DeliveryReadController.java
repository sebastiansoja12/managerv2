package com.warehouse.delivery.infrastructure.adapter.primary;

import com.warehouse.auth.AccessUserControl;
import com.warehouse.commonassets.identificator.DeliveryId;
import com.warehouse.delivery.application.port.primary.DeliveryPort;
import com.warehouse.delivery.application.port.primary.DeliveryReadModelPort;
import com.warehouse.delivery.infrastructure.adapter.primary.api.DeliveryDetailsApiResponse;
import com.warehouse.delivery.infrastructure.adapter.primary.api.DeliveryPageApiResponse;
import com.warehouse.delivery.infrastructure.adapter.primary.api.SearchDeliveriesApiRequest;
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
@RequestMapping("/v2/deliveries")
public class DeliveryReadController {

    private final DeliveryPort deliveryPort;
    private final DeliveryReadModelPort deliveryReadModelPort;
    private final DeliveryApiRequestMapper requestMapper;
    private final DeliveryApiResponseMapper responseMapper;

    public DeliveryReadController(final DeliveryPort deliveryPort,
                                  final DeliveryReadModelPort deliveryReadModelPort,
                                  final DeliveryApiRequestMapper requestMapper,
                                  final DeliveryApiResponseMapper responseMapper) {
        this.deliveryPort = deliveryPort;
        this.deliveryReadModelPort = deliveryReadModelPort;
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
}
