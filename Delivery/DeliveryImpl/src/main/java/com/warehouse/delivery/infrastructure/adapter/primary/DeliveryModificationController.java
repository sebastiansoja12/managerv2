package com.warehouse.delivery.infrastructure.adapter.primary;

import jakarta.validation.Valid;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.warehouse.auth.AccessUserControl;
import com.warehouse.commonassets.identificator.DeliveryId;
import com.warehouse.commonassets.repository.TenantContextProvider;
import com.warehouse.delivery.application.port.primary.DeliveryPort;
import com.warehouse.delivery.infrastructure.adapter.primary.api.AssignCourierApiRequest;
import com.warehouse.delivery.infrastructure.adapter.primary.api.ChangeDeliveryPlanApiRequest;
import com.warehouse.delivery.infrastructure.adapter.primary.api.RegisterDeliveryAttemptApiRequest;
import com.warehouse.delivery.infrastructure.adapter.primary.mapper.DeliveryApiRequestMapper;

@AccessUserControl
@RestController
@RequestMapping("/v2/deliveries/{deliveryId}")
public class DeliveryModificationController {

    private final DeliveryPort deliveryPort;
    private final DeliveryApiRequestMapper mapper;
    private final TenantContextProvider tenantContextProvider;

    public DeliveryModificationController(final DeliveryPort deliveryPort, final DeliveryApiRequestMapper mapper,
                                          final TenantContextProvider tenantContextProvider) {
        this.deliveryPort = deliveryPort;
        this.mapper = mapper;
        this.tenantContextProvider = tenantContextProvider;
    }

    @PutMapping("/carriers")
    public ResponseEntity<Void> assignCourier(@PathVariable final String deliveryId,
                                              @Valid @RequestBody final AssignCourierApiRequest request) {
        this.deliveryPort.assignCourier(new DeliveryId(deliveryId), this.mapper.map(request));
        return ResponseEntity.noContent().build();
    }

    @DeleteMapping("/carriers")
    public ResponseEntity<Void> unassignCourier(@PathVariable final String deliveryId) {
        this.deliveryPort.unassignCourier(new DeliveryId(deliveryId));
        return ResponseEntity.noContent().build();
    }

    @PutMapping("/plans")
    public ResponseEntity<Void> changePlan(@PathVariable final String deliveryId,
                                           @Valid @RequestBody final ChangeDeliveryPlanApiRequest request) {
        this.deliveryPort.changePlan(new DeliveryId(deliveryId), this.mapper.map(request.origin()),
                this.mapper.map(request.destination()), this.mapper.map(request.conditions()));
        return ResponseEntity.noContent().build();
    }

    @PostMapping("/attempts")
    public ResponseEntity<Void> registerFailedAttempt(
            @PathVariable final String deliveryId,
            @Valid @RequestBody final RegisterDeliveryAttemptApiRequest request) {
        this.deliveryPort.notifyAttemptFailed(new DeliveryId(deliveryId), request.result(), request.comment(),
                this.mapper.stepContext(this.tenantContextProvider.currentUserId()));
        return ResponseEntity.noContent().build();
    }

    @PostMapping("/completions")
    public ResponseEntity<Void> completeDelivery(@PathVariable final String deliveryId) {
        this.deliveryPort.notifyCompletedManually(new DeliveryId(deliveryId),
                this.mapper.stepContext(this.tenantContextProvider.currentUserId()));
        return ResponseEntity.noContent().build();
    }

    @PostMapping("/cancellations")
    public ResponseEntity<Void> cancelDelivery(@PathVariable final String deliveryId) {
        this.deliveryPort.notifyCanceledManually(new DeliveryId(deliveryId));
        return ResponseEntity.noContent().build();
    }
}
