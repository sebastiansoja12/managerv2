package com.warehouse.organisationstructure.news.application.port.primary.command;

import com.warehouse.organisationstructure.news.domain.vo.NewsTranslations;

public record CreateNewsCommand(NewsTranslations translations) {
}
