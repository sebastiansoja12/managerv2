package com.warehouse.delivery.infrastructure.adapter.primary;

import jakarta.validation.Valid;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import com.warehouse.auth.AccessUserControl;
import com.warehouse.commonassets.identificator.DeliveryId;
import com.warehouse.delivery.application.port.primary.DeliveryPort;
import com.warehouse.delivery.infrastructure.adapter.primary.api.AssignCourierApiRequest;
import com.warehouse.delivery.infrastructure.adapter.primary.api.ChangeDeliveryPlanApiRequest;
import com.warehouse.delivery.infrastructure.adapter.primary.mapper.DeliveryApiRequestMapper;

@AccessUserControl
@RestController
@RequestMapping("/v2/deliveries/{deliveryId}")
public class DeliveryModificationController {

    private final DeliveryPort deliveryPort;
    private final DeliveryApiRequestMapper mapper;

    public DeliveryModificationController(final DeliveryPort deliveryPort, final DeliveryApiRequestMapper mapper) {
        this.deliveryPort = deliveryPort;
        this.mapper = mapper;
    }

    @PutMapping("/carriers")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void assignCourier(@PathVariable final String deliveryId,
                              @Valid @RequestBody final AssignCourierApiRequest request) {
        this.deliveryPort.assignCourier(new DeliveryId(deliveryId), this.mapper.map(request));
    }

    @DeleteMapping("/carriers")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void unassignCourier(@PathVariable final String deliveryId) {
        this.deliveryPort.unassignCourier(new DeliveryId(deliveryId));
    }

    @PutMapping("/plans")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void changePlan(@PathVariable final String deliveryId,
                           @Valid @RequestBody final ChangeDeliveryPlanApiRequest request) {
        this.deliveryPort.changePlan(new DeliveryId(deliveryId), this.mapper.map(request.origin()),
                this.mapper.map(request.destination()), this.mapper.map(request.conditions()));
    }
}
