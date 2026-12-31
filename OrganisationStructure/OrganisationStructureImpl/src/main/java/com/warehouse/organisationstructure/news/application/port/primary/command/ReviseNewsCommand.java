package com.warehouse.organisationstructure.news.application.port.primary.command;

import com.warehouse.commonassets.identificator.NewsId;
import com.warehouse.organisationstructure.news.domain.vo.NewsTranslations;

public record ReviseNewsCommand(NewsId newsId, NewsTranslations translations) {
}
