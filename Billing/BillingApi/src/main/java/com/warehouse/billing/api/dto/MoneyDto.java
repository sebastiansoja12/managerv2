package com.warehouse.billing.api.dto;

import com.warehouse.commonassets.enumeration.Currency;

import java.math.BigDecimal;

public record MoneyDto(BigDecimal amount, Currency currency) {
}
