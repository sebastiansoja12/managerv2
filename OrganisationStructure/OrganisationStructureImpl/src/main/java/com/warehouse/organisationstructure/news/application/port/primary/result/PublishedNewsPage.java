package com.warehouse.organisationstructure.news.application.port.primary.result;

import java.util.List;

public record PublishedNewsPage(List<PublishedNewsResult> items, int page, int size, long totalElements) {
}
