package com.warehouse.organisationstructure.news.infrastructure.adapter.primary.api;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;

import java.util.List;

public record NewsRequest(@NotNull @Valid List<NewsTranslationDto> translations) {
}
