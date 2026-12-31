package com.warehouse.organisationstructure.news.infrastructure.adapter.primary.api;

import com.warehouse.organisationstructure.news.domain.enumeration.NewsLanguage;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record NewsTranslationDto(@NotNull NewsLanguage language,
                                 @Size(max = 200) String title,
                                 @Size(max = 5000) String body) {
}
