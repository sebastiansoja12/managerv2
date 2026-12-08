package com.warehouse.process.application.port.primary.result;

import java.util.List;

import com.warehouse.process.domain.vo.ProcessLogSnapshot;

public record ProcessLogPage(List<ProcessLogSnapshot> items, int page, int size, long totalElements) {

    public ProcessLogPage {
        items = items == null ? List.of() : List.copyOf(items);
    }
}
