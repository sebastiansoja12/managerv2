package com.warehouse.returning.domain.vo;

import java.time.Duration;

public record ReturnRequestCodePolicy(Duration validity, int maxFailedAttempts, int maxIssuedCodes,
                                      Duration issueWindow) {

    public boolean allowsIssuing(final long issuedInWindow) {
        return issuedInWindow < maxIssuedCodes;
    }

    public long validMinutes() {
        return validity.toMinutes();
    }
}
