package com.warehouse.logisticsassignment.domain.service;

import com.warehouse.logisticsassignment.domain.vo.DepartmentCapacity;
import com.warehouse.logisticsassignment.domain.vo.DepartmentLoad;


public class DepartmentCapacityBalancer {

    public DepartmentLoad load(final DepartmentCapacity department, final long deliveriesToday) {
        final int dailyCapacity = department.dailyCapacity();
        final int utilizationPercent = dailyCapacity <= 0 ? 0 : (int) Math.min(Integer.MAX_VALUE,
                deliveriesToday * 100 / dailyCapacity);
        return new DepartmentLoad(department.departmentId(), deliveriesToday, dailyCapacity, utilizationPercent,
                dailyCapacity > 0 && utilizationPercent >= department.warningThresholdPercent(),
                dailyCapacity > 0 && deliveriesToday >= dailyCapacity);
    }
}
