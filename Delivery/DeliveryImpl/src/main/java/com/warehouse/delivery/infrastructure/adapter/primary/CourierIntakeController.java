package com.warehouse.delivery.infrastructure.adapter.primary;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.warehouse.auth.AccessUserControl;
import com.warehouse.delivery.application.port.primary.CourierIntakePort;
import com.warehouse.delivery.infrastructure.adapter.primary.api.CourierIntakePageApiResponse;
import com.warehouse.delivery.infrastructure.adapter.primary.api.SearchCourierIntakesApiRequest;
import com.warehouse.delivery.infrastructure.adapter.primary.mapper.DeliveryApiRequestMapper;
import com.warehouse.delivery.infrastructure.adapter.primary.mapper.DeliveryApiResponseMapper;

import jakarta.validation.Valid;

@AccessUserControl
@RestController
@RequestMapping("/deliveries")
public class CourierIntakeController {

    private final CourierIntakePort courierIntakePort;
    private final DeliveryApiRequestMapper requestMapper;
    private final DeliveryApiResponseMapper responseMapper;

    public CourierIntakeController(final CourierIntakePort courierIntakePort,
                                   final DeliveryApiRequestMapper requestMapper,
                                   final DeliveryApiResponseMapper responseMapper) {
        this.courierIntakePort = courierIntakePort;
        this.requestMapper = requestMapper;
        this.responseMapper = responseMapper;
    }

    @GetMapping("/intakes")
    public ResponseEntity<CourierIntakePageApiResponse> searchIntakes(
            @Valid @ModelAttribute final SearchCourierIntakesApiRequest request) {
        return ResponseEntity.ok(this.responseMapper.map(
                this.courierIntakePort.search(this.requestMapper.map(request))));
    }
}
