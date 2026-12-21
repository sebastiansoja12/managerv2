package com.warehouse.deliveryreturn.domain.vo;

import java.util.regex.Pattern;

public record ReturnToken(String value) {

    private static final Pattern FORMAT = Pattern.compile("\\d{6}");

    public ReturnToken trimmed() {
        return new ReturnToken(value.trim());
    }

    public boolean hasValidFormat() {
        return FORMAT.matcher(value).matches();
    }

    @Override
    public String toString() {
        return "ReturnToken[value=******]";
    }
}
