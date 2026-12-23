package com.warehouse.logisticsdelivery.infrastructure.adapter.primary;

import com.warehouse.auth.AccessUserControl;
import com.warehouse.commonassets.identificator.DepartmentId;
import com.warehouse.commonassets.identificator.SupplierId;
import com.warehouse.logisticsdelivery.application.port.primary.CourierWorkPort;
import com.warehouse.logisticsdelivery.application.port.primary.DeliveryPort;
import com.warehouse.logisticsdelivery.application.port.primary.command.SearchCourierWorkCommand;
import com.warehouse.logisticsdelivery.application.port.primary.result.DeliveryReadItem;
import com.warehouse.logisticsdelivery.application.port.primary.result.DeliveryReadPage;
import com.warehouse.logisticsdelivery.domain.enumeration.CourierWorkState;
import com.warehouse.logisticsdelivery.infrastructure.adapter.primary.api.CourierWorkSummaryApiResponse;
import com.warehouse.logisticsdelivery.infrastructure.adapter.primary.api.DeliveryReadPageResponseDto;
import com.warehouse.logisticsdelivery.infrastructure.adapter.primary.mapper.DeliveryReadModelResponseMapper;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;
import java.util.Objects;

@AccessUserControl
@RestController
@RequestMapping("/deliveries/courier-work")
public class CourierWorkController {

    private final CourierWorkPort courierWorkPort;

    private final DeliveryPort deliveryPort;

    private final DeliveryReadModelResponseMapper responseMapper;

    public CourierWorkController(final CourierWorkPort courierWorkPort,
                                 final DeliveryPort deliveryPort,
                                 final DeliveryReadModelResponseMapper responseMapper) {
        this.courierWorkPort = courierWorkPort;
        this.deliveryPort = deliveryPort;
        this.responseMapper = responseMapper;
    }

    @GetMapping
    public List<CourierWorkSummaryApiResponse> summarize(@RequestParam final Long departmentId) {
        return this.courierWorkPort.summarize(new DepartmentId(departmentId)).stream()
                .map(summary -> new CourierWorkSummaryApiResponse(
                        summary.supplierId() == null ? null : String.valueOf(summary.supplierId().value()),
                        summary.toDo(), summary.failed(), summary.completed()))
                .toList();
    }

    @GetMapping("/deliveries")
    public DeliveryReadPageResponseDto search(@RequestParam final Long departmentId,
                                              @RequestParam(required = false) final Long supplierId,
                                              @RequestParam(defaultValue = "TO_DO") final CourierWorkState state,
                                              @RequestParam(defaultValue = "0") final int page,
                                              @RequestParam(defaultValue = "25") final int size) {
        if (page < 0 || size < 1 || size > 100) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Invalid delivery page");
        }
        final DeliveryReadPage result = this.courierWorkPort.search(new SearchCourierWorkCommand(
                new DepartmentId(departmentId), supplierId == null ? null : new SupplierId(supplierId), state, page,
                size));
        return this.responseMapper.map(result, this.deliveryPort.findTrackingNumbers(result.items().stream()
                .map(DeliveryReadItem::shipmentId)
                .filter(Objects::nonNull)
                .distinct()
                .toList()));
    }
}
