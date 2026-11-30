package com.warehouse.commonassets.identificator;

import jakarta.persistence.Embeddable;

import java.io.Serializable;

@Embeddable
public record DepartmentCostId(Long value) implements Serializable {

    public static DepartmentCostId nextId() {
        return new DepartmentCostId(TimeOrderedIdGenerator.nextValue());
    }
}
