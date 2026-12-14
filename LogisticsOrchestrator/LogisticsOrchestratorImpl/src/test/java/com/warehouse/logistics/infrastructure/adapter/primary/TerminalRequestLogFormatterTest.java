package com.warehouse.logistics.infrastructure.adapter.primary;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import java.util.regex.Pattern;

import org.junit.jupiter.api.Test;

import com.warehouse.terminal.jaxb.HandoverDetailType;
import com.warehouse.terminal.jaxb.HandoverDetailsType;
import com.warehouse.terminal.jaxb.HandoverRequest;
import com.warehouse.terminal.jaxb.MissedRequest;
import com.warehouse.xmlconverter.XmlToStringService;
import com.warehouse.xmlconverter.XmlToStringServiceImpl;

class TerminalRequestLogFormatterTest {

    private final XmlToStringService xmlToStringService = new XmlToStringServiceImpl();

    private final TerminalRequestLogFormatter formatter = new TerminalRequestLogFormatter(xmlToStringService);

    @Test
    void shouldMaskHandoverCodeInRequestLog() {
        final HandoverRequest request = handoverRequest("123456", "654321", "TRK-003");

        final String formatted = formatter.format(request);

        assertFalse(formatted.contains("123456"));
        assertFalse(formatted.contains("654321"));
        assertEquals(2, Pattern.compile("HandoverCode>\\*{6}</").matcher(formatted).results().count());
        assertTrue(formatted.contains("TRK-001"));
        assertTrue(formatted.contains("TRK-003"));
    }

    @Test
    void shouldChangeOnlyHandoverCodeText() {
        final HandoverRequest request = handoverRequest("123456", "654321", "TRK-003");
        final String original = xmlToStringService.convertToString(request);

        final String formatted = formatter.format(request);

        assertEquals(original.replace("123456", "******").replace("654321", "******"), formatted);
    }

    @Test
    void shouldNotModifyRequestObject() {
        final HandoverRequest request = handoverRequest("123456", "654321", "TRK-003");

        formatter.format(request);

        assertEquals("123456", request.getHandoverDetails().getHandoverDetail().get(0).getHandoverCode());
        assertEquals("654321", request.getHandoverDetails().getHandoverDetail().get(1).getHandoverCode());
    }

    @Test
    void shouldMaskCodeWithEscapedCharactersAndLineBreaks() {
        final HandoverRequest request = handoverRequest("a<b>&\"'c\n12\r\n34", "x", null);

        final String formatted = formatter.format(request);

        assertFalse(formatted.contains("12"));
        assertFalse(formatted.contains("&lt;"));
        assertFalse(formatted.contains("34"));
        assertTrue(formatted.contains("******"));
        assertTrue(formatted.contains("TRK-001"));
    }

    @Test
    void shouldMaskCodeWithAnyNamespacePrefix() {
        final XmlToStringService prefixed = mock(XmlToStringService.class);
        final Object request = new Object();
        when(prefixed.convertToString(request)).thenReturn(
                "<t:HandoverDetail><t:TrackingNumber>T1</t:TrackingNumber><t:HandoverCode>111111</t:HandoverCode>"
                        + "</t:HandoverDetail><HandoverDetail><HandoverCode a=\"b\">222222</HandoverCode></HandoverDetail>"
                        + "<HandoverCodeOther>333333</HandoverCodeOther><HandoverCode></HandoverCode>");

        final String formatted = new TerminalRequestLogFormatter(prefixed).format(request);

        assertEquals("<t:HandoverDetail><t:TrackingNumber>T1</t:TrackingNumber><t:HandoverCode>******</t:HandoverCode>"
                + "</t:HandoverDetail><HandoverDetail><HandoverCode a=\"b\">******</HandoverCode></HandoverDetail>"
                + "<HandoverCodeOther>333333</HandoverCodeOther><HandoverCode></HandoverCode>", formatted);
    }

