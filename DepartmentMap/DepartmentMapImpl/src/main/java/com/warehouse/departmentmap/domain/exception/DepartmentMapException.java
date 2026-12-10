package com.warehouse.departmentmap.domain.exception;

import com.warehouse.commonassets.exception.ProblemCode;
import com.warehouse.commonassets.exception.ProblemDetailsException;

public class DepartmentMapException extends ProblemDetailsException {

    public enum Reason {
        INVALID_REQUEST(400),
        NOT_FOUND(404),
        CONFLICT(409);

        private final int status;

        Reason(final int status) {
            this.status = status;
        }
    }

    private final Reason reason;

    public DepartmentMapException(final Reason reason, final ProblemCode code, final String message) {
        super(code, reason.status, message);
        this.reason = reason;
    }

    public Reason reason() {
        return reason;
    }

    public static DepartmentMapException invalid(final String message) {
        return new DepartmentMapException(Reason.INVALID_REQUEST, ProblemCode.DEPARTMENT_MAP_INVALID, message);
    }

    public static DepartmentMapException notFound(final ProblemCode code, final String message) {
        return new DepartmentMapException(Reason.NOT_FOUND, code, message);
    }

    public static DepartmentMapException conflict(final ProblemCode code, final String message) {
        return new DepartmentMapException(Reason.CONFLICT, code, message);
    }
}
