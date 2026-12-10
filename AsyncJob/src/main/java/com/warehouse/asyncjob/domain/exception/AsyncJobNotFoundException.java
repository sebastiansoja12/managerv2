package com.warehouse.asyncjob.domain.exception;

import com.warehouse.asyncjob.domain.vo.AsyncJobId;
import com.warehouse.commonassets.exception.ProblemCode;
import com.warehouse.commonassets.exception.ProblemDetailsException;

public class AsyncJobNotFoundException extends ProblemDetailsException {

    public AsyncJobNotFoundException(final AsyncJobId jobId) {
        super(ProblemCode.ASYNC_JOB_NOT_FOUND, 404, "Async job was not found: " + jobId.value());
    }
}
