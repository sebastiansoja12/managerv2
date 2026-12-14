package com.warehouse.logistics.infrastructure.adapter.primary;

import java.util.regex.Pattern;

import com.warehouse.xmlconverter.XmlToStringService;

public class TerminalRequestLogFormatter {

    private static final Pattern HANDOVER_CODE = Pattern.compile(
            "(<((?:[\\w.-]+:)?)HandoverCode(?:\\s[^>]*?)?(?<!/)>)[^<]+(</\\2HandoverCode\\s*>)");

    private static final String MASKED_CODE = "$1******$3";

    private final XmlToStringService xmlToStringService;

    public TerminalRequestLogFormatter(final XmlToStringService xmlToStringService) {
        this.xmlToStringService = xmlToStringService;
    }

    public String format(final Object request) {
        return HANDOVER_CODE.matcher(xmlToStringService.convertToString(request)).replaceAll(MASKED_CODE);
    }
}
