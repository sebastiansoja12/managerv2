package com.warehouse.commonassets.identificator;

import jakarta.persistence.Embeddable;

@Embeddable
public record TraceId(String value) {

    public TraceId(final String value) {
        this.value = value;
    }

    public String getValue() {
        return value;
    }
}
