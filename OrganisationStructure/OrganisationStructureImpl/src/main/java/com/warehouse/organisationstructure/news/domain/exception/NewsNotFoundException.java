package com.warehouse.organisationstructure.news.domain.exception;

import com.warehouse.commonassets.exception.ProblemCode;
import com.warehouse.commonassets.exception.ProblemDetailsException;
import com.warehouse.commonassets.identificator.NewsId;

public class NewsNotFoundException extends ProblemDetailsException {

    public NewsNotFoundException(final NewsId newsId) {
        super(ProblemCode.NEWS_NOT_FOUND, 404, "News " + newsId.value() + " was not found");
    }
}
