package com.warehouse.process.infrastructure.adapter.primary.mapper;

import java.util.function.Function;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;

import com.warehouse.commonassets.identificator.UserId;
import com.warehouse.process.application.port.primary.query.FindProcessLogsQuery;
import com.warehouse.process.application.port.primary.query.ProcessLogSortField;
import com.warehouse.process.application.port.primary.result.ProcessLogPage;
import com.warehouse.process.infrastructure.adapter.primary.api.ProcessLogResponseApi;

public final class ProcessLogPageMapper {

    private static final int MAX_PAGE_SIZE = 100;

    private ProcessLogPageMapper() {
    }

    public static FindProcessLogsQuery map(final Pageable pageable) {
        if (pageable.getPageSize() > MAX_PAGE_SIZE) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Page size must not exceed " + MAX_PAGE_SIZE);
        }
        final Sort.Order order = pageable.getSort().stream().findFirst()
                .orElse(Sort.Order.desc("createdAt"));
        return new FindProcessLogsQuery(pageable.getPageNumber(), pageable.getPageSize(), sortField(order),
                order.isAscending());
    }

    public static Page<ProcessLogResponseApi> map(final ProcessLogPage page, final Function<UserId, String> usernames) {
        return new PageImpl<>(ProcessLogResponseMapper.map(page.items(), usernames),
                PageRequest.of(page.page(), page.size()), page.totalElements());
    }

    private static ProcessLogSortField sortField(final Sort.Order order) {
        return switch (order.getProperty()) {
            case "createdAt" -> ProcessLogSortField.CREATED_AT;
            case "modifiedAt" -> ProcessLogSortField.MODIFIED_AT;
            case "status" -> ProcessLogSortField.STATUS;
            default -> throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                    "Unsupported process log sort property: " + order.getProperty());
        };
    }
}
