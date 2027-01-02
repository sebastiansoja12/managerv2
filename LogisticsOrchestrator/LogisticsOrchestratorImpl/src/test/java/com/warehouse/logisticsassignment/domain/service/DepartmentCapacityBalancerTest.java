package com.warehouse.logisticsassignment.domain.service;

import com.warehouse.commonassets.identificator.DepartmentId;
import com.warehouse.logisticsassignment.domain.vo.DepartmentCapacity;
import com.warehouse.logisticsassignment.domain.vo.DepartmentLoad;
import org.junit.jupiter.api.Test;


import static org.assertj.core.api.Assertions.assertThat;

class DepartmentCapacityBalancerTest {

    private static final DepartmentId KATOWICE = new DepartmentId(1L);

    private static final DepartmentId GLIWICE = new DepartmentId(2L);

    private final DepartmentCapacityBalancer balancer = new DepartmentCapacityBalancer();

    @Test
    void shouldUseDepartmentCapacityAndThresholdForLoad() {
        final DepartmentLoad katowice = balancer.load(department(KATOWICE, true, 50.26, 19.02, 10, 80, false), 8);
        final DepartmentLoad gliwice = balancer.load(department(GLIWICE, true, 50.29, 18.67, 100, 95, false), 90);

        assertThat(katowice.dailyCapacity()).isEqualTo(10);
        assertThat(katowice.utilizationPercent()).isEqualTo(80);
        assertThat(katowice.warning()).isTrue();
        assertThat(katowice.overloaded()).isFalse();
        assertThat(gliwice.warning()).isFalse();
    }

    private DepartmentCapacity department(final DepartmentId departmentId, final boolean active,
                                          final double latitude, final double longitude, final int capacity,
                                          final int threshold, final boolean redirect) {
        return new DepartmentCapacity(departmentId, active, latitude, longitude, capacity, threshold, redirect);
    }
}
