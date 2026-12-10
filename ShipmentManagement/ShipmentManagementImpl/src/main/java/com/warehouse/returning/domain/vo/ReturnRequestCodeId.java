package com.warehouse.returning.domain.vo;

import java.io.Serializable;
import java.util.Objects;
import java.util.UUID;

import jakarta.persistence.Column;
import jakarta.persistence.Embeddable;

@Embeddable
public class ReturnRequestCodeId implements Serializable {

    @Column(name = "return_request_code_id", nullable = false)
    private UUID value;

    protected ReturnRequestCodeId() {
    }

    public ReturnRequestCodeId(final UUID value) {
        this.value = value;
    }

    public static ReturnRequestCodeId random() {
        return new ReturnRequestCodeId(UUID.randomUUID());
    }

    public UUID getValue() {
        return value;
    }

    @Override
    public boolean equals(final Object object) {
        if (this == object) {
            return true;
        }
        if (!(object instanceof ReturnRequestCodeId that)) {
            return false;
        }
        return Objects.equals(value, that.value);
    }

    @Override
    public int hashCode() {
        return Objects.hashCode(value);
    }
}
