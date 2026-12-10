package com.warehouse.returntoken.domain.service;

import com.warehouse.returntoken.domain.vo.ReturnTokenCode;

public interface ReturnTokenCodeHasher {
    String hash(final ReturnTokenCode code);
}
