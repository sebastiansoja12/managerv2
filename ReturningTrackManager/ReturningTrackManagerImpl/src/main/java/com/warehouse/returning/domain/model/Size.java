package com.warehouse.returning.domain.model;

import java.math.BigDecimal;

public enum Size {

    TINY("5cmx5cmx5cm", new BigDecimal("10.00")),
    SMALL("10cmx10cmx10cm", new BigDecimal("15.00")),
    MEDIUM("30cmx30cmx30cm", new BigDecimal("20.00")),
    AVERAGE("50cmx50cmx50cm", new BigDecimal("30.00")),
    BIG("80cmx80cmx80cm", new BigDecimal("50.00")),
    CUSTOM("XcmXcmXcm", new BigDecimal("70.00")),
    TEST("test", new BigDecimal("99.00"));

    private final String parcelSize;
    private final BigDecimal price;

    Size(String size, BigDecimal price) {
        this.parcelSize = size;
        this.price = price;
    }

    public String getSize() {
        return parcelSize;
    }

    public BigDecimal getPrice() { return price; }

}
