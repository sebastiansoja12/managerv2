package com.warehouse.returning.domain.vo;

import java.util.Collection;

import com.warehouse.commonassets.identificator.UserId;
import com.warehouse.returning.domain.exception.ReturnAssigneeRejectedException;

public record ReturnAssignee(UserId userId, String username, String departmentCode, boolean deleted) {

    public void requireCanHandleAnyOf(final Collection<String> departmentCodes) {
        if (deleted) {
            throw new ReturnAssigneeRejectedException("User " + username + " is deleted");
        }
        if (departmentCode == null || !departmentCodes.contains(departmentCode)) {
            throw new ReturnAssigneeRejectedException("User " + username + " does not work in the return's department");
        }
    }
}
