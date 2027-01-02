package com.warehouse.logisticsassignment.infrastructure.adapter.primary;

import com.warehouse.auth.AccessUserControl;
import com.warehouse.logisticsassignment.application.port.primary.DepartmentWorkloadPort;
import com.warehouse.logisticsassignment.infrastructure.adapter.primary.api.DepartmentLoadApiResponse;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@AccessUserControl
@RestController
@RequestMapping("/deliveries/department-loads")
public class DepartmentLoadController {

    private final DepartmentWorkloadPort departmentWorkloadPort;

    public DepartmentLoadController(final DepartmentWorkloadPort departmentWorkloadPort) {
        this.departmentWorkloadPort = departmentWorkloadPort;
    }

    @GetMapping
    public List<DepartmentLoadApiResponse> departmentLoads() {
        return this.departmentWorkloadPort.findDepartmentLoads().stream()
                .map(load -> new DepartmentLoadApiResponse(load.departmentId().getValue(), load.deliveriesToday(),
                        load.dailyCapacity(), load.utilizationPercent(), load.warning(), load.overloaded()))
                .toList();
    }
}
