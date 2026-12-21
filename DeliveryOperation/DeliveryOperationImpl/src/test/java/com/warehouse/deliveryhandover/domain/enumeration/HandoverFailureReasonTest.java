package com.warehouse.deliveryhandover.domain.enumeration;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.Test;

class HandoverFailureReasonTest {

    @Test
    void keepsTheTextsTheTerminalMatchesToClearARejectedCode() {
        assertEquals("Handover code is invalid", HandoverFailureReason.CODE_INVALID.message());
        assertEquals("Handover code has expired", HandoverFailureReason.CODE_EXPIRED.message());
    }
}
