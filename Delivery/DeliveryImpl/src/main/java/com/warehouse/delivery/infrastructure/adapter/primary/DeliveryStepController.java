package com.warehouse.delivery.infrastructure.adapter.primary;

import java.util.UUID;

import jakarta.validation.Valid;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.warehouse.auth.AccessUserControl;
import com.warehouse.commonassets.identificator.DeliveryId;
import com.warehouse.commonassets.identificator.DeliveryStepId;
import com.warehouse.delivery.application.port.primary.DeliveryPort;
import com.warehouse.delivery.infrastructure.adapter.primary.api.AssignCourierApiRequest;
import com.warehouse.delivery.infrastructure.adapter.primary.api.AttachSignatureApiRequest;
import com.warehouse.delivery.infrastructure.adapter.primary.api.ChangeStepCommentApiRequest;
import com.warehouse.delivery.infrastructure.adapter.primary.api.CorrectAttemptResultApiRequest;
import com.warehouse.delivery.infrastructure.adapter.primary.mapper.DeliveryApiRequestMapper;

@AccessUserControl
@RestController
@RequestMapping("/v2/deliveries/{deliveryId}/steps/{stepId}")
public class DeliveryStepController {

    private final DeliveryPort deliveryPort;
    private final DeliveryApiRequestMapper mapper;

    public DeliveryStepController(final DeliveryPort deliveryPort, final DeliveryApiRequestMapper mapper) {
        this.deliveryPort = deliveryPort;
        this.mapper = mapper;
    }

    @PutMapping("/comments")
    public ResponseEntity<Void> changeComment(@PathVariable final String deliveryId,
                                              @PathVariable final UUID stepId,
                                              @Valid @RequestBody final ChangeStepCommentApiRequest request) {
        this.deliveryPort.changeStepComment(new DeliveryId(deliveryId), new DeliveryStepId(stepId),
                request.comment());
        return ResponseEntity.noContent().build();
    }

    @PutMapping("/attempt-results")
    public ResponseEntity<Void> correctAttemptResult(@PathVariable final String deliveryId,
                                                     @PathVariable final UUID stepId,
                                                     @Valid @RequestBody final CorrectAttemptResultApiRequest request) {
        this.deliveryPort.correctAttemptResult(new DeliveryId(deliveryId), new DeliveryStepId(stepId),
                request.result());
        return ResponseEntity.noContent().build();
    }

    @PutMapping("/carriers")
    public ResponseEntity<Void> reassignCarrier(@PathVariable final String deliveryId,
                                                @PathVariable final UUID stepId,
                                                @Valid @RequestBody final AssignCourierApiRequest request) {
        this.deliveryPort.reassignStepCarrier(new DeliveryId(deliveryId), new DeliveryStepId(stepId),
                this.mapper.map(request));
        return ResponseEntity.noContent().build();
    }

    @PutMapping("/signatures")
    public ResponseEntity<Void> attachSignature(@PathVariable final String deliveryId,
                                                @PathVariable final UUID stepId,
                                                @Valid @RequestBody final AttachSignatureApiRequest request) {
        this.deliveryPort.attachSignature(new DeliveryId(deliveryId), new DeliveryStepId(stepId),
                this.mapper.map(request));
        return ResponseEntity.noContent().build();
    }
}
