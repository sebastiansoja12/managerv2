package com.warehouse.organisationstructure.news.infrastructure.adapter.primary.api;

import java.util.List;

public record PublishedNewsPageResponse(List<PublishedNewsResponse> items,
                                        int page,
                                        int size,
                                        long totalElements,
                                        long totalPages) {
}
