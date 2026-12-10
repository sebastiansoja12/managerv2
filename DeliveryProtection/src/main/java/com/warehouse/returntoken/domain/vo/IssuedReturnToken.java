package com.warehouse.returntoken.domain.vo;

import com.warehouse.returntoken.domain.model.ReturnToken;

public record IssuedReturnToken(ReturnToken returnToken, ReturnTokenCode code) {
}
