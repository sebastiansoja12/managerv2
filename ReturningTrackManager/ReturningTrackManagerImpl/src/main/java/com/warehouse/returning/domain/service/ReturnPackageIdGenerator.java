package com.warehouse.returning.domain.service;

import java.util.UUID;

import com.warehouse.returning.domain.vo.ReturnPackageId;

public class ReturnPackageIdGenerator {

    public ReturnPackageId generate() {
        return new ReturnPackageId(Math.abs(UUID.randomUUID().getLeastSignificantBits()));
    }
}
