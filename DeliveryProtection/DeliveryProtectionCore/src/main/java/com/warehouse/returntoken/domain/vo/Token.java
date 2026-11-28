package com.warehouse.returntoken.domain.vo;

import java.util.Objects;

public final class Token {
    private final Long parcelId;
    private final String value;

    public Token(final Long parcelId, final String value) {
        this.parcelId = parcelId;
        this.value = value;
    }

    public Long getParcelId() {
        return parcelId;
    }

    public String getValue() {
        return value;
    }

    @Override
    public boolean equals(final Object o) {
        if (this == o) {
            return true;
        }
        if (!(o instanceof Token other)) {
            return false;
        }
        return Objects.equals(parcelId, other.parcelId)
                && Objects.equals(value, other.value);
    }

    @Override
    public int hashCode() {
        return Objects.hash(parcelId, value);
    }

    @Override
    public String toString() {
        return "Token(parcelId=" + parcelId
                + ", value=" + value + ")";
    }
}
