package com.warehouse.deliveryhandover.infrastructure.adapter.primary;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.warehouse.auth.AccessUserControl;
import com.warehouse.deliveryhandover.application.port.primary.HandoverRequirementsPort;
import com.warehouse.deliveryhandover.domain.vo.ReceiverPolicy;
import com.warehouse.deliveryhandover.infrastructure.adapter.primary.dto.HandoverRequirementsDto;

@RestController
@RequestMapping("/terminal/handover")
@AccessUserControl
public class HandoverRequirementsController {

    private final HandoverRequirementsPort handoverRequirementsPort;

    public HandoverRequirementsController(final HandoverRequirementsPort handoverRequirementsPort) {
        this.handoverRequirementsPort = handoverRequirementsPort;
    }

    @GetMapping("/requirements")
    public HandoverRequirementsDto getRequirements() {
        final ReceiverPolicy receiverPolicy = handoverRequirementsPort.getReceiverPolicy();
        return new HandoverRequirementsDto(receiverPolicy.handoverToken(), receiverPolicy.allowNeighbourDelivery(),
                receiverPolicy.allowSafePlaceDelivery());
    }
}
