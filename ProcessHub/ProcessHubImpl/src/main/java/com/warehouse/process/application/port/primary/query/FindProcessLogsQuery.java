package com.warehouse.process.application.port.primary.query;

public record FindProcessLogsQuery(int page, int size, ProcessLogSortField sortField, boolean ascending) {

    public FindProcessLogsQuery {
        if (page < 0) {
            throw new IllegalArgumentException("Page must not be negative");
        }
        if (size < 1) {
            throw new IllegalArgumentException("Page size must be positive");
        }
        if (sortField == null) {
            sortField = ProcessLogSortField.CREATED_AT;
        }
    }
}
