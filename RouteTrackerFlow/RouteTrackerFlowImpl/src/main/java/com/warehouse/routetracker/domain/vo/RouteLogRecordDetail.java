package com.warehouse.routetracker.domain.vo;

import com.warehouse.routetracker.domain.enumeration.ProcessType;
import com.warehouse.routetracker.domain.vo.identifier.RouteLogRecordDetailId;

public record RouteLogRecordDetail(RouteLogRecordDetailId id, RouteLogChange change) {

    public ProcessType processType() {
        return change.processType();
    }
}
