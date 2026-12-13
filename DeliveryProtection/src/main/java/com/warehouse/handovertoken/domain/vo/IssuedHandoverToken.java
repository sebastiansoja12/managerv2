package com.warehouse.handovertoken.domain.vo;

import com.warehouse.handovertoken.domain.model.HandoverToken;

public record IssuedHandoverToken(HandoverToken handoverToken, HandoverTokenCode code) {
}
