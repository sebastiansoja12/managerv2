package com.warehouse.returntoken.application.event;

public final class ReturnTokenTopics {

    public static final String ISSUED = "return-token.issued";
    public static final String REVOKED = "return-token.revoked";
    public static final String REDEEMED = "return-token.redeemed";
    public static final String LOCKED = "return-token.locked";
    public static final String RETURN_AUTHORIZED = "return.authorized";

    private ReturnTokenTopics() {
    }
}
