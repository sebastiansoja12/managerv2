package com.warehouse.returning.domain.vo;

import com.warehouse.returning.domain.enumeration.ReturnLookupOutcome;
import com.warehouse.returning.domain.model.ReturnPackage;

public record ReturnLookupResult(ReturnLookupOutcome outcome, ReturnPackage returnPackage) {
}