    @Test
    void shouldMaskFilledCodeAfterEmptyCodeInMarshalledRequest() {
        final HandoverRequest request = handoverRequest("", "999999", null);
        final String original = xmlToStringService.convertToString(request);

        final String formatted = formatter.format(request);

        assertTrue(original.contains("TRK-002"));
        assertEquals(original.replace("999999", "******"), formatted);
    }

    @Test
    void shouldMaskOnlyOpeningTagsOfTheSameNameAndPrefix() {
        final String xml = "<D><T>1</T><HandoverCode/></D><D><T>2</T><HandoverCode>999999</HandoverCode></D>"
                + "<D><T>3</T><x:HandoverCode xsi:nil=\"true\"/></D><D><T>4</T><HandoverCode>888888</HandoverCode ></D>"
                + "<D><T>5</T><a:HandoverCode>777777</b:HandoverCode></D><D><T>6</T><a:HandoverCode>666666</a:HandoverCode></D>";

        final String formatted = formatterFor(xml).format(new Object());

        assertEquals("<D><T>1</T><HandoverCode/></D><D><T>2</T><HandoverCode>******</HandoverCode></D>"
                + "<D><T>3</T><x:HandoverCode xsi:nil=\"true\"/></D><D><T>4</T><HandoverCode>******</HandoverCode ></D>"
                + "<D><T>5</T><a:HandoverCode>777777</b:HandoverCode></D><D><T>6</T><a:HandoverCode>******</a:HandoverCode></D>",
                formatted);
    }

    @Test
    void shouldKeepNilCodeWithAttributesBeforeFilledCode() {
        final String xml = "<D><HandoverCode xsi:nil=\"true\"/></D><D><HandoverCode a=\"b\">999999</HandoverCode></D>";

        assertEquals("<D><HandoverCode xsi:nil=\"true\"/></D><D><HandoverCode a=\"b\">******</HandoverCode></D>",
                formatterFor(xml).format(new Object()));
    }

    @Test
    void shouldKeepEmptyCodeBeforeFilledCode() {
        final String xml = "<D><T>1</T><HandoverCode></HandoverCode></D><D><T>2</T><HandoverCode>999999</HandoverCode></D>";

        assertEquals("<D><T>1</T><HandoverCode></HandoverCode></D><D><T>2</T><HandoverCode>******</HandoverCode></D>",
                formatterFor(xml).format(new Object()));
    }

    @Test
    void shouldKeepOtherRequestTypesByteForByte() {
        final MissedRequest request = new MissedRequest();

        assertEquals(xmlToStringService.convertToString(request), formatter.format(request));
    }

    private static TerminalRequestLogFormatter formatterFor(final String xml) {
        final XmlToStringService stubbed = mock(XmlToStringService.class);
        when(stubbed.convertToString(any())).thenReturn(xml);
        return new TerminalRequestLogFormatter(stubbed);
    }

    private static HandoverRequest handoverRequest(final String firstCode, final String secondCode,
                                                   final String thirdTrackingNumber) {
        final HandoverDetailsType handoverDetails = new HandoverDetailsType();
        handoverDetails.setRecipientName("Jan Kowalski");
        handoverDetails.setRegisteredOffline(true);
        handoverDetails.getHandoverDetail().add(detail("TRK-001", firstCode));
        handoverDetails.getHandoverDetail().add(detail("TRK-002", secondCode));
        if (thirdTrackingNumber != null) {
            handoverDetails.getHandoverDetail().add(detail(thirdTrackingNumber, null));
        }
        final HandoverRequest request = new HandoverRequest();
        request.setHandoverDetails(handoverDetails);
        return request;
    }

    private static HandoverDetailType detail(final String trackingNumber, final String handoverCode) {
        final HandoverDetailType handoverDetail = new HandoverDetailType();
        handoverDetail.setTrackingNumber(trackingNumber);
        handoverDetail.setHandoverCode(handoverCode);
        return handoverDetail;
    }
}
