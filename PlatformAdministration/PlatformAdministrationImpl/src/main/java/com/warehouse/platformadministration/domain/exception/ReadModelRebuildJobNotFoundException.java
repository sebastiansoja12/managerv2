package com.warehouse.platformadministration.domain.exception;

import com.warehouse.commonassets.exception.ProblemCode;
import com.warehouse.commonassets.exception.ProblemDetailsException;

import java.util.UUID;

public class ReadModelRebuildJobNotFoundException extends ProblemDetailsException {

    public ReadModelRebuildJobNotFoundException(final UUID jobId) {
        super(ProblemCode.READ_MODEL_REBUILD_JOB_NOT_FOUND, 404, "Read model rebuild job " + jobId + " was not found");
    }
}
