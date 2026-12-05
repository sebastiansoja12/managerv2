package com.warehouse.returntoken.domain.service;

public interface ReturnTokenCodeHasher {
    String hash(final String code);
}
