package com.warehouse.returning.domain.vo;

import java.util.List;
import java.util.Objects;

public final class RouteProcessReturn {
    private final List<ProcessReturn> processReturn;
    private final String depotCode;
    private final String username;

    public RouteProcessReturn(final List<ProcessReturn> processReturn,
                              final String depotCode,
                              final String username) {
        this.processReturn = processReturn;
        this.depotCode = depotCode;
        this.username = username;
    }

    public List<ProcessReturn> getProcessReturn() {
        return processReturn;
    }

    public String getDepotCode() {
        return depotCode;
    }

    public String getUsername() {
        return username;
    }

    @Override
    public boolean equals(final Object o) {
        if (this == o) {
            return true;
        }
        if (!(o instanceof RouteProcessReturn other)) {
            return false;
        }
        return Objects.equals(processReturn, other.processReturn)
                && Objects.equals(depotCode, other.depotCode)
                && Objects.equals(username, other.username);
    }

    @Override
    public int hashCode() {
        return Objects.hash(processReturn, depotCode, username);
    }

    @Override
    public String toString() {
        return "RouteProcessReturn(processReturn=" + processReturn
                + ", depotCode=" + depotCode
                + ", username=" + username + ")";
    }
}
