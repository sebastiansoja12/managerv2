package com.warehouse.logisticsdelivery.infrastructure.adapter.primary;

import com.warehouse.auth.AccessUserControl;
import com.warehouse.commonassets.identificator.DepartmentId;
import com.warehouse.logisticsdelivery.application.port.primary.CourierWorkPort;
import com.warehouse.logisticsdelivery.application.port.primary.DeliveryPort;
import com.warehouse.logisticsdelivery.application.port.primary.result.DeliveryReadPage;
import com.warehouse.logisticsdelivery.domain.enumeration.CourierWorkState;
import com.warehouse.logisticsdelivery.infrastructure.adapter.primary.api.CourierWorkReassignApiRequest;
import com.warehouse.logisticsdelivery.infrastructure.adapter.primary.api.CourierWorkReassignApiResponse;
import com.warehouse.logisticsdelivery.infrastructure.adapter.primary.api.CourierWorkSummaryApiResponse;
import com.warehouse.logisticsdelivery.infrastructure.adapter.primary.api.DeliveryReadPageResponseDto;
import com.warehouse.logisticsdelivery.infrastructure.adapter.primary.mapper.CourierWorkApiMapper;
import com.warehouse.logisticsdelivery.infrastructure.adapter.primary.mapper.DeliveryReadModelResponseMapper;
import com.warehouse.logisticsdelivery.infrastructure.adapter.primary.validator.CourierWorkRequestValidator;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@AccessUserControl
@RestController
@RequestMapping("/deliveries/courier-work")
public class CourierWorkController {

    private final CourierWorkPort courierWorkPort;

    private final DeliveryPort deliveryPort;

    private final CourierWorkRequestValidator requestValidator;

    private final CourierWorkApiMapper courierWorkMapper;

    private final DeliveryReadModelResponseMapper deliveryMapper;

    public CourierWorkController(final CourierWorkPort courierWorkPort,
                                 final DeliveryPort deliveryPort,
                                 final CourierWorkRequestValidator requestValidator,
                                 final CourierWorkApiMapper courierWorkMapper,
                                 final DeliveryReadModelResponseMapper deliveryMapper) {
        this.courierWorkPort = courierWorkPort;
        this.deliveryPort = deliveryPort;
        this.requestValidator = requestValidator;
        this.courierWorkMapper = courierWorkMapper;
        this.deliveryMapper = deliveryMapper;
    }

    @GetMapping
    public List<CourierWorkSummaryApiResponse> summarize(@RequestParam final Long departmentId) {
        return this.courierWorkPort.summarize(new DepartmentId(departmentId)).stream()
                .map(this.courierWorkMapper::map)
                .toList();
    }

    @GetMapping("/deliveries")
    public DeliveryReadPageResponseDto search(@RequestParam final Long departmentId,
                                              @RequestParam(required = false) final Long supplierId,
                                              @RequestParam(defaultValue = "TO_DO") final CourierWorkState state,
                                              @RequestParam(defaultValue = "0") final int page,
                                              @RequestParam(defaultValue = "25") final int size) {
        this.requestValidator.validatePage(page, size);
        final DeliveryReadPage result = this.courierWorkPort.search(
                this.courierWorkMapper.map(departmentId, supplierId, state, page, size));
        return this.deliveryMapper.map(result, this.deliveryPort.findTrackingNumbers(result.shipmentIds()));
    }

    @PutMapping("/suppliers")
    public CourierWorkReassignApiResponse reassign(@RequestBody final CourierWorkReassignApiRequest request) {
        this.requestValidator.validate(request);
        return this.courierWorkMapper.map(this.courierWorkPort.reassign(this.courierWorkMapper.map(request)));
    }
}
