package com.warehouse.organisationstructure.news.infrastructure.adapter.primary.api;

import com.warehouse.organisationstructure.news.domain.enumeration.NewsStatus;
import jakarta.validation.constraints.NotNull;

public record NewsStatusRequest(@NotNull NewsStatus status) {
}
