package com.warehouse.organisationstructure.news.domain.exception;

import com.warehouse.commonassets.exception.ProblemCode;
import com.warehouse.commonassets.exception.ProblemDetailsException;
import com.warehouse.organisationstructure.news.domain.enumeration.NewsFailureReason;

public class NewsIncompleteException extends ProblemDetailsException {

    public NewsIncompleteException() {
        super(ProblemCode.NEWS_INCOMPLETE, 409, NewsFailureReason.TRANSLATION_MISSING.message());
    }
}
