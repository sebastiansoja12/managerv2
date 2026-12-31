package com.warehouse.organisationstructure.news.infrastructure.adapter.primary;

import com.warehouse.commonassets.identificator.NewsId;
import org.springframework.core.convert.converter.Converter;

public class NewsIdPathConverter implements Converter<String, NewsId> {

    @Override
    public NewsId convert(final String source) {
        return NewsId.of(Long.parseLong(source));
    }
}
